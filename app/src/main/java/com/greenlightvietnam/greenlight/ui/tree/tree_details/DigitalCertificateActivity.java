package com.greenlightvietnam.greenlight.ui.tree.tree_details;

import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityDigitalCertificateBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.profile.ContractActivity;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;

public final class DigitalCertificateActivity extends BaseActivity<ActivityDigitalCertificateBinding> {
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ActivityResultLauncher<Intent> contract = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), this::finishIfRequested);
    private String transactionId;
    private final Runnable poll = this::loadCertificate;

    public DigitalCertificateActivity() {
        super(ActivityDigitalCertificateBinding::inflate);
    }

    @Override
    public void onCreate() {
        Intent intent = getIntent();
        transactionId = intent.getStringExtra("transactionId");
        String certificate = intent.getStringExtra("certification");
        boolean viewOnly = intent.getBooleanExtra("isView", false);
        binding.include.tvCategory.setText(R.string.certificate_title);
        binding.tvProjectName.setText(intent.getStringExtra("projectName"));
        binding.viewBtn.setVisibility(viewOnly ? View.GONE : binding.viewBtn.getVisibility());
        binding.tvNote.setVisibility(viewOnly ? View.GONE : binding.tvNote.getVisibility());
        if (!viewOnly) binding.include.btnBack.setVisibility(View.GONE);
        binding.include.btnBack.setOnClickListener(view -> finish());
        binding.btnComplete.setOnClickListener(view -> finishWithResult());
        binding.btnContract.setOnClickListener(view -> contract.launch(new Intent(this, ContractActivity.class)));

        if (certificate != null && !certificate.isEmpty()) {
            showCertificate(certificate);
        } else if (transactionId != null && !transactionId.isEmpty()) {
            CertificatePreview.showStatus(binding.certificatePreview, R.string.certificate_image_loading);
            main.postDelayed(poll, 1000);
        }
    }

    private void loadCertificate() {
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onCheckStatusTransaction(transactionId), this, LoadingType.NOT, observer -> {
            observer.onError((message, code, type) -> {
                CertificatePreview.showStatus(binding.certificatePreview, R.string.certificate_image_error);
                main.postDelayed(poll, 1000);
            });
            observer.onNext(response -> {
                if (response.certification == null || response.certification.isEmpty()) main.postDelayed(poll, 1000);
                else showCertificate(response.certification);
            });
        });
    }

    private void showCertificate(String url) {
        CertificatePreview.load(binding.certificatePreview, url);
    }

    private void finishWithResult() {
        setResult(RESULT_OK, new Intent().putExtra("code", Defaults.FINISH_ACTIVITY));
        finish();
    }

    @Override
    public void onBackPressed() {
        finishWithResult();
    }

    @Override
    protected void onDestroy() {
        main.removeCallbacks(poll);
        super.onDestroy();
    }
}
