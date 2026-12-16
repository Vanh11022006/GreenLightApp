package com.greenlightvietnam.greenlight.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaScannerConnection;
import android.os.AsyncTask;
import android.os.Environment;
import android.util.Log;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

@SuppressWarnings("deprecation")
public final class DownloadsImage extends AsyncTask<String, Void, Boolean> {
    private final Context context;
    private final String fileName;
    private final Runnable onFinish;

    public DownloadsImage(Context context, String fileName, Runnable onFinish) {
        this.context = context;
        this.fileName = fileName;
        this.onFinish = onFinish;
    }

    @Override
    protected Boolean doInBackground(String... urls) {
        if (urls.length == 0 || urls[0] == null) return false;
        File directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (!directory.isDirectory() && !directory.mkdirs()) return false;
        File file = new File(directory, fileName + ".png");
        try (InputStream input = new URL(urls[0]).openStream()) {
            Bitmap image = BitmapFactory.decodeStream(input);
            if (image == null) return false;
            try (FileOutputStream output = new FileOutputStream(file)) {
                if (!image.compress(Bitmap.CompressFormat.PNG, 100, output)) return false;
            }
            MediaScannerConnection.scanFile(context, new String[]{file.getAbsolutePath()}, null, null);
            return true;
        } catch (IOException | SecurityException error) {
            Log.w("DownloadsImage", "Could not save image", error);
            return false;
        }
    }

    @Override
    protected void onPostExecute(Boolean saved) {
        Toast.makeText(context, saved ? "Tải ảnh thành công!" : "Không lưu được ảnh.", Toast.LENGTH_LONG).show();
        onFinish.run();
    }
}
