# EvoX Launcher (com.lancerx.launcher) — proyecto reconstruido

Reconstruido a partir de `EvoXLauncher.apk` (versión 3.9, versionCode 17).
Java puro, sin librerías externas. minSdk 19, targetSdk 28.

## Cómo abrirlo
1. Android Studio → **Open** → esta carpeta.
2. Si pide el Gradle wrapper, acepta (usa Gradle 8.7 / AGP 8.5.2).
3. Build → Make Project.

## Qué se recuperó
- Las 31 clases de la app (`app/src/main/java/com/lancerx/launcher`), con nombres originales (la APK no estaba ofuscada).
- Manifest, strings, colores, estilos, ícono y `split_service.xml`.
- Las imágenes del auto 3D (`assets/car3d` y `assets/car3d_hd`).

## Métodos reescritos a mano
El descompilador no pudo reconstruir estos métodos y se reescribieron a partir del bytecode. Pruébalos primero:
- `ObdClient.open()`: prueba 4 métodos de conexión Bluetooth al escáner OBD.
- `ObdClient.scan()`: detecta los PIDs que soporta el auto y el protocolo.
- `ObdClient.requestChunk()`: lectura de PIDs por lotes, con respaldo de uno en uno.
- `CarView.loaderLoop()`: hilo que carga los cuadros del auto que gira.

## Novedades 3.9.1
- **Intro de faros** (`IntroView`): al volver al launcher desde cualquier app, se encienden los faros con parpadeo y luego aparece el auto. Dura 1.7 s y se salta con un toque. Se apaga en Ajustes.
- **Ahorro de energía**: el auto 3D baja a ~20 fps cuando nadie lo toca (antes 36–60), y la intro libera su memoria al salir del launcher.
- **Actualizaciones desde la app**: Ajustes → *Buscar actualizaciones* consulta GitHub Releases, descarga la APK y abre el instalador.

## Publicar una versión (GitHub Actions)
Configuración única, en el repo → Settings → Secrets and variables → Actions:
`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

Para publicar:
```
git tag v20.1
git push origin v20.1
```
GitHub compila, firma y publica `EvoXLauncher-v20.1.apk`. La etiqueta `vA.B` da versionName `A.B` y versionCode `A*100+B` (v20.1 → 2001); siempre debe ser mayor que la anterior (v20.2, v20.3, v21.0…).

**No pierdas la llave de firma.** Sin ella, las actualizaciones no se pueden instalar encima de la versión anterior.

## Notas
- Las variables locales tienen nombres genéricos (`str`, `i2`…) porque esos nombres no se guardan en la APK.
- La APK original está firmada con tu llave anterior. Si ya no la tienes, tendrás que desinstalar la versión vieja antes de instalar la nueva.
- `WRITE_SECURE_SETTINGS` solo funciona si se concede por ADB:
  `adb shell pm grant com.lancerx.launcher android.permission.WRITE_SECURE_SETTINGS`
