package com.greenlightvietnam.greenlight.utils.ext;

import android.Manifest;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.greenlightvietnam.greenlight.R;
import com.zhihu.matisse.Matisse;
import com.zhihu.matisse.MimeType;
import com.zhihu.matisse.engine.impl.GlideEngine;
import com.zhihu.matisse.internal.entity.CaptureStrategy;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Set;

public final class ActivityActions {
    private ActivityActions() {
    }

    public static void setTransparentActivity(Activity activity) {
        activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        WindowManager.LayoutParams attributes = activity.getWindow().getAttributes();
        attributes.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        activity.getWindow().setAttributes(attributes);
    }

    public static void switchFragment(AppCompatActivity activity, ViewGroup container, Fragment fragment) {
        var manager = activity.getSupportFragmentManager();
        if (manager.isStateSaved()) return;
        String tag = fragment.getClass().getSimpleName();
        Fragment current = manager.findFragmentByTag(tag);
        var transaction = manager.beginTransaction().setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE);
        for (Fragment existing : manager.getFragments()) {
            if (existing.getId() == container.getId() && existing != current) transaction.hide(existing);
        }
        if (current != null && current.isAdded()) transaction.show(current);
        else transaction.add(container.getId(), fragment, tag);
        transaction.commitNow();
    }

    public static void onGetFile(AppCompatActivity activity, Set<MimeType> types, int max, int code) {
        String[] permissions = Build.VERSION.SDK_INT < 32
                ? new String[]{Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE}
                : new String[]{Manifest.permission.CAMERA};
        AppPermissions.runWhenGranted(activity, () -> {
            Matisse.from(activity).choose(types).showSingleMediaType(true).capture(true)
                    .captureStrategy(new CaptureStrategy(true, activity.getPackageName() + ".provider"))
                    .countable(true).maxSelectable(max)
                    .gridExpectedSize(activity.getResources().getDimensionPixelSize(R.dimen._120sdp))
                    .restrictOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED)
                    .thumbnailScale(0.85f).imageEngine(new GlideEngine()).forResult(code);
        }, permissions);
    }

    public static void callPhone(Activity activity, String phone) {
        activity.startActivity(new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null)));
    }

    public static String getFileName(Context context, Uri uri) {
        if (!ContentResolver.SCHEME_CONTENT.equals(uri.getScheme())) {
            String path = uri.getPath();
            return path == null ? null : new File(path).getName();
        }
        try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
            if (cursor == null || !cursor.moveToFirst()) return null;
            int column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            return column == -1 ? null : cursor.getString(column);
        } catch (RuntimeException error) {
            return null;
        }
    }

    public static String takeScreenshot(Activity activity) {
        View root = activity.getWindow().getDecorView().getRootView();
        if (root.getWidth() <= 0 || root.getHeight() <= 0) return "";
        Bitmap bitmap = Bitmap.createBitmap(root.getWidth(), root.getHeight(), Bitmap.Config.ARGB_8888);
        root.draw(new Canvas(bitmap));
        String name = "mobcrab" + SystemClock.currentThreadTimeMillis() + ".png";
        File path = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM), name);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentResolver resolver = activity.getContentResolver();
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "image/png");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DCIM);
                Uri uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return "";
                try (OutputStream output = resolver.openOutputStream(uri)) {
                    if (output == null || !bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) return "";
                }
            } else {
                File parent = path.getParentFile();
                if (parent != null && !parent.isDirectory() && !parent.mkdirs()) return "";
                try (OutputStream output = new FileOutputStream(path)) {
                    if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) return "";
                }
            }
            return path.getAbsolutePath();
        } catch (IOException | SecurityException error) {
            return "";
        } finally {
            bitmap.recycle();
        }
    }
}
