package com.greenlightvietnam.greenlight.ui.login;

import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityPolicyTermsBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;

public final class PolicyTermsActivity extends BaseActivity<ActivityPolicyTermsBinding> {
    private static final String POLICY_ID = "64dc8d20e2d69d8201af4c3a";

    public PolicyTermsActivity() {
        super(ActivityPolicyTermsBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar("Điều khoản và chính sách");
        binding.webView.loadUrl("file:///android_asset/greenlight-policy.html");
        String id = getIntent().getStringExtra("id");
        if (id == null || id.trim().isEmpty() || POLICY_ID.equals(id)) {
            return;
        }
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onGetTermsOfService(id),
                this, LoadingType.NOT, observer -> {
                    observer.onNext(article -> {
                        String content = article.data.content;
                        if (content != null && !content.trim().isEmpty()) {
                            binding.webView.loadDataWithBaseURL(null, content, "text/html", "UTF-8", null);
                        }
                    });
                });
    }
}
