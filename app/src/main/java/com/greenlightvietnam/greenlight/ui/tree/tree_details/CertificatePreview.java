package com.greenlightvietnam.greenlight.ui.tree.tree_details;

import android.view.View;
import com.bumptech.glide.Glide;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.databinding.ViewCertificatePreviewBinding;
import com.greenlightvietnam.greenlight.utils.ext.ImageExt;

public final class CertificatePreview {
    private CertificatePreview() {}

    public static void load(ViewCertificatePreviewBinding preview, String url) {
        Glide.with(preview.imageCertification).clear(preview.imageCertification);
        if (url == null || url.trim().isEmpty()) {
            showStatus(preview, R.string.certificate_image_unavailable);
            return;
        }
        showStatus(preview, R.string.certificate_image_loading);
        ImageExt.loadCertificate(preview.imageCertification, url, loaded -> {
            if (loaded) preview.certificatePreviewStatus.setVisibility(View.GONE);
            else showStatus(preview, R.string.certificate_image_error);
        });
    }

    public static void showStatus(ViewCertificatePreviewBinding preview, int message) {
        preview.tvCertificateImageStatus.setText(message);
        preview.certificatePreviewStatus.setVisibility(View.VISIBLE);
    }
}
