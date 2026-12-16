package com.greenlightvietnam.greenlight.ui.profile;

import android.content.Intent;
import android.view.View;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityDigitalCertificateListBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.profile.adapter.DigitalCertificateAdapter;
import com.greenlightvietnam.greenlight.ui.tree.tree_details.DigitalCertificateActivity;
import androidx.recyclerview.widget.RecyclerView;

public final class DigitalCertificateListActivity extends BaseActivity<ActivityDigitalCertificateListBinding> {
    private final DigitalCertificateAdapter adapter = new DigitalCertificateAdapter();

    public DigitalCertificateListActivity() {
        super(ActivityDigitalCertificateListBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar(getString(R.string.certificate_title));
        adapter.setRecyclerView(binding.rvDigitalCertificate, null, RecyclerView.VERTICAL);
        adapter.setOnAdapterListener((action, item, position) -> startActivity(new Intent(this, DigitalCertificateActivity.class)
                .putExtra("certification", item.image).putExtra("projectName", item.nameFile).putExtra("isView", true)));
        binding.btnRetryCertificates.setOnClickListener(view -> loadCertificates());
        loadCertificates();
    }

    private void loadCertificates() {
        showStatus(R.string.certificates_loading, false);
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onCertification(), this, LoadingType.NOT, observer -> {
            observer.onNext(response -> {
                if (response.list == null || response.list.isEmpty()) {
                    showStatus(R.string.certificates_empty, false);
                    return;
                }
                binding.certificateListStatus.setVisibility(View.GONE);
                binding.rvDigitalCertificate.setVisibility(View.VISIBLE);
                adapter.setItems(response.list, 0);
            });
            observer.onError((message, code, type) -> showStatus(R.string.certificates_error, true));
        });
    }

    private void showStatus(int message, boolean retry) {
        binding.rvDigitalCertificate.setVisibility(View.GONE);
        binding.tvCertificateListStatus.setText(message);
        binding.certificateListStatus.setVisibility(View.VISIBLE);
        binding.btnRetryCertificates.setVisibility(retry ? View.VISIBLE : View.GONE);
    }
}
