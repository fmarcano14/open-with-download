# Open With Download

**Adds a "Download" option to Android's "Open with" dialog and Share sheet that saves the file straight into your Downloads folder with a single tap.**

Some apps let you open or share a file but give you no way to save it. You tap a PDF, a spreadsheet or a photo attachment, Android shows the **"Open with"** list, and every option there opens the file in some viewer. There is no **Save** or **Download** button, so the file stays locked inside the app that sent it, or you have to go the long way around through Google Drive or email it to yourself.

Open With Download fixes that. Install it once, and **Download** appears in that same list. Tap it, and the file is in your `Downloads` folder.

<p align="center"><img src="res/mipmap-xxxhdpi/ic_launcher.png" width="96" alt="Open With Download icon"></p>

**[⬇ Download the latest APK](https://github.com/fmarcano14/open-with-download/releases/latest)**

<p align="center">
  <img src="screenshots/open-with-download.png" width="360" alt="Download option highlighted in Android Open with dialog">
</p>

---

## Why Open With Download

### True one-tap saving
Tap **Download** and you're done. There is no folder picker to navigate, no details or preview screen to confirm, and no settings to configure first. A short message tells you the name the file was saved under, and the app closes itself.

### Works in both "Open with" and "Share", out of the box
- **"Open with"** (`ACTION_VIEW`): for apps that only offer to open a file. This works immediately after installing, with nothing to enable.
- **Share** (`ACTION_SEND`): for apps that only let you share a file. Choose **Download** from the Share sheet.

### Tiny and lightweight
The APK is about **50 KB**, written in pure Java with **zero third-party libraries or frameworks**. It has a single activity and does one job.

### Nothing runs in the background
- No background services and no persistent notifications.
- No RAM or battery use when you're not saving a file. It only runs for the moment it takes to copy the file.
- **No launcher icon.** It doesn't add clutter to your home screen or app drawer. It only shows up where you need it: in "Open with" and Share.

### Private by design
- **No internet permission.** The app cannot send anything anywhere.
- No analytics, no telemetry, no ads, no accounts.
- **No storage permission on Android 10 and newer.** It saves through Android's own `MediaStore.Downloads` system, which lets an app add files to `Downloads` without access to the rest of your storage. On Android 8 and 9 it asks for storage permission once, the first time you save a file, because those versions require it.

### Built for modern Android
Supports **Android 8.0 and newer** (minSdk 26), and targets Android 14 (targetSdk 34).

### Smart file names
- Keeps the file's original name whenever the sending app provides it.
- If a file arrives without an extension, it adds the right one based on the file type (for example `.pdf`), so your file manager can open it later.
- Cleans characters that aren't allowed in file names.
- If a file with the same name already exists in `Downloads`, it saves the new one as a numbered copy, such as `report (1).pdf`. On Android 8 and 9 the app checks for duplicates itself. On Android 10 and newer it relies on Android's media storage to pick a free name.

### Easy to audit, permissive license
The whole app is one Java file plus the manifest. Anyone can read it in a few minutes. It is released under the **MIT license**, so you are free to use, modify and redistribute it.

---

## Supported file formats

In **"Open with"**, **Download** appears for:

| Group | Formats |
| --- | --- |
| Documents & office | PDF, Word (`.doc`, `.docx`), Excel (`.xls`, `.xlsx`), CSV, PowerPoint (`.ppt`, `.pptx`), OpenDocument (`.odt`, `.ods`, `.odp`), plain text (`.txt`), Markdown (`.md`), JSON, XML, RTF |
| Archives & ebooks | ZIP, RAR, 7Z, GZ, TAR, EPUB |
| Media | All images, audio and video |
| Generic files | Files sent as generic binary data (`application/octet-stream`), which covers many downloads without a specific type |

In the **Share** sheet, **Download** is offered for any file type (`*/*`).

**Web links are intentionally not intercepted.** Open With Download only registers for `content://` and `file://` files and ignores `http://` and `https://` links, so it never gets in the way when you tap a normal web link.

> One file at a time: sharing several files at once (Share multiple) isn't supported in v1.0.0.

---

## Installation (step by step for beginners)

Open With Download isn't on the Google Play Store. You install it from its APK file, which is normal for open-source apps distributed through GitHub. It takes about a minute.

### Step 1: Download the APK on your Android phone
1. On your phone, open the **[Latest Release](https://github.com/fmarcano14/open-with-download/releases/latest)** page.
2. Under **Assets**, tap **`open-with-download-v1.0.0.apk`** (or the newest `.apk` listed).
3. If your browser asks whether to download the file, confirm.

### Step 2: Open the downloaded APK
- Tap **Open** in the download notification, or
- Open your **Files** app (on Samsung: **My Files → Downloads**), go to **Downloads**, and tap the APK.

### Step 3: Allow the installation
Because the APK doesn't come from the Play Store, Android may show a message like:

> *"For your security, your phone isn't allowed to install unknown apps from this source."*

This is a standard Android safety check. To continue:
1. Tap **Settings** on that message.
2. Turn on **Allow from this source**.
3. Go back (press the back button or gesture).
4. Tap **Install**, then **Done**.

You may also see a **Google Play Protect** message saying the app was made by an unknown developer, or asking you to scan it. That happens with independent apps that aren't on Google Play. If you see it, tap **More details**, then **Install anyway**. On some phones the **Install anyway** button is shown directly.

Afterwards you can turn **Allow from this source** back off for your browser or Files app in **Settings → Apps → Special access → Install unknown apps**. You don't need it again until you install an update.

### Step 4: Use it
1. Open a PDF or another file from an app that shows the **"Open with"** list (or tap **Share** on a file).
2. Tap **Download**.
3. If Android asks, tap **Just once**. Choose **Always** if you want that type of file to go straight to **Download** from now on. If you pick **Always** and later want the "Open with" list back, go to **Settings → Apps → Download → Open by default** (wording varies by phone) and tap **Clear defaults**.
4. You'll see a short message like *"Saved to Downloads: filename.pdf"*. The file is in your **Downloads** folder.

### Step 5: Uninstall (if you ever want to)
Open With Download has no icon on your home screen or in the app drawer, on purpose. To remove it:
1. Open **Settings → Apps**.
2. Find **Download** in the list.
3. Tap **Uninstall**.

---

## Requirements

- Android 8.0 (API 26) or newer.
- On Android 8 and 9, the app asks for storage permission the first time you save a file. On Android 10 and newer, no storage permission is needed.

## Privacy

No data is collected, stored outside your device, or transmitted. The app has no internet permission.

## Build from source

Requires Android SDK build-tools 34, the `android-34` platform (`android.jar`), JDK 17, and Python 3 with Pillow. Edit the tool and keystore paths in `build.sh` (or set `KEYSTORE_PATH` and `KEYSTORE_ENV_PATH`), then run:

```bash
./build.sh
```

## License

[MIT](LICENSE)
