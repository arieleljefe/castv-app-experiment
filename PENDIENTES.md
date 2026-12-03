# CASTV EXPERIMENT: PENDIENTES · 3 dic 2026 · exp v4

Archivo hermano de `CHANGELOG.md`. Lleva versión como los otros dos (`EXP_PENDIENTES_v<N>.md` en Download, `PENDIENTES.md` en el repo). Nada se hace sin el «Dale» de Ariel (salvo «quiero todo», R2b). Antes de proponer algo, buscarlo en `HISTORIAL` y en el código (R13).

Estados: 🧪 entregado, sin probar · ⬜ por hacer · ⏳ en pausa · ⛔ descartado.

## 1. Por probar (🧪)
- **EXP-1 🧪:** app aparte (`com.castv.app.exp`, «CASTV Exp», versión 0.1), Actualizaciones y «Código fuente» hacia `castv-app-experiment`, acciones `com.castv.app.exp.*`. Probar: build en verde, se instala junto a CASTV, abre, Ajustes › Actualizaciones no ofrece el APK del original.
- **VLC-1c 🧪:** botón «Decodificador: hardware/software», tamaño de ventana nunca 0 y diagnóstico del video (`VLC-1c.patch`). Probar la Yoosee: ¿se ve la imagen? con hardware y con software; pasar las líneas «CAMARA:» y «VLC:».
- **VLC-1 ❌ / VLC-1b (build ✅, imagen negra):** VLC-1 (libvlc 3.7.6) falló el build: exige `compileSdk` 36 y AGP 8.2.0 llega a 34. VLC-1b (`VLC-1b.patch`) baja a libvlc 3.5.1. Probar cuando salga en verde: directo de cámaras con libvlc. Probar la Yoosee `.8` (`/onvif1`), «Calidad: ligera», salir y volver, girar el teléfono; Acerca de › Librerías muestra LibVLC y su licencia. Si no abre, pasar las líneas «CAMARA:» y «VLC:» del registro.
- **Heredado 🧪 del original (sin probar en esta app):** ONDA-1 a ONDA-4 (cortador con onda, subir volumen, tocar la onda, «Oír el final», recordar fundidos), LISTAS-INT-1, PARTES-2, AVISO-FIJO-1, DEV-ICONOS-1/2 y CARPETA-3. Se prueban en CASTV original; aquí solo si Ariel lo pide.
- **Etiqueta:** sin etiquetas todavía; la primera sería `v0.1` (comprobar con la línea de §2 del changelog, R12). Ariel prefiere subir y probar todo de golpe.

## 2. Plan libvlc (⬜, orden fijo)
- **VLC-1 🧪 (entregado, ver §1):** `org.videolan.android:libvlc-all:3.5.1` (LGPL 2.1; la 3.7.6 pide compileSdk 36) en `app/build.gradle`; reglas `-keep org.videolan.**` en `castv-rules.pro`; `CameraViewActivity` abre el directo con libvlc (TCP, buffer corto, Reintentar, mensajes de error); aviso LGPL en Acerca de › Librerías. Archivos: `build.gradle`, `castv-rules.pro`, `CameraViewActivity.kt`, `AboutActivity.kt`. **Prueba decisiva:** la Yoosee `.8` (`/onvif1`) se ve. Revisar antes: plugin de Kotlin del `build.gradle` raíz vs `kotlin-stdlib 2.2.10`, `minSdk`, tamaño del APK.
- **VLC-2 ⬜:** libvlc como respaldo del reproductor de video cuando Media3 no puede abrir un archivo.
- **VLC-3 ⬜:** `VideoPlayerActivity` con libvlc (pistas de audio, subtítulos, velocidad, miniaturas, capítulos), solo si VLC-2 rinde.
- **VLC-4 ⬜:** audio (`PlayerCore`: gapless, fundido entre pistas, volumen parejo, temporizador). Lo más delicado; solo si hay razón.
- **No cambia con libvlc:** editor de video (Media3 Transformer), TV (`MediaServer`, `TvController`, perfiles).

- **EXP-2 ⬜ (solo si hace falta):** subir AGP (8.9+), Gradle y `compileSdk 36` para poder usar libvlc 3.7.x. Toca todo el build; solo con `main` en verde y parche propio.

## 3. Heredado del original (sigue aplicando)
Ver `PENDIENTES_v811.md`: colores fijos y tamaños de letra (solo con capturas, R14), idioma elegible, MULTI-TV-1 y TV-DIAG-1 D (sin «Dale»), ESPEJO-1 (solo anotada), FUENTE-VIVO-1 ⏳, ideas ofrecidas (despertador, resumen, audiolibro, etiquetas MP3).

## 4. Reglas que no se olvidan
R1, R3, R4, R8, R14, R15 del original, más E1 a E7 del changelog (repo original intocable, `namespace` igual, LGPL, Media3 se queda para editor y TV, reglas `-keep`, etiquetas `v0.N`, 🧪 heredado sin probar).

## 5. Cómo retomar
Ariel pasa `EXP_CHANGELOG_v<N>.md`, `EXP_HISTORIAL_v<N>.md` y `EXP_PENDIENTES_v<N>.md` (mismo número). El repo es público: la IA puede leer el código desde GitHub.
