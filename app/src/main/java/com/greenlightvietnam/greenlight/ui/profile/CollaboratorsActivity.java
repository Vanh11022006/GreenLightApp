package com.greenlightvietnam.greenlight.ui.profile;

import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.request.CollaboratorsRequestModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityCollaboratorsBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.utils.ext.TextInputListeners;
import com.greenlightvietnam.greenlight.ui.base.FormField;

public final class CollaboratorsActivity extends BaseActivity<ActivityCollaboratorsBinding> {
    public CollaboratorsActivity() {
        super(ActivityCollaboratorsBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar("Trở thành cộng tác viên");
        binding.btnSave.setOnClickListener(view -> submit());
        watchInput(binding.edtName);
        watchInput(binding.edtAccount);
        watchInput(binding.edtEmail);
        updateButton();
    }

    private void watchInput(FormField input) {
        TextInputListeners.afterTextChanged(input, text -> {
            updateButton();
        });
    }

    private void updateButton() {
        boolean ready = valid(binding.edtName) && valid(binding.edtAccount) && valid(binding.edtEmail);
        binding.btnSave.setEnabled(ready);
        binding.btnSave.setBackgroundResource(ready ? R.color.colorPrimary : R.color.backgroundBtnDisable);
    }

    private boolean valid(FormField value) {
        return value.getText() != null && !value.getText().isEmpty();
    }

    private void submit() {
        var payload = new CollaboratorsRequestModel(binding.edtNote.getText().toString().trim(),
                binding.edtEmail.getText(), binding.edtName.getText(), binding.edtAccount.getText());
        LifecycleRequests.subscribeUntilDestroyCheckSuccess(repository.onSubmitCtv(payload), this,
                LoadingType.SHOW_SHADOW, observer -> {
                    observer.onNext(result -> {
                        finish();
                    });
                });
    }
}
