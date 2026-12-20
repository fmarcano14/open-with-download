package io.github.fmarcano14.openwithdownload;

import android.Manifest;
import android.app.Activity;
import android.content.ClipData;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.util.Log;
import android.webkit.MimeTypeMap;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

public class DownloadActivity extends Activity {

    private static final String TAG = "OpenWithDownload";
    private static final String DEFAULT_BASENAME = "download";
    private static final String DEFAULT_MIME = "application/octet-stream";
    private static final int BUFFER_SIZE = 8192;
    private static final int REQ_WRITE_STORAGE = 1001;
    private static final Pattern PERCENT_ENCODED = Pattern.compile("%[0-9A-Fa-f]{2}");

    private static final Map<String, String> FALLBACK_MIME_TO_EXT = new HashMap<>();
    private static final Map<String, String> FALLBACK_EXT_TO_MIME = new HashMap<>();

    static {
        FALLBACK_MIME_TO_EXT.put("application/pdf", "pdf");
        FALLBACK_MIME_TO_EXT.put("application/msword", "doc");
        FALLBACK_MIME_TO_EXT.put(
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "docx");
        FALLBACK_MIME_TO_EXT.put("application/vnd.ms-excel", "xls");
        FALLBACK_MIME_TO_EXT.put(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "xlsx");
        FALLBACK_MIME_TO_EXT.put("text/csv", "csv");
        FALLBACK_MIME_TO_EXT.put("text/comma-separated-values", "csv");
        FALLBACK_MIME_TO_EXT.put("application/vnd.ms-powerpoint", "ppt");
        FALLBACK_MIME_TO_EXT.put(
                "application/vnd.openxmlformats-officedocument.presentationml.presentation", "pptx");
        FALLBACK_MIME_TO_EXT.put("application/vnd.oasis.opendocument.text", "odt");
        FALLBACK_MIME_TO_EXT.put("application/vnd.oasis.opendocument.spreadsheet", "ods");
        FALLBACK_MIME_TO_EXT.put("application/vnd.oasis.opendocument.presentation", "odp");
        FALLBACK_MIME_TO_EXT.put("text/plain", "txt");
        FALLBACK_MIME_TO_EXT.put("text/markdown", "md");
        FALLBACK_MIME_TO_EXT.put("text/x-markdown", "md");
        FALLBACK_MIME_TO_EXT.put("application/json", "json");
        FALLBACK_MIME_TO_EXT.put("application/xml", "xml");
        FALLBACK_MIME_TO_EXT.put("text/xml", "xml");
        FALLBACK_MIME_TO_EXT.put("application/rtf", "rtf");
        FALLBACK_MIME_TO_EXT.put("text/rtf", "rtf");
        FALLBACK_MIME_TO_EXT.put("application/zip", "zip");
        FALLBACK_MIME_TO_EXT.put("application/x-zip-compressed", "zip");
        FALLBACK_MIME_TO_EXT.put("application/vnd.rar", "rar");
        FALLBACK_MIME_TO_EXT.put("application/x-rar-compressed", "rar");
        FALLBACK_MIME_TO_EXT.put("application/x-7z-compressed", "7z");
        FALLBACK_MIME_TO_EXT.put("application/gzip", "gz");
        FALLBACK_MIME_TO_EXT.put("application/x-gzip", "gz");
        FALLBACK_MIME_TO_EXT.put("application/x-tar", "tar");
        FALLBACK_MIME_TO_EXT.put("application/epub+zip", "epub");
        FALLBACK_MIME_TO_EXT.put("image/jpeg", "jpg");
        FALLBACK_MIME_TO_EXT.put("image/png", "png");
        FALLBACK_MIME_TO_EXT.put("image/gif", "gif");
        FALLBACK_MIME_TO_EXT.put("image/webp", "webp");
        FALLBACK_MIME_TO_EXT.put("image/svg+xml", "svg");
        FALLBACK_MIME_TO_EXT.put("audio/mpeg", "mp3");
        FALLBACK_MIME_TO_EXT.put("audio/ogg", "ogg");
        FALLBACK_MIME_TO_EXT.put("audio/wav", "wav");
        FALLBACK_MIME_TO_EXT.put("video/mp4", "mp4");
        FALLBACK_MIME_TO_EXT.put("video/webm", "webm");
        FALLBACK_MIME_TO_EXT.put("video/x-matroska", "mkv");

        FALLBACK_EXT_TO_MIME.put("pdf", "application/pdf");
        FALLBACK_EXT_TO_MIME.put("doc", "application/msword");
        FALLBACK_EXT_TO_MIME.put(
                "docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        FALLBACK_EXT_TO_MIME.put("xls", "application/vnd.ms-excel");
        FALLBACK_EXT_TO_MIME.put(
                "xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        FALLBACK_EXT_TO_MIME.put("csv", "text/csv");
        FALLBACK_EXT_TO_MIME.put("ppt", "application/vnd.ms-powerpoint");
        FALLBACK_EXT_TO_MIME.put(
                "pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation");
        FALLBACK_EXT_TO_MIME.put("odt", "application/vnd.oasis.opendocument.text");
        FALLBACK_EXT_TO_MIME.put("ods", "application/vnd.oasis.opendocument.spreadsheet");
        FALLBACK_EXT_TO_MIME.put("odp", "application/vnd.oasis.opendocument.presentation");
        FALLBACK_EXT_TO_MIME.put("txt", "text/plain");
        FALLBACK_EXT_TO_MIME.put("md", "text/markdown");
        FALLBACK_EXT_TO_MIME.put("markdown", "text/markdown");
        FALLBACK_EXT_TO_MIME.put("json", "application/json");
        FALLBACK_EXT_TO_MIME.put("xml", "application/xml");
        FALLBACK_EXT_TO_MIME.put("rtf", "application/rtf");
        FALLBACK_EXT_TO_MIME.put("zip", "application/zip");
        FALLBACK_EXT_TO_MIME.put("rar", "application/vnd.rar");
        FALLBACK_EXT_TO_MIME.put("7z", "application/x-7z-compressed");
        FALLBACK_EXT_TO_MIME.put("gz", "application/gzip");
        FALLBACK_EXT_TO_MIME.put("tar", "application/x-tar");
        FALLBACK_EXT_TO_MIME.put("epub", "application/epub+zip");
    }

    private Uri pendingUri;
    private String pendingIntentType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        final Context appContext = getApplicationContext();
        final Intent intent = getIntent();
        final String action = (intent != null) ? intent.getAction() : null;
        final Uri sourceUri = extractUri(intent);

        if (sourceUri == null) {
            if (Intent.ACTION_SEND.equals(action)) {
                Log.i(TAG, "ACTION_SEND intent had no file URI");
                Toast.makeText(appContext, R.string.no_file_attached, Toast.LENGTH_LONG).show();
            } else {
                Log.e(TAG, "No usable file URI found in intent");
                Toast.makeText(appContext, R.string.could_not_save, Toast.LENGTH_LONG).show();
            }
            finish();
            return;
        }

        final String intentType = intent.getType();

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
                && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
            pendingUri = sourceUri;
            pendingIntentType = intentType;
            requestPermissions(
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    REQ_WRITE_STORAGE
            );
            return;
        }

        startDownload(appContext, sourceUri, intentType);
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQ_WRITE_STORAGE) {
            return;
        }

        final Context appContext = getApplicationContext();
        if (grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED
                && pendingUri != null) {
            Uri uri = pendingUri;
            String intentType = pendingIntentType;
            pendingUri = null;
            pendingIntentType = null;
            startDownload(appContext, uri, intentType);
        } else {
            pendingUri = null;
            pendingIntentType = null;
            Log.w(TAG, "WRITE_EXTERNAL_STORAGE permission denied");
            Toast.makeText(appContext, R.string.could_not_save, Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void startDownload(
            final Context appContext, final Uri sourceUri, final String intentType) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                String savedName = null;
                try {
                    savedName = copyFileToDownloads(appContext, sourceUri, intentType);
                } catch (SecurityException e) {
                    Log.e(TAG, "Permission error reading/saving URI: " + sourceUri, e);
                } catch (Exception e) {
                    Log.e(TAG, "Failed to save file from URI: " + sourceUri, e);
                }

                final String resultName = savedName;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (resultName != null) {
                                Toast.makeText(
                                        appContext,
                                        appContext.getString(
                                                R.string.saved_to_downloads, resultName),
                                        Toast.LENGTH_LONG
                                ).show();
                            } else {
                                Toast.makeText(
                                        appContext,
                                        R.string.could_not_save,
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        } finally {
                            finish();
                        }
                    }
                });
            }
        }, "OpenWithDownloadWorker").start();
    }

    private Uri extractUri(Intent intent) {
        if (intent == null) {
            return null;
        }
        String action = intent.getAction();
        Uri uri = null;
        if (Intent.ACTION_SEND.equals(action)) {
            uri = filterUsableUri(getStreamExtra(intent));
        } else if (Intent.ACTION_VIEW.equals(action)) {
            uri = filterUsableUri(intent.getData());
        } else {
            uri = filterUsableUri(intent.getData());
        }

        if (uri == null) {
            ClipData clipData = intent.getClipData();
            if (clipData != null && clipData.getItemCount() > 0) {
                ClipData.Item item = clipData.getItemAt(0);
                if (item != null) {
                    uri = filterUsableUri(item.getUri());
                }
            }
        }
        return uri;
    }

    private Uri filterUsableUri(Uri uri) {
        if (uri == null) {
            return null;
        }
        String scheme = uri.getScheme();
        if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) {
            return null;
        }
        return uri;
    }

    @SuppressWarnings("deprecation")
    private Uri getStreamExtra(Intent intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri.class);
        }
        return intent.getParcelableExtra(Intent.EXTRA_STREAM);
    }

    private String copyFileToDownloads(
            Context appContext, Uri sourceUri, String intentType) throws IOException {
        ContentResolver resolver = appContext.getContentResolver();
        String baseName = resolveBaseFileName(resolver, sourceUri);
        String mimeType = resolveMimeType(resolver, sourceUri, intentType, baseName);
        String requestedName = ensureExtension(baseName, mimeType);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return saveWithMediaStore(resolver, sourceUri, requestedName, mimeType);
        } else {
            return saveLegacy(appContext, resolver, sourceUri, requestedName, mimeType);
        }
    }

    private String resolveBaseFileName(ContentResolver resolver, Uri uri) {
        String name = queryDisplayName(resolver, uri);

        if (name == null || name.trim().isEmpty()) {
            String segment = uri.getLastPathSegment();
            if (segment != null && !segment.trim().isEmpty()) {
                if (PERCENT_ENCODED.matcher(segment).find()) {
                    segment = Uri.decode(segment);
                }
                name = segment;
            }
        }

        if (name == null || name.trim().isEmpty()) {
            return DEFAULT_BASENAME;
        }

        int lastSlash = name.lastIndexOf('/');
        if (lastSlash >= 0) {
            name = name.substring(lastSlash + 1);
        }

        name = sanitizeFileName(name);
        if (name.isEmpty() || ".".equals(name) || "..".equals(name) || isOnlyDots(name)) {
            return DEFAULT_BASENAME;
        }

        if (name.startsWith(".") && name.length() > 1 && !name.endsWith(".")) {
            name = DEFAULT_BASENAME + name;
        }

        return name;
    }

    private String resolveMimeType(
            ContentResolver resolver, Uri uri, String intentType, String fileName) {
        String mime = null;
        try {
            mime = normalizeMime(resolver.getType(uri));
        } catch (Exception e) {
            Log.w(TAG, "Unable to query MIME type for " + uri, e);
        }

        if (mime == null) {
            mime = normalizeMime(intentType);
        }

        if (mime == null) {
            String ext = extractExtension(fileName);
            if (ext != null) {
                mime = normalizeMime(MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext));
                if (mime == null) {
                    mime = FALLBACK_EXT_TO_MIME.get(ext);
                }
            }
        }

        return (mime != null) ? mime : DEFAULT_MIME;
    }

    private String normalizeMime(String raw) {
        if (raw == null) {
            return null;
        }
        String s = raw.trim();
        int semi = s.indexOf(';');
        if (semi >= 0) {
            s = s.substring(0, semi).trim();
        }
        s = s.toLowerCase(Locale.ROOT);
        if (s.isEmpty() || s.indexOf('*') >= 0) {
            return null;
        }
        return s;
    }

    private String extractExtension(String fileName) {
        if (fileName == null) {
            return null;
        }
        int dot = fileName.lastIndexOf('.');
        if (dot <= 0 || dot >= fileName.length() - 1) {
            return null;
        }
        return fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private String ensureExtension(String name, String mimeType) {
        int lastDot = name.lastIndexOf('.');
        boolean hasExtension = lastDot > 0 && lastDot < name.length() - 1;
        if (hasExtension) {
            return name;
        }

        String ext = resolveExtensionFromMime(mimeType);
        if (ext == null || ext.isEmpty()) {
            return name;
        }

        String base = name;
        while (base.endsWith(".")) {
            base = base.substring(0, base.length() - 1);
        }
        if (base.isEmpty() || isOnlyDots(base)) {
            base = DEFAULT_BASENAME;
        } else if (base.startsWith(".")) {
            base = DEFAULT_BASENAME + base;
        }
        return base + "." + ext;
    }

    private String resolveExtensionFromMime(String mimeType) {
        if (mimeType == null || mimeType.isEmpty() || DEFAULT_MIME.equals(mimeType)) {
            return null;
        }
        String ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType);
        if (ext != null && !ext.trim().isEmpty()) {
            return ext.trim().toLowerCase(Locale.ROOT);
        }
        return FALLBACK_MIME_TO_EXT.get(mimeType);
    }

    private boolean isOnlyDots(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) != '.') {
                return false;
            }
        }
        return !s.isEmpty();
    }

    private String queryDisplayName(ContentResolver resolver, Uri uri) {
        if (uri == null || !"content".equalsIgnoreCase(uri.getScheme())) {
            return null;
        }
        try (Cursor cursor = resolver.query(
                uri,
                new String[]{OpenableColumns.DISPLAY_NAME},
                null,
                null,
                null
        )) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0 && !cursor.isNull(idx)) {
                    return cursor.getString(idx);
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Unable to query DISPLAY_NAME for " + uri, e);
        }
        return null;
    }

    private String sanitizeFileName(String raw) {
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c < 0x20 || c == 0x7F
                    || c == '/' || c == '\\' || c == ':' || c == '*'
                    || c == '?' || c == '"' || c == '<' || c == '>' || c == '|') {
                sb.append('_');
            } else {
                sb.append(c);
            }
        }
        return sb.toString().trim();
    }

    private String saveWithMediaStore(
            ContentResolver resolver, Uri sourceUri, String fileName, String mimeType)
            throws IOException {
        InputStream in = null;
        OutputStream out = null;
        Uri targetUri = null;
        boolean success = false;
        try {
            in = resolver.openInputStream(sourceUri);
            if (in == null) {
                throw new IOException("openInputStream returned null for " + sourceUri);
            }

            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            values.put(MediaStore.MediaColumns.IS_PENDING, 1);

            targetUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (targetUri == null) {
                throw new IOException("MediaStore insert returned null");
            }

            out = resolver.openOutputStream(targetUri);
            if (out == null) {
                throw new IOException("openOutputStream returned null for " + targetUri);
            }

            copyStream(in, out);
            out.flush();
            out.close();
            out = null;

            ContentValues doneValues = new ContentValues();
            doneValues.put(MediaStore.MediaColumns.IS_PENDING, 0);
            resolver.update(targetUri, doneValues, null, null);
            success = true;

            String finalName = queryDisplayName(resolver, targetUri);
            return (finalName != null && !finalName.trim().isEmpty()) ? finalName : fileName;
        } finally {
            closeQuietly(in);
            closeQuietly(out);
            if (!success && targetUri != null) {
                try {
                    resolver.delete(targetUri, null, null);
                } catch (Exception e) {
                    Log.w(TAG, "Failed to clean up pending MediaStore row: " + targetUri, e);
                }
            }
        }
    }

    @SuppressWarnings("deprecation")
    private String saveLegacy(
            Context appContext,
            ContentResolver resolver,
            Uri sourceUri,
            String fileName,
            String mimeType) throws IOException {
        File downloadsDir = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS
        );
        if (!downloadsDir.exists() && !downloadsDir.mkdirs()) {
            if (!downloadsDir.isDirectory()) {
                throw new IOException("Failed to create downloads directory: " + downloadsDir);
            }
        }

        File outFile = resolveUniqueLegacyFile(downloadsDir, fileName);
        InputStream in = null;
        OutputStream out = null;
        boolean success = false;
        try {
            in = resolver.openInputStream(sourceUri);
            if (in == null) {
                throw new IOException("openInputStream returned null for " + sourceUri);
            }

            out = new FileOutputStream(outFile);
            copyStream(in, out);
            out.flush();
            out.close();
            out = null;
            success = true;
        } finally {
            closeQuietly(in);
            closeQuietly(out);
            if (!success && outFile.exists()) {
                if (!outFile.delete()) {
                    Log.w(TAG, "Failed to delete partial file: " + outFile);
                }
            }
        }

        MediaScannerConnection.scanFile(
                appContext,
                new String[]{outFile.getAbsolutePath()},
                new String[]{mimeType},
                null
        );
        return outFile.getName();
    }

    private File resolveUniqueLegacyFile(File dir, String fileName) {
        File candidate = new File(dir, fileName);
        if (!candidate.exists()) {
            return candidate;
        }

        String base;
        String ext;
        int dotIdx = fileName.lastIndexOf('.');
        if (dotIdx > 0) {
            base = fileName.substring(0, dotIdx);
            ext = fileName.substring(dotIdx);
        } else {
            base = fileName;
            ext = "";
        }

        int counter = 1;
        while (candidate.exists()) {
            candidate = new File(dir, base + " (" + counter + ")" + ext);
            counter++;
        }
        return candidate;
    }

    private void copyStream(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[BUFFER_SIZE];
        int bytesRead;
        while ((bytesRead = in.read(buffer)) != -1) {
            out.write(buffer, 0, bytesRead);
        }
    }

    private void closeQuietly(InputStream in) {
        if (in != null) {
            try {
                in.close();
            } catch (IOException e) {
                Log.w(TAG, "Error closing InputStream", e);
            }
        }
    }

    private void closeQuietly(OutputStream out) {
        if (out != null) {
            try {
                out.close();
            } catch (IOException e) {
                Log.w(TAG, "Error closing OutputStream", e);
            }
        }
    }
}
