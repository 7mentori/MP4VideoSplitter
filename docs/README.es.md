<p align="center"><img src="images/mark.svg" alt="MP4 Video Splitter" width="76"></p>

<h1 align="center">MP4 Video Splitter</h1>

<p align="center"><a href="../README.md">English</a>  ·  <a href="README.zh-TW.md">繁體中文</a>  ·  <a href="README.zh-CN.md">简体中文</a>  ·  <a href="README.ja.md">日本語</a>  ·  <a href="README.ko.md">한국어</a>  ·  <a href="README.fr.md">Français</a>  ·  <strong>Español</strong></p>

<p align="center"><strong>Divide un MP4 en clips más cortos en Android. La aplicación copia el vídeo y el audio originales sin volver a codificarlos.</strong></p>

<p align="center"><a href="https://github.com/7mentori/MP4VideoSplitter/releases/download/v1.1.0/MP4VideoSplitter-v1.1.0.apk"><strong>↓ Descargar APK · v1.1.0</strong></a> &nbsp; · &nbsp; <a href="https://github.com/7mentori/MP4VideoSplitter/releases/tag/v1.1.0">Notas de la versión</a> &nbsp; · &nbsp; Android 10+</p>

| Elegir un vídeo | Vista previa y división | Ajustes |
| :---: | :---: | :---: |
| ![Selección de un MP4 en la pantalla inicial](images/en/home.png) | ![Vista previa de Sunset.mp4 y selección del número de clips](images/en/preview.png) | ![Ajustes de idioma y apariencia en modo oscuro](images/en/settings.png) |

_Capturas de un emulador de Android 15 con el vídeo de demostración `Sunset.mp4` de 12 segundos. La interfaz aún no está disponible en español. Las capturas y los botones aparecen en inglés._

## Instalación y actualización

Descarga el APK firmado desde el enlace anterior en un dispositivo con Android 10 o posterior. Ábrelo y permite la instalación desde esa fuente si Android lo solicita.

> La versión estable usa el mismo APK que la beta 4. Android muestra `1.1.0-beta.4`. Si ya usas la beta 4, no hace falta reinstalarla. Puedes actualizar directamente desde la beta 3. Si usas v1.0.1, guarda una copia de los vídeos importantes y desinstala la aplicación anterior porque cambió la firma. Las betas 1 y 2 pueden seguir instaladas por separado.

## Cómo dividir tu primer vídeo

1. Pulsa **Choose video** y abre un MP4 desde el selector de archivos. Reproduce o pausa la vista previa. Toca el nombre del archivo para ver la resolución, los fotogramas por segundo y las pistas.
2. Elige **Equal parts** para obtener entre 2 y 10 partes iguales o **Duration** para fijar los segundos por clip. Mueve el control deslizante y revisa los cortes en la línea de tiempo.
3. Pulsa **Start splitting**. Mantén la aplicación en primer plano y la pantalla encendida. Para reproducir los clips, abre `Movies/VideoSplitter/` en el gestor de archivos.

### Ejemplo con un vídeo de 12 segundos

| Modo | Ajuste | Duraciones aproximadas |
| --- | --- | --- |
| Equal parts | 3 clips | 4 s + 4 s + 4 s |
| Duration | 5 segundos | 5 s + 5 s + 2 s |

<details>
<summary>Ver los dos modos y el resultado</summary>

| Partes iguales | Duración fija | Clips guardados |
| :---: | :---: | :---: |
| ![Línea de tiempo dividida en tres partes iguales](images/en/plan.png) | ![Clips de cinco segundos y un último clip más corto](images/en/duration.png) | ![Confirmación y carpeta de destino tras la división](images/en/done.png) |

</details>

El último clip conserva el tiempo restante. Al dividir en tres se generan los siguientes archivos. Si el nombre ya existe, se añade un sufijo como `_2` para evitar sobrescribirlo.

```text
Movies/VideoSplitter/
├── Sunset_001.mp4
├── Sunset_002.mp4
└── Sunset_003.mp4
```

## Idioma y apariencia

Toca el engranaje de la esquina superior derecha. Elige **Light** (claro), **Dark** (oscuro) o **Follow system** (sistema). El idioma puede seguir a Android de forma independiente o configurarse en inglés, chino tradicional, chino simplificado o japonés. Los cambios se guardan automáticamente. Desde Android 13, el idioma se sincroniza con los ajustes de idioma por aplicación.

## Formatos y límites

- **Entrada** — MP4 con una pista de vídeo H.264/AVC o H.265/HEVC, con o sin audio AAC. No se admiten muestras cifradas, otros formatos de audio ni varias pistas de vídeo.
- **Precisión** — Los cortes se ajustan a los fotogramas clave. La duración y los límites de las tramas AAC pueden variar ligeramente. Si los fotogramas clave están muy separados, usa menos clips o aumenta su duración. Las marcas de tiempo que retroceden, a veces por los fotogramas B, pueden impedir la exportación.
- **Salida** — Cancelar, cambiar de aplicación o bloquear la pantalla puede interrumpir la tarea. Se conservan los clips terminados y se elimina el incompleto. La aplicación comprueba las pistas, el fotograma clave inicial y la duración. Se pueden perder metadatos de la cámara e información HDR. Comprueba la reproducción y la sincronización antes de borrar el original.

## Compilación y pruebas

Instala JDK 17 o posterior, Android SDK 37 y Gradle 9.7.0. Ejecuta estos comandos desde la raíz del proyecto. El repositorio no incluye Gradle Wrapper.

```bash
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

APK de depuración → `app/build/outputs/apk/debug/app-debug.apk`

La firma usa las propiedades locales de Gradle. No publiques las credenciales en el repositorio.

```text
~/.gradle/gradle.properties
  MP4SPLITTER_STORE_FILE
  MP4SPLITTER_STORE_PASSWORD
  MP4SPLITTER_KEY_ALIAS
  MP4SPLITTER_KEY_PASSWORD
```

[Android · 技術說明（繁體中文）](android.zh-TW.md)
