# Open With Download

Adds a **Download** option to Android's **Open with** dialog and the **Share** sheet that saves the file straight into your Downloads folder with one tap.

## Features

- Works from both **Open with** (`ACTION_VIEW`) and **Share** (`ACTION_SEND`)
- One tap, no folder picker or confirmation screen
- Supports documents and office files (PDF, DOC/DOCX, XLS/XLSX, CSV, PPT/PPTX, ODT/ODS/ODP, TXT, Markdown, JSON, XML, RTF), archives and ebooks (ZIP, RAR, 7Z, GZ, TAR, EPUB), media (images, audio, video), generic binary files, and any file shared via the Share sheet
- Tiny (~50 KB), pure Java, zero third-party dependencies
- No internet permission, no background services, no launcher icon

## Install

1. Download the APK from the [Releases](../../releases) page.
2. Open the APK on your Android device and allow installing from unknown apps if prompted.

> **Note:** Open With Download has no launcher icon on your home screen. To uninstall it, go to **Settings > Apps > Download**.

## Requirements

- Android 8.0+ (API 26)
- On Android 8–9, it asks for storage permission the first time you save a file. On Android 10+, no storage permission is required.

## Build from source

Requires Android SDK build-tools 34, `android-34` platform (`android.jar`), JDK 17, and Python 3 with Pillow. Edit the tool and keystore paths in `build.sh` (or set `KEYSTORE_PATH` and `KEYSTORE_ENV_PATH`), then run:

```bash
./build.sh
```

## Privacy

No data is collected, stored externally, or transmitted. The app requests no network permissions.

## License

[MIT](LICENSE)
