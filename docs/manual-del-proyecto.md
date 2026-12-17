# Manual del proyecto MusicPlayer

## 1. Qué hace la aplicación

MusicPlayer es un reproductor Android para la biblioteca de audio local. La interfaz navega entre contenido destacado, biblioteca y ajustes; la reproducción y la cola permanecen en un servicio que también actualiza la sesión multimedia, la notificación y los widgets.

El módulo Android está en `app/`. El código combina Java y Kotlin, y las vistas XML se encuentran en `app/src/main/res/layouts/screen/layout/`.

## 2. Mapa de pantallas

| Pantalla | Clase que coordina la pantalla | Layout principal | Archivos relacionados |
| --- | --- | --- | --- |
| Destacados | [`FeatureTabFragment.java`](../app/src/main/java/com/ldt/musicr/ui/maintab/feature/FeatureTabFragment.java) | [`screen_feature_tab.xml`](../app/src/main/res/layouts/screen/layout/screen_feature_tab.xml) | [`FeatureLinearHolder.java`](../app/src/main/java/com/ldt/musicr/ui/maintab/feature/FeatureLinearHolder.java) construye las secciones de listas y canciones; su contenido está en `feature_tab_body.xml`. |
| Biblioteca | [`LibraryTabFragment.java`](../app/src/main/java/com/ldt/musicr/ui/maintab/library/LibraryTabFragment.java) | [`screen_tab_library.xml`](../app/src/main/res/layouts/screen/layout/screen_tab_library.xml) | [`LibraryPagerAdapter.java`](../app/src/main/java/com/ldt/musicr/ui/maintab/library/LibraryPagerAdapter.java) organiza las subpestañas. |
| Reproducción | [`NowPlayingLayerFragment.java`](../app/src/main/java/com/ldt/musicr/ui/nowplaying/NowPlayingLayerFragment.java) | [`screen_now_playing.xml`](../app/src/main/res/layouts/screen/layout/screen_now_playing.xml) | `screen_now_playing_expanded.xml` contiene el estado expandido; [`NowPlayingAdapter.java`](../app/src/main/java/com/ldt/musicr/ui/nowplaying/NowPlayingAdapter.java) muestra la pista actual en el carrusel. |
| Cola | [`PlayingQueueLayerFragment.java`](../app/src/main/java/com/ldt/musicr/ui/playingqueue/PlayingQueueLayerFragment.java) | [`screen_playing_queue.xml`](../app/src/main/res/layouts/screen/layout/screen_playing_queue.xml) | [`PlayingQueueAdapter.java`](../app/src/main/java/com/ldt/musicr/ui/playingqueue/PlayingQueueAdapter.java) enlaza las canciones de la cola. |
| Configuración | [`SettingTabFragment.java`](../app/src/main/java/com/ldt/musicr/ui/maintab/setting/SettingTabFragment.java) | [`screen_setting_tab.xml`](../app/src/main/res/layouts/screen/layout/screen_setting_tab.xml) | [`MoreOptionFragment.java`](../app/src/main/java/com/ldt/musicr/ui/maintab/subpages/MoreOptionFragment.java) y `screen_setting_advance.xml` contienen opciones adicionales. |

En Reproducción, deslizar horizontalmente sobre la carátula cambia a la pista correspondiente de la cola.
Si el formato de audio no permite generar la forma de onda, se muestra una barra de progreso sencilla que sigue permitiendo buscar dentro de la pista.

### Subpestañas de Biblioteca

[`LibraryPagerAdapter.java`](../app/src/main/java/com/ldt/musicr/ui/maintab/library/LibraryPagerAdapter.java) determina el orden. Cada subpestaña tiene su propio fragment y layout:

| Contenido | Fragment | Layout |
| --- | --- | --- |
| Canciones | [`LibrarySongTab.kt`](../app/src/main/java/com/ldt/musicr/ui/maintab/library/song/LibrarySongTab.kt) | `screen_songs_tab.xml` |
| Listas | [`PlaylistChildTab.java`](../app/src/main/java/com/ldt/musicr/ui/maintab/library/playlist/PlaylistChildTab.java) | `screen_tab_playlist_list.xml` |
| Artistas | [`ArtistChildTab.java`](../app/src/main/java/com/ldt/musicr/ui/maintab/library/artist/ArtistChildTab.java) | `screen_tab_artist_list.xml` |
| Géneros | [`GenreChildTab.java`](../app/src/main/java/com/ldt/musicr/ui/maintab/library/genre/GenreChildTab.java) | `screen_tab_genre_list.xml` |
| Carpetas | [`FolderChildTab.java`](../app/src/main/java/com/ldt/musicr/ui/maintab/library/FolderChildTab.java) | `screen_tab_folder_list.xml` |

En Listas, «Añadidas recientemente», «Mis canciones favoritas» y «Reproducidas Recientemente» permanecen fijas al inicio. Las demás listas se reordenan manteniendo pulsado y arrastrando; el orden se guarda localmente. Destacados conserva las mismas tres listas al inicio y ordena las restantes por la última vez que se abrieron. «Más reproducidas» ya no aparece en estas pantallas.

La visibilidad de Géneros y Carpetas depende de `AppConfig.hideIncompleteFeature`.

## 3. Cómo se conectan las partes

### Inicio y biblioteca

1. [`App.java`](../app/src/main/java/com/ldt/musicr/App.java) inicializa [`AppStartup.kt`](../app/src/main/java/com/ldt/musicr/common/AppStartup.kt).
2. `AppStartup` pide a [`MediaManager.kt`](../app/src/main/java/com/ldt/musicr/common/MediaManager.kt) que cargue los datos en segundo plano.
3. Las clases de `loader/medialoader/` consultan MediaStore y construyen los modelos de canciones, artistas y listas.
4. Los fragments leen esos datos y los presentan en las pantallas.

### Navegación

- [`AppActivity.java`](../app/src/main/java/com/ldt/musicr/ui/AppActivity.java) es la actividad de entrada y crea los controladores de capas.
- [`BackStackController.kt`](../app/src/main/java/com/ldt/musicr/ui/maintab/BackStackController.kt) contiene las pestañas principales y gestiona el historial de navegación.
- [`BottomNavigationPagerAdapter.java`](../app/src/main/java/com/ldt/musicr/ui/maintab/BottomNavigationPagerAdapter.java) asocia los botones inferiores con Destacados, Biblioteca y Configuración.
- [`CardLayerController.java`](../app/src/main/java/com/ldt/musicr/ui/CardLayerController.java) coloca y anima las capas de Reproducción y Cola.

### Reproducción y eventos

1. [`MusicPlayerRemote.java`](../app/src/main/java/com/ldt/musicr/service/MusicPlayerRemote.java) ofrece a la interfaz una fachada para enviar comandos al servicio.
2. [`MusicService.java`](../app/src/main/java/com/ldt/musicr/service/MusicService.java) conserva la cola, la pista actual y los modos de reproducción.
3. [`MultiPlayer.java`](../app/src/main/java/com/ldt/musicr/service/MultiPlayer.java) administra el reproductor de audio y las transiciones entre pistas.
4. El servicio publica eventos internos. [`MusicServiceActivity.java`](../app/src/main/java/com/ldt/musicr/ui/MusicServiceActivity.java) los recibe y los distribuye a los fragments interesados.
5. Reproducción y Cola vuelven a consultar el estado del servicio y actualizan sus vistas.

### Configuración de carpeta

[`SettingTabFragment.java`](../app/src/main/java/com/ldt/musicr/ui/maintab/setting/SettingTabFragment.java) abre el selector de carpetas de Android, guarda la selección con [`PreferenceUtil.java`](../app/src/main/java/com/ldt/musicr/util/PreferenceUtil.java) y solicita que MediaManager vuelva a cargar la biblioteca. [`SongLoader.java`](../app/src/main/java/com/ldt/musicr/loader/medialoader/SongLoader.java) aplica el filtro de ruta.

## 4. Dónde buscar

| Ruta | Responsabilidad |
| --- | --- |
| `app/src/main/java/com/ldt/musicr/ui/` | Actividad, fragments, navegación y control visual. |
| `app/src/main/java/com/ldt/musicr/service/` | Servicio de reproducción, cola, sesión multimedia y reproductor. |
| `app/src/main/java/com/ldt/musicr/loader/medialoader/` | Lecturas de MediaStore y construcción de modelos. |
| `app/src/main/java/com/ldt/musicr/model/` | Modelos de canción, artista, lista y álbum. |
| `app/src/main/java/com/ldt/musicr/common/` | Inicio y caché compartida de la biblioteca. |
| `app/src/main/java/com/ldt/musicr/util/` | Preferencias, orden y utilidades de dominio. |
| `app/src/main/java/com/ldt/musicr/provider/` | Persistencia auxiliar de la app. |
| `app/src/main/res/layouts/screen/layout/` | Layouts XML de pantallas. |
| `app/src/main/res/values/` y `values-es/` | Textos, colores y otros recursos por idioma. |
| `app/src/test/` | Pruebas unitarias locales. |

Los componentes reutilizados conservan sus comentarios de atribución y los comentarios originales que permiten identificar su procedencia. En el código propio se agregan comentarios en español cuando aclaran el flujo, las conversiones de estado o una decisión que no es evidente leyendo una instrucción aislada.

## 5. Capturas actuales

Las imágenes se guardan en [`docs/images/`](images/). Cada captura corresponde a la APK mostrada en el teléfono conectado.

### Destacados

![Pantalla Destacados de MusicPlayer](images/01-destacados.png)

### Biblioteca

![Pantalla Biblioteca de MusicPlayer](images/02-biblioteca.png)

### Reproducción

![Pantalla Reproducción de MusicPlayer](images/03-reproduccion.png)

### Cola

![Pantalla Cola de MusicPlayer](images/04-cola.png)

### Configuración

![Pantalla Configuración de MusicPlayer](images/05-configuracion.png)

## 6. Compilar y probar

Desde la raíz del repositorio, en PowerShell:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
```

La APK de depuración aparece en `app\build\outputs\apk\debug\app-debug.apk`. Los requisitos y pasos de instalación están en el [README](../README.md).
