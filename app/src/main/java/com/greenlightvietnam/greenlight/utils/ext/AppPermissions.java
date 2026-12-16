package com.greenlightvietnam.greenlight.utils.ext;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import com.greenlightvietnam.greenlight.R;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.multi.MultiplePermissionsListener;
import java.util.Arrays;
import java.util.List;

public final class AppPermissions {
    private AppPermissions() {}

    public static void runWhenGranted(Activity activity, Runnable action, String... permissions) {
        if (Arrays.stream(permissions).allMatch(permission ->
                ContextCompat.checkSelfPermission(activity, permission) == PackageManager.PERMISSION_GRANTED)) {
            action.run();
            return;
        }
        Dexter.withContext(activity).withPermissions(permissions)
                .withListener(new MultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport result) {
                        if (activity.isFinishing() || activity.isDestroyed()) return;
                        if (result.areAllPermissionsGranted()) action.run();
                        else Toast.makeText(activity, R.string.permission_required_for_action, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onPermissionRationaleShouldBeShown(List<PermissionRequest> requests, PermissionToken token) {
                        token.continuePermissionRequest();
                    }
                }).check();
    }
}
