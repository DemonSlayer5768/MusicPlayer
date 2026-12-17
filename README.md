# Musicr

Musicr es un reproductor de música para Android. Organiza canciones locales, permite crear y reproducir colas, y ofrece controles desde la notificación, la pantalla de reproducción y los widgets.

## Funcionalidades principales

- Biblioteca de canciones, artistas y playlists leída desde la biblioteca multimedia de Android (`MediaStore`).
- Reproducción en segundo plano, cola, reproducción aleatoria y repetición.
- Pantalla de reproducción, cola, búsqueda y navegación por capas dentro de una sola Activity.
- Notificación multimedia y controles de reproducción.
- Widgets de pantalla de inicio.
- Portadas, imágenes de artistas y visualización del progreso de audio.
- Interfaz disponible en inglés y español.

## Cómo está organizado

La aplicación Android vive en el módulo `app` y combina Java y Kotlin:

| Ruta | Responsabilidad |
| --- | --- |
| `app/src/main/AndroidManifest.xml` | Activity, servicio, permisos, receptores y widgets declarados para Android. |
| `app/src/main/java/com/ldt/musicr/App.java` | Inicializa la aplicación y el proceso de carga inicial. |
| `app/src/main/java/com/ldt/musicr/common/` | Inicio y caché compartida de canciones, artistas y playlists (`MediaManager`). |
| `app/src/main/java/com/ldt/musicr/loader/medialoader/` | Consultas a `MediaStore` para canciones, artistas y playlists. |
| `app/src/main/java/com/ldt/musicr/model/` | Modelos de datos como `Song`, `Artist` y `Playlist`. |
| `app/src/main/java/com/ldt/musicr/service/` | Reproducción en segundo plano, cola, controles multimedia y notificaciones. |
| `app/src/main/java/com/ldt/musicr/ui/` | Activity, pantallas y fragments de biblioteca, reproducción, búsqueda y ajustes. |
| `app/src/main/java/com/ldt/musicr/provider/` | Persistencia auxiliar, como historial, cola y canciones excluidas. |
| `app/src/main/res/` | Layouts, estilos, recursos gráficos y animaciones. |

### Flujo básico

1. `App` inicia `AppStartup`, que carga la biblioteca en segundo plano mediante `MediaManager`.
2. `AppActivity` comprueba el permiso para leer audio y crea la navegación principal.
3. Las pantallas piden los datos a los loaders y muestran los modelos de la biblioteca.
4. `MusicPlayerRemote` conecta la interfaz con `MusicService`.
5. `MusicService` administra la reproducción, la cola y los controles de medios; notifica los cambios a la interfaz.

## Requisitos para compilar

- Android Studio con Android SDK Platform 35.
- JDK 17. En Android Studio, selecciona JDK 17 en **Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK**.
- Conexión a Internet durante la primera sincronización para descargar Gradle y las dependencias.

Versiones configuradas: Gradle Wrapper 8.9, Android Gradle Plugin 8.7.3, Kotlin 2.0.21, `compileSdk` 35, `targetSdk` 35 y `minSdk` 19.

## Compilar

Abre el proyecto en Android Studio y espera a que termine **Gradle Sync**. También puedes compilar desde PowerShell, en la raíz del repositorio:

```powershell
.\gradlew.bat assembleDebug
```

La APK de depuración se genera en:

```text
app\build\outputs\apk\debug\app-debug.apk
```

Para ejecutar las pruebas unitarias:

```powershell
.\gradlew.bat testDebugUnitTest
```

## Instalar en un teléfono Android

1. Activa **Opciones de desarrollador** y **Depuración USB** en el teléfono.
2. Conéctalo al PC y acepta en el teléfono el aviso para autorizar la depuración USB.
3. Comprueba que Android Debug Bridge (ADB) lo reconozca. En Windows, ADB suele estar dentro de `platform-tools` del SDK:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices -l
```

4. Instala o actualiza la aplicación:

```powershell
$device = "SERIAL_DEL_TELEFONO"
& $adb -s $device install -r ".\app\build\outputs\apk\debug\app-debug.apk"
```

Reemplaza `SERIAL_DEL_TELEFONO` por el identificador que muestra `adb devices -l`. Si solo hay un dispositivo conectado, puedes usar `& $adb install -r ".\app\build\outputs\apk\debug\app-debug.apk"` sin `-s`. Si `adb` no se reconoce al escribirlo directamente, usa la ruta completa anterior o agrega la carpeta `platform-tools` al `PATH`.

Si hay un teléfono y un emulador conectados a la vez, selecciona el destino con `-s`. Por ejemplo:

```powershell
& $adb -s emulator-5554 install -r ".\app\build\outputs\apk\debug\app-debug.apk"
```

También puedes iniciar un emulador desde **Android Studio > Device Manager** y usar su número de serie con el mismo comando. Al abrir la app por primera vez, concede el permiso para acceder a archivos de audio. En Android 13 o posterior se solicita acceso a audio multimedia.

## Cambiar el idioma

En la aplicación, abre **Ajustes > Idioma** y selecciona **Español** o **English**. Si una instalación anterior tenía guardado el idioma vietnamita, se migrará automáticamente a español.

## Capturas

Consulta el [manual del proyecto](docs/manual-del-proyecto.md) para ver el mapa de pantallas, los archivos que las implementan y las capturas actuales de la APK.

</br>
<div align="center">
   <table align="center" border="0" >
  <tr>
    <td>
<img width="360"
src="https://user-images.githubusercontent.com/33343210/61610738-2c46aa80-ac84-11e9-80fa-bbe8c6d4119a.png"/>
       <td><img width="360"
src="https://user-images.githubusercontent.com/33343210/61610968-c3abfd80-ac84-11e9-9c8a-7ac5c9e257ff.jpg"/>
    </td>
     <td> <img width="360"
src="https://user-images.githubusercontent.com/33343210/61610657-edb0f000-ac83-11e9-8b89-eb205d8ac518.png"/></td>
  </table>
  </div>
</br>
<div align="center">
  <table align="center" border="0" >
  <tr>
    <td> <img width="360"
src="https://user-images.githubusercontent.com/33343210/61611561-45e8f180-ac86-11e9-932a-d0cbcd388048.png"/></td>
     <td> <img width="360"
src="https://user-images.githubusercontent.com/33343210/61611407-e38ff100-ac85-11e9-8b70-f083436cf3d4.png"/></td>
     <td> <img width="360"
src="https://user-images.githubusercontent.com/33343210/61611355-c6f3b900-ac85-11e9-9b0c-c3c3a4734474.png"/></td>
  </tr>
</table>
  </div>
</br>
<div align="center">
  <table align="center" border="0" >
  <tr>
    <td> <img width="360"
src="https://user-images.githubusercontent.com/33343210/61610594-c3f7c900-ac83-11e9-8ccf-1a6d989631d2.png"/></td>
    <td> <img width="360"
src="https://user-images.githubusercontent.com/33343210/61611516-2d78d700-ac86-11e9-9187-c53e91a2b891.png"/></td>
     <td> <img width="360"
src="https://user-images.githubusercontent.com/33343210/61764970-4eb40180-ae05-11e9-9903-241fa144582b.png"/></td>
  </tr>
</table>
  </div>
</br>

## Autor

* **Le Dinh Trung (ldt)** - trabajo inicial - [dtrung98](https://github.com/dtrung98)


## Licencia

Este proyecto está bajo la licencia GNU GPL v3. Consulta el archivo [LICENSE](./LICENSE).

## Agradecimientos

Gracias a las personas y proyectos cuyo trabajo sirvió de inspiración o se utilizó en esta aplicación.

