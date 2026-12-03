# CASTV EXPERIMENT: CHANGELOG (cerebro) · exp v4

**Para retomar: Ariel pasa los TRES archivos con el mismo número: `EXP_CHANGELOG_v<N>.md`, `EXP_HISTORIAL_v<N>.md` y `EXP_PENDIENTES_v<N>.md`.** Llevan el prefijo `EXP_` para no mezclarlos con los de CASTV original (`CHANGELOG_v811.md`, etc.), que viven en la misma carpeta Download. En el repo experimental se guardan como `CHANGELOG.md`, `HISTORIAL.md` y `PENDIENTES.md`.

Estados: ✅ confirmado por Ariel · 🧪 entregado/pendiente de probar · ⏳ en pausa · ⬜ por hacer · ❌ falló · ⛔ descartado.

---

## 0. QUÉ ES ESTE REPO

- **CASTV Experiment** es una copia COMPLETA de CASTV original (código, historial de git y funciones) para probar **libvlc** sin arriesgar la app estable. Nada de lo que se haga aquí entra en `castv-app` salvo que Ariel lo copie a mano.
- **Punto de partida:** commit `c756c83` de `castv-app` (`main`, 3 dic 2026). Incluye todo lo ✅ de CASTV original hasta `v3.77` y lo 🧪 de la cadena ONDA-1 a ONDA-4, LISTAS-INT-1, PARTES-2, AVISO-FIJO-1, DEV-ICONOS-1/2 y CARPETA-3, más Cámaras (CAMARAS-1 a 5, en pausa en el original).
- **Referencia del original:** `CHANGELOG_v811.md`, `HISTORIAL_v811.md` y `PENDIENTES_v811.md` (lo ✅ de allí vale aquí como heredado; lo 🧪 sigue sin probar en esta app).
- **Meta:** que la Yoosee (`192.168.100.8`) abra con libvlc y, si funciona, decidir hasta dónde llevar libvlc (cámaras → respaldo de video → video → audio). Media3 se queda para el editor y la TV.

---

## 1. ENTORNO FIJO

| Dato | Valor |
|---|---|
| Usuario GitHub | `arieleljefe` |
| Repo experimental | `castv-app-experiment` (rama `main`) → https://github.com/arieleljefe/castv-app-experiment |
| Repo original (NO tocar desde aquí) | `castv-app` → https://github.com/arieleljefe/castv-app |
| Carpeta local (Termux) | `~/castv-nuevo/castv-experiment` (la original sigue en `~/castv-nuevo/castv-fresh`) |
| Código Kotlin | `app/src/main/java/com/castv/app/` (el `namespace` NO cambia) |
| `applicationId` | `com.castv.app.exp` (se instala junto a CASTV) · nombre «CASTV Exp» |
| Acciones de intents | `com.castv.app.exp.*` (renombradas en EXP-1 para no cruzarse con CASTV) |
| Versión de la app | `0.N` (por defecto `0.1`; con etiqueta `v0.N` manda la etiqueta) |
| Workflow | `.github/workflows/build.yml` (igual que el original): build de `main` = pre-release `build-N`; etiqueta `v*` = Release |
| Firma | Sin Secrets, el build firma con clave debug (solo pruebas). Las etiquetas `v*` exigen los Secrets de firma (aún no cargados) |
| Actualizaciones | `Updater.kt` apunta a `castv-app-experiment` |
| Carpeta de intercambio | `~/storage/downloads/` |
| Teléfono, TV, cámara | igual que el original (la IP cambia por DHCP). Cámara Yoosee en `192.168.100.8`, puerto 554, rutas `/onvif1` y `/onvif2` |
| Idioma | Español. Respuestas cortas (Ariel usa el móvil) |

---

## 2. PLANTILLAS DE TERMUX (una sola línea)

**A. Pedir archivos:**
```
cd ~/castv-nuevo/castv-experiment && cp app/src/main/java/com/castv/app/<A>.kt ~/storage/downloads/<A>_actual.kt && ls -l ~/storage/downloads/*_actual.*
```

**B+C. Parche y changelog de golpe (la que se entrega por defecto):**
```
cd ~/castv-nuevo/castv-experiment && git branch --show-current && git apply --check ~/storage/downloads/<parche>.patch && git apply ~/storage/downloads/<parche>.patch && git add -A && git commit -m "<ID> <resumen>" && cp ~/storage/downloads/EXP_CHANGELOG_v<N>.md CHANGELOG.md && cp ~/storage/downloads/EXP_HISTORIAL_v<N>.md HISTORIAL.md && cp ~/storage/downloads/EXP_PENDIENTES_v<N>.md PENDIENTES.md && git add CHANGELOG.md HISTORIAL.md PENDIENTES.md && git commit -m "Changelog <ID> (<resumen>)" && git push origin main && git status --short
```

**C. Solo documentos:**
```
cd ~/castv-nuevo/castv-experiment && cp ~/storage/downloads/EXP_CHANGELOG_v<N>.md CHANGELOG.md && cp ~/storage/downloads/EXP_HISTORIAL_v<N>.md HISTORIAL.md && cp ~/storage/downloads/EXP_PENDIENTES_v<N>.md PENDIENTES.md && git add CHANGELOG.md HISTORIAL.md PENDIENTES.md && git commit -m "Changelog <ID> (<resumen>)" && git push origin main
```

**Versión publicada más alta (antes de proponer etiqueta):**
```
cd ~/castv-nuevo/castv-experiment && git ls-remote --tags origin | awk '{print $2}' | sed 's#refs/tags/##' | grep -v '\^{}' | grep '^v' | sort -V | tail -3
```

**Traer arreglos del original (solo si Ariel lo pide; pueden dar conflictos en los archivos de EXP-1):**
```
cd ~/castv-nuevo/castv-experiment && git remote add original https://github.com/arieleljefe/castv-app.git; git fetch original && git log --oneline HEAD..original/main
```

---

## 3. REGLAS

**Heredadas del original (valen igual):** R1 cero rupturas · R2/R2b «quiero todo» = todo lo pendiente · R3 nunca ✅ sin el «ya funciona» de Ariel · R4 un cambio a la vez, `git apply --check`, sin compilador local (el build de GitHub es la prueba; si falla, pasar el log con `e: file:`) · R5 pedir archivos de una vez · R6 todo en Download · R8 cada entrega lleva los tres documentos con el MISMO número · R9 nunca claves en el repo · R10 tono corto · R11 comandos cortos en Termux · R13 comprobar antes de proponer · R14 la transparencia de paneles es el estilo de Ariel, no se toca · R15 todo lo de TV pasa por `TvController` y registra la IP con `NetGuard.noteTv` · R16 orden de Más y Ajustes · R17 libertad de Ariel para mejorar coherencia y calidad.

**Nuevas del experimento:**
- **E1:** el repo `castv-app` no se toca desde aquí. Cada comando de Termux empieza con `cd ~/castv-nuevo/castv-experiment`.
- **E2:** el `namespace` y los paquetes del código no cambian. Todo texto o acción nueva que lleve el paquete usa `com.castv.app.exp`.
- **E3 (sustituye a R7 para libvlc):** libvlc-android es LGPL 2.1 (la app VLC es GPL). Se usa como librería (AAR) sin modificarla, con su aviso y el texto de la licencia en Acerca de › Librerías. No se copia código, iconos ni textos de la app VLC. Revisar los términos exactos antes de publicar fuera de este repo.
- **E4:** Media3 se queda para el editor (Transformer) y para lo que ya funciona. libvlc entra solo donde Media3 no llega, por etapas, cada una con su build y su prueba.
- **E5:** `minifyEnabled true`: toda dependencia nativa nueva lleva sus reglas `-keep` en `castv-rules.pro`.
- **E6:** las etiquetas del experimento son `v0.N`. Se proponen agrupadas (R12) y solo con el build de `main` en verde.
- **E7:** lo heredado como ✅ se da por bueno; lo heredado como 🧪 sigue sin probar aquí. Todo lo que se cambie de reproducción se vuelve a probar en esta app.

---

## 4. ESTADO VIVO

### ▶ RETOMAR AQUÍ (3 dic 2026)

- **▶ ESTADO ACTUAL (3 dic; Ariel: «Ya funciona y probé, pero después de que carga la cámara se queda en negro»). LEER ESTO PRIMERO:**
  - **VLC-1b ✅ en lo técnico, ❌ en la imagen:** el build salió en verde con `libvlc-all:3.5.1` (la API de libvlc escrita en VLC-1 compila) y la app instalada conecta con la Yoosee y llega al estado «reproduciendo», pero la pantalla queda NEGRA. No se sabe todavía si es el decodificador (H.265 por hardware) o el tamaño de la ventana de video.
  - **VLC-1c 🧪 entregado (`VLC-1c.patch`, solo `CameraViewActivity.kt` +47 −4; `git apply --check` OK sobre VLC-1b aplicado; sin compilador, R4):** (1) botón nuevo **«Decodificador: hardware/software»** abajo, que se recuerda (`castv_cam_vlc`, clave `hw`) y reinicia el directo, para comparar; en software se añade `:avcodec-hw=none`; (2) `syncWindow()`: el tamaño de ventana que se le da a libvlc nunca es 0 (antes, al arrancar, la pantalla aún no tenía tamaño y se le pasaba 0×0, causa sospechosa del negro) y se vuelve a enviar en cada ajuste y tras el primer layout; (3) diagnóstico: líneas «CAMARA: video AxB · ventana CxD» y, a los 4 s de reproducir, hasta 20 líneas «VLC:» sobre vout, decodificador y códec.
  - **Cómo probar:** abrir la Yoosee; si sale negro, tocar «Decodificador: software» (y viceversa) y esperar unos segundos. Después Ajustes › Avanzado › Ver registro y pasar las líneas «CAMARA:» y «VLC:». Probar también «Calidad: ligera».
  - **Si sigue negro con software:** probar el flujo secundario (`/onvif2`, H.264) y, si hace falta, cambiar `SurfaceView` por `TextureView` con libvlc (VLC-1d).
  - **Documentos:** exp v4 sustituyen a exp v3.

- **▶ ESTADO ANTERIOR (3 dic; Ariel pasó el log del build de VLC-1: FALLÓ). LEER ESTO PRIMERO:**
  - **VLC-1 ❌ (build rojo, paso «Pruebas automáticas», tarea `checkDebugAarMetadata`):** `libvlc-all:3.7.6` exige compilar contra la API 36 o más, el proyecto usa `compileSdk 34` y el plugin de Android (AGP 8.2.0) solo admite hasta 34. No fue un error de código Kotlin: la API de libvlc aún no se ha comprobado. Error mío: avisé del `minSdk` y de Kotlin, pero no comprobé el `compileSdk` que exige esa versión.
  - **VLC-1b 🧪 entregado (`VLC-1b.patch`; `git apply --check` OK sobre VLC-1 aplicado; sin compilador, R4):** baja a `libvlc-all:3.5.1` (de la época de `compileSdk` 33 y 34) y corrige la línea de Acerca de › Librerías («LibVLC para Android 3.5.1»). Sin otros cambios. Si 3.5.1 tampoco compila o no existe en Maven Central, el log lo dirá; el plan B es subir AGP, Gradle y `compileSdk` (ver abajo).
  - **Plan B (solo si hace falta, un paso aparte, EXP-2):** subir AGP (8.9 o más), el Gradle del wrapper y `compileSdk 36`. Toca todo el build (Whisper/CMake, R8, lint): se haría solo con el build de `main` en verde antes y un parche propio. Es también el camino para usar `libvlc-all:3.7.6` más adelante.
  - **Cómo probar cuando salga en verde:** igual que VLC-1: Más › Cámaras › Yoosee `.8` (`/onvif1`); si no abre, pasar las líneas «CAMARA:» y «VLC:» del registro.
  - **Documentos:** exp v3 sustituyen a exp v2.

- **▶ ESTADO ANTERIOR (3 dic; Ariel: «Ya subió en verde, sigamos» = build de EXP-1 en VERDE). LEER ESTO PRIMERO:**
  - **VLC-1 🧪 entregado (`VLC-1.patch`; `git apply --check` OK sobre EXP-1 aplicado; sin compilador, R4):** (1) `app/build.gradle`: `org.videolan.android:libvlc-all:3.7.6` con `exclude group: 'org.jetbrains.kotlin'` (el plugin de Kotlin es 1.9.22 y libvlc arrastra `kotlin-stdlib 2.2.10`, que el compilador 1.9 no podría leer) y `packaging { jniLibs { pickFirsts… libc++_shared.so } }` por si choca con el código nativo de Whisper; (2) `castv-rules.pro`: `-keep class org.videolan.** { *; }` y `-dontwarn org.videolan.**` (R8 está activo); (3) `CameraViewActivity.kt` reescrita con libvlc: TCP (`--rtsp-tcp`), buffer de 500 ms, decodificación por hardware con respaldo, ajuste del tamaño con `OnNewVideoLayoutListener`, «Reintentar» y «Calidad: alta/ligera» como antes, espera máxima de 15 s sin imagen, y al fallar copia al `/log` unas líneas del registro de libvlc (siempre por `DebugLog.redact`) y elige un mensaje claro (clave, ruta, sin respuesta); se quita el parche CAMARAS-5 (era solo de Media3); (4) `AboutActivity.kt`: línea de LibVLC y su licencia LGPL 2.1 en Librerías (E3).
  - **Riesgos (R4):** la API de libvlc 3.x (`LibVLC`, `MediaPlayer`, `Media`, `IVLCVout`, eventos) está escrita de memoria: si el build falla, pasar el log con `e: file:`. Si la falla es de manifiesto por `minSdk`, o del módulo nativo, pasar el log completo. Si el APK crece mucho, es lo esperado (+15–20 MB).
  - **Cómo probar:** Más › Cámaras › abrir la Yoosee `.8` (ruta `/onvif1`). Debe verse la imagen; con «Calidad: ligera» también. Si no abre: Ajustes › Avanzado › Ver registro, filtro «Todo», y pasar las líneas «CAMARA:» y «VLC:». Probar también: salir y volver (libera bien), girar el teléfono, y otra cámara si hay.
  - **EXP-1:** build en verde (Ariel, 3 dic). Sigue 🧪 hasta comprobar en el teléfono que «CASTV Exp» se instala junto a CASTV y que Actualizaciones no ofrece el APK del original.
  - **Documentos:** exp v2 sustituyen a exp v1 (v1 se subió o no: si `CHANGELOG.md` del repo dice exp v1 o menos, subir v2 con la plantilla C o B+C).
  - **Siguiente:** según el resultado de la Yoosee: si abre → VLC-2 (respaldo de video); si no → leer el log y ajustar opciones de libvlc (nunca tocar Media3).

- **▶ ESTADO ANTERIOR (3 dic; Ariel: «primero vamos a meter todas las funciones de castv original a esta versión experimental y sigamos tipo changelog experimental con sus versiones»). LEER ESTO PRIMERO:**
  - **EXP-0 (documentos):** este changelog, su historial y sus pendientes inauguran la numeración `EXP_…_v1`. Sin código.
  - **Funciones del original: ya están TODAS** (el repo es una copia completa con su historial; `git push` subió 9.394 objetos y la cabeza es `c756c83`). No hay que migrar nada a mano. Cuando el original avance, se traen los arreglos con la línea «Traer arreglos del original» (E7 y §2), solo si Ariel lo pide.
  - **EXP-1 🧪 entregado (`EXP-1.patch` + `sed` de las acciones):** `applicationId` `com.castv.app.exp`, nombre «CASTV Exp», versión por defecto `0.1`, `Updater.kt` y enlace de Acerca de hacia `castv-app-experiment`, y acciones `com.castv.app.exp.*` en `LinkJobNotifier.kt`, `MainActivity.kt` y `ReminderReceiver.kt`. **Falta confirmar:** que se aplicó (`git log --oneline -3`), que el build de GitHub salió en verde y que «CASTV Exp» se instala junto a CASTV.
  - **Archivos ya recibidos para VLC-1:** `CamerasActivity.kt`, `Cameras.kt`, `CameraViewActivity.kt`, `CamCrash.kt`, `castv-rules.pro`, `settings.gradle` y el `build.gradle` de la raíz.
  - **Siguiente: VLC-1** (ver `PENDIENTES.md` §2): `libvlc-all:3.7.6` + reglas `-keep` + directo de cámaras con libvlc + aviso LGPL. Riesgos a revisar al hacerlo: versión del plugin de Kotlin frente a `kotlin-stdlib 2.2.10`, `minSdk` de libvlc frente al 24 de la app, y el tamaño del APK.


### ✅ YA EXISTE · NO PROPONER (R13)
- **Todo lo del original** (ver `HISTORIAL_v811.md`): TV por DLNA con perfiles, canales en vivo, grabaciones, Taller, editores de video e imagen, temas, respaldos, etc. No se vuelve a proponer.
- **Cámaras con Media3** (CAMARAS-1 a 5): lista, alta, edición y directo RTSP con Media3 (la Yoosee no abre por el SDP H.265). VLC-1 ❌ + VLC-1b 🧪 cambian solo el motor del directo (libvlc); la lista, el alta y la edición siguen igual.

---

## 5. REFERENCIA RÁPIDA

- Cámaras: `CamerasActivity.kt` (lista), `Cameras.kt` (datos y marcas; guarda en `castv_cams`, contraseña cifrada con Keystore), `CameraViewActivity.kt` (directo), `CamCrash.kt` (motivo de cierres inesperados).
- Servidor y TV: `MediaServer.kt`, `TvController.kt`, `TvProfile.kt`, `NetGuard.kt` (ver MAPA.md y el original).
- Build: `app/build.gradle` (solo `arm64-v8a`), `castv-rules.pro`, `.github/workflows/build.yml`.
