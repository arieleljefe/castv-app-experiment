package com.castv.app

import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.SurfaceView
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.Media
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.interfaces.IVLCVout

/**
 * [CAMARAS-1] Directo de una cámara RTSP a pantalla completa. [VLC-1] En el experimento el motor es libvlc (LGPL 2.1),
 * con flujo por TCP y buffer corto; Media3 ya no se usa aquí. Solo se reproduce mientras la pantalla está visible
 * (al salir se libera todo). No se manda nada a la TV desde aquí.
 */
class CameraViewActivity : CastvActivity() {

    private var libVlc: LibVLC? = null
    private var player: MediaPlayer? = null
    private var cam: Cameras.Cam? = null
    private lateinit var rootView: FrameLayout
    private lateinit var surface: SurfaceView
    private lateinit var status: TextView
    private lateinit var qualityBtn: TextView
    private lateinit var decBtn: TextView
    private var vw = 0f
    private var vh = 0f
    private val ui = Handler(Looper.getMainLooper())
    private var gen = 0            // [VLC-1] número de intento: los eventos de un intento viejo se ignoran
    private var playing = false
    private val timeout = Runnable { onTimeout() }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Themes.apply(this)
        CamCrash.install(this)   // [CAMARAS-4]
        val c = Cameras.find(this, intent.getStringExtra("cam_id"))
        if (c == null) { finish(); return }
        cam = c
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        rootView = FrameLayout(this)
        rootView.setBackgroundColor(Color.BLACK)
        surface = SurfaceView(this)
        rootView.addView(surface, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER))

        status = TextView(this)
        status.setTextColor(Color.WHITE)
        status.textSize = 16f
        status.gravity = Gravity.CENTER
        status.setPadding(dp(32), dp(16), dp(32), dp(16))
        rootView.addView(status, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER))

        val top = LinearLayout(this)
        top.orientation = LinearLayout.HORIZONTAL
        top.gravity = Gravity.CENTER_VERTICAL
        top.setBackgroundColor(0x99000000.toInt())
        val back = TextView(this)
        back.text = "←"
        back.textSize = 26f
        back.setTextColor(Color.WHITE)
        back.gravity = Gravity.CENTER
        back.minWidth = dp(48)
        back.minHeight = dp(48)
        back.contentDescription = "Atrás"
        back.setOnClickListener { finish() }
        top.addView(back)
        val title = TextView(this)
        title.text = c.name
        title.textSize = 17f
        title.setTypeface(null, Typeface.BOLD)
        title.setTextColor(Color.WHITE)
        title.maxLines = 1
        top.addView(title)
        rootView.addView(top, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP))

        val bottom = LinearLayout(this)
        bottom.orientation = LinearLayout.HORIZONTAL
        bottom.gravity = Gravity.CENTER
        bottom.setBackgroundColor(0x99000000.toInt())
        val retry = TextView(this)
        retry.text = "Reintentar"
        styleBtn(retry)
        retry.setOnClickListener { start() }
        bottom.addView(retry)
        qualityBtn = TextView(this)
        styleBtn(qualityBtn)
        qualityBtn.setOnClickListener { toggleQuality() }
        bottom.addView(qualityBtn)
        decBtn = TextView(this)   // [VLC-1c] alternar hardware / software para comparar
        styleBtn(decBtn)
        decBtn.setOnClickListener { setHw(!hwOn()); start() }
        bottom.addView(decBtn)
        updateDecLabel()
        rootView.addView(bottom, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM))
        updateQualityLabel()

        ViewCompat.setOnApplyWindowInsetsListener(rootView) { _, insets ->
            val b = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            top.setPadding(b.left + dp(8), b.top + dp(4), b.right + dp(8), dp(4))
            bottom.setPadding(b.left + dp(8), dp(4), b.right + dp(8), b.bottom + dp(4))
            insets
        }
        rootView.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> fit() }
        setContentView(rootView)
        try {
            val ic = WindowInsetsControllerCompat(window, window.decorView)
            ic.hide(WindowInsetsCompat.Type.systemBars())
            ic.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } catch (e: Exception) { DebugLog.err("CAMARA barras", e) }
    }

    private fun styleBtn(t: TextView) {
        t.textSize = 14f
        t.setTextColor(Color.WHITE)
        t.gravity = Gravity.CENTER
        t.minHeight = dp(48)
        t.setPadding(dp(20), 0, dp(20), 0)
    }

    override fun onStart() {
        super.onStart()
        if (cam != null) start()
    }

    override fun onStop() {
        release()
        super.onStop()
    }

    /** [VLC-1] Libera el reproductor y libvlc (en este orden) y cancela el aviso de espera. */
    private fun release() {
        gen++
        ui.removeCallbacks(timeout)
        val mp = player
        val lv = libVlc
        player = null
        libVlc = null
        if (mp != null) {
            try { mp.setEventListener(null) } catch (e: Exception) { DebugLog.err("CAMARA eventos", e) }
            try { mp.stop() } catch (e: Exception) { DebugLog.err("CAMARA parar", e) }
            try { mp.vlcVout.detachViews() } catch (e: Exception) { DebugLog.err("CAMARA vout", e) }
            try { mp.release() } catch (e: Exception) { DebugLog.err("CAMARA liberar", e) }
        }
        try { lv?.release() } catch (e: Exception) { DebugLog.err("CAMARA libvlc", e) }
    }

    private fun showStatus(text: String?) {
        if (text == null) { status.visibility = View.GONE; return }
        status.text = text
        status.visibility = View.VISIBLE
    }

    private fun updateQualityLabel() {
        val c = cam ?: return
        if (!Cameras.hasSub(c)) { qualityBtn.visibility = View.GONE; return }
        qualityBtn.visibility = View.VISIBLE
        qualityBtn.text = if (c.sub) "Calidad: ligera" else "Calidad: alta"
    }

    private fun hwOn(): Boolean = getSharedPreferences("castv_cam_vlc", MODE_PRIVATE).getBoolean("hw", true)

    private fun setHw(v: Boolean) { getSharedPreferences("castv_cam_vlc", MODE_PRIVATE).edit().putBoolean("hw", v).apply() }

    private fun updateDecLabel() { decBtn.text = if (hwOn()) "Decodificador: hardware" else "Decodificador: software" }

    private fun toggleQuality() {
        val c = cam ?: return
        c.sub = !c.sub
        val all = Cameras.all(this)
        for (x in all) if (x.id == c.id) x.sub = c.sub
        Cameras.save(this, all)
        updateQualityLabel()
        start()
    }

    private fun fit() {
        if (vw <= 0f || vh <= 0f) return
        val pw = rootView.width.toFloat()
        val ph = rootView.height.toFloat()
        if (pw <= 0f || ph <= 0f) return
        val s = minOf(pw / vw, ph / vh)
        val nw = (vw * s).toInt()
        val nh = (vh * s).toInt()
        val lp = surface.layoutParams as FrameLayout.LayoutParams
        if (lp.width != nw || lp.height != nh) {
            lp.width = nw
            lp.height = nh
            surface.layoutParams = lp
        }
        syncWindow()
    }

    /** [VLC-1c] Le dice a libvlc el tamaño real de la superficie (nunca 0: con 0 el video sale negro). */
    private fun syncWindow() {
        val w = if (surface.width > 0) surface.width else rootView.width
        val h = if (surface.height > 0) surface.height else rootView.height
        if (w <= 0 || h <= 0) return
        try { player?.vlcVout?.setWindowSize(w, h) } catch (e: Exception) { DebugLog.err("CAMARA ventana", e) }
    }

    /** [VLC-1] libvlc avisa del tamaño real del video (y de la forma del píxel) para ajustar la superficie. */
    private val layoutListener = IVLCVout.OnNewVideoLayoutListener { _, _, _, visW, visH, sarNum, sarDen ->
        if (visW > 0 && visH > 0) {
            var wf = visW.toFloat()
            if (sarNum > 0 && sarDen > 0) wf = wf * sarNum / sarDen
            vw = wf
            vh = visH.toFloat()
            runOnUiThread { fit(); DebugLog.add("CAMARA: video " + visW + "x" + visH + " · ventana " + surface.width + "x" + surface.height) }
        }
    }

    private fun start() {
        val c = cam ?: return
        release()
        val myGen = ++gen
        playing = false
        showStatus("Conectando…")
        DebugLog.add("CAMARA: conectando con libvlc " + Cameras.safeUrl(c))   // sin usuario ni clave
        try {
            val opts = arrayListOf("--rtsp-tcp", "--network-caching=500", "-vv")
            val lv = LibVLC(this, opts)
            libVlc = lv
            val mp = MediaPlayer(lv)
            player = mp
            mp.setEventListener { ev -> ui.post { onVlcEvent(ev, myGen) } }
            val vout = mp.vlcVout
            vout.setVideoView(surface)
            vout.attachViews(layoutListener)
            syncWindow()
            mp.aspectRatio = null
            mp.scale = 0f
            val m = Media(lv, Uri.parse(Cameras.playUrl(c)))
            val hw = hwOn()
            updateDecLabel()
            DebugLog.add("CAMARA: decodificador " + (if (hw) "hardware" else "software"))
            m.setHWDecoderEnabled(hw, false)
            if (!hw) m.addOption(":avcodec-hw=none")
            m.addOption(":rtsp-tcp")
            m.addOption(":network-caching=500")
            mp.media = m
            m.release()
            mp.play()
            ui.postDelayed(timeout, 15000L)
            rootView.post { syncWindow() }
        } catch (e: Exception) {
            DebugLog.err("CAMARA abrir", e)
            showStatus("No se pudo iniciar libvlc.\nToca «Reintentar».")
        }
    }

    private fun onVlcEvent(ev: MediaPlayer.Event, g: Int) {
        if (g != gen || isFinishing || isDestroyed) return
        when (ev.type) {
            MediaPlayer.Event.Opening -> DebugLog.add("CAMARA: abriendo")
            MediaPlayer.Event.Buffering -> if (!playing) showStatus("Conectando… " + ev.buffering.toInt() + " %")
            MediaPlayer.Event.Playing -> {
                playing = true
                ui.removeCallbacks(timeout)
                showStatus(null)
                DebugLog.add("CAMARA: reproduciendo con libvlc")
                ui.postDelayed({ if (g == gen && playing) { DebugLog.add("CAMARA: a los 4 s · video " + vw.toInt() + "x" + vh.toInt() + " · ventana " + surface.width + "x" + surface.height); dumpVlc(listOf("vout", "decoder", "mediacodec", "avcodec", "hevc", "h264", "h265", "surface", "window", "codec"), 20, g) } }, 4000L)
            }
            MediaPlayer.Event.Vout -> DebugLog.add("CAMARA: salida de video " + ev.voutCount)
            MediaPlayer.Event.EncounteredError -> {
                ui.removeCallbacks(timeout)
                playing = false
                DebugLog.add("CAMARA: error de libvlc")
                diagnose("libvlc no pudo abrir la cámara.\nRevisa la IP, el puerto, el usuario, la contraseña y la ruta de su marca (Más › Cámaras › Editar).", g)
            }
            MediaPlayer.Event.EndReached -> if (playing) {
                playing = false
                DebugLog.add("CAMARA: la transmisión terminó")
                showStatus("La transmisión se cortó.\nToca «Reintentar».")
            }
        }
    }

    private fun onTimeout() {
        if (playing || isFinishing || isDestroyed) return
        DebugLog.add("CAMARA: sin imagen tras 15 s")
        diagnose("La cámara no responde.\nRevisa la IP, el puerto y que estés en la misma Wi-Fi.", gen)
    }

    /**
     * [VLC-1] libvlc escribe su detalle en el registro de Android (etiqueta VLC), que solo se puede leer desde esta misma app.
     * Se copian al `/log` unas pocas líneas útiles (siempre por `DebugLog.redact`: sin usuario ni clave) y se elige un mensaje claro.
     */
    private fun dumpVlc(words: List<String>, max: Int, g: Int) {
        Thread {
            val keep = ArrayList<String>()
            try {
                val pr = Runtime.getRuntime().exec(arrayOf("logcat", "-d", "-t", "2500"))
                pr.inputStream.bufferedReader().useLines { seq ->
                    for (l in seq) {
                        val low = l.lowercase()
                        if (low.contains("vlc") && words.any { low.contains(it) }) keep.add(l)
                    }
                }
            } catch (e: Exception) { DebugLog.err("CAMARA registro vlc", e) }
            for (l in keep.takeLast(max)) DebugLog.add("VLC: " + DebugLog.redact(l.trim().take(160)))
            if (keep.isEmpty()) DebugLog.add("VLC: (el registro de Android no dejó líneas de libvlc)")
        }.start()
    }

    private fun diagnose(base: String, g: Int) {
        Thread {
            val keep = ArrayList<String>()
            try {
                val pr = Runtime.getRuntime().exec(arrayOf("logcat", "-d", "-t", "1500"))
                pr.inputStream.bufferedReader().useLines { seq ->
                    for (l in seq) {
                        val low = l.lowercase()
                        if (!low.contains("vlc")) continue
                        if (low.contains("error") || low.contains("warn") || low.contains("fail") || low.contains("401") ||
                            low.contains("404") || low.contains("unauthor") || low.contains("authent") || low.contains("not found") ||
                            low.contains("no suitable") || low.contains("unsupported") || low.contains("sdp") || low.contains("hevc")
                        ) keep.add(l)
                    }
                }
            } catch (e: Exception) { DebugLog.err("CAMARA registro vlc", e) }
            val last = keep.takeLast(14)
            for (l in last) DebugLog.add("VLC: " + DebugLog.redact(l.trim().take(160)))
            val all = last.joinToString(" ").lowercase()
            val hint: String? = when {
                all.contains("401") || all.contains("unauthor") || all.contains("authent") ->
                    "Usuario o contraseña incorrectos.\nCámbialos en Más › Cámaras › Editar."
                all.contains("404") || all.contains("not found") ->
                    "La cámara no tiene esa ruta.\nCambia la marca o usa «Otra ruta» en Editar."
                else -> null
            }
            runOnUiThread { if (g == gen && !playing && !isFinishing && !isDestroyed) showStatus(hint ?: base) }
        }.start()
    }
}
