package com.greenlightvietnam.greenlight.ui.qrcode;

import android.content.Intent;
import android.view.View;
import com.budiyev.android.codescanner.CodeScanner;
import com.budiyev.android.codescanner.ScanMode;
import com.google.zxing.BarcodeFormat;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.databinding.ActivityScanQrCodeBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import java.util.Collections;

public final class ScanQrCodeActivity extends BaseActivity<ActivityScanQrCodeBinding> {
    public static final String EXTRA_REFERRAL_CODE = "qrcode";

    private CodeScanner scanner;
    private boolean previewActive;

    public ScanQrCodeActivity() {
        super(ActivityScanQrCodeBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar(getString(R.string.scan_referral_code), null);
        var binding = getBinding();
        scanner = new CodeScanner(this, binding.scannerView);
        scanner.setFormats(Collections.singletonList(BarcodeFormat.QR_CODE));
        scanner.setScanMode(ScanMode.SINGLE);
        scanner.setDecodeCallback(result -> runOnUiThread(() -> deliverCode(result.getText())));
        binding.scannerView.setOnClickListener(view -> startPreview());
        binding.retryReferralQr.setOnClickListener(view -> startPreview());
    }

    @Override
    protected void onResume() {
        super.onResume();
        previewActive = true;
        if (getBinding().referralQrError.getVisibility() != View.VISIBLE) startPreview();
    }

    @Override
    protected void onPause() {
        previewActive = false;
        scanner.releaseResources();
        super.onPause();
    }

    private void startPreview() {
        getBinding().referralQrError.setVisibility(View.GONE);
        scanner.startPreview();
    }

    private void deliverCode(String payload) {
        if (!previewActive || isFinishing() || isDestroyed()) return;
        String code = ReferralQrCode.read(payload);
        if (code == null) {
            getBinding().referralQrError.setVisibility(View.VISIBLE);
            return;
        }
        setResult(RESULT_OK, new Intent().putExtra(EXTRA_REFERRAL_CODE, code));
        finish();
    }
}
