package com.greenlightvietnam.greenlight.ui.give_a_gift;

import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.request.TransactionTreeRequestModel;
import com.greenlightvietnam.greenlight.databinding.ActivityGiftRecipientInforBinding;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.tree.SelectProjectTypeEnum;
import com.greenlightvietnam.greenlight.ui.tree.tree_details.SelectProjectActivity;
import com.greenlightvietnam.greenlight.utils.ext.PhoneAndTime;
import com.greenlightvietnam.greenlight.ui.base.FormField;
import com.greenlightvietnam.greenlight.utils.ext.Keyboard;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class GiftRecipientInfoActivity extends BaseActivity<ActivityGiftRecipientInforBinding> {
    private final ActivityResultLauncher<Intent> selectProject = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), this::finishIfRequested);
    private String date = "";

    public GiftRecipientInfoActivity() {
        super(ActivityGiftRecipientInforBinding::inflate);
    }

    @Override
    public void onCreate() {
        isAutoCheckHiderKeyboard = false;
        initViewTopBar(getString(R.string.give_a_gift));
        binding.linearLayout7.setOnClickListener(view -> Keyboard.hideSoftKeyboard(this));
        binding.btnNext.setOnClickListener(view -> proceed());
        watch(binding.edtName);
        watch(binding.edtPhone.getEditText());
        watch(binding.edtEmail.getEditText());
        binding.btnNow.setOnClickListener(view -> schedule(false));
        binding.btnTimer.setOnClickListener(view -> schedule(true));
        binding.cdrvCalendar.setMinDate(java.time.LocalDate.now().atStartOfDay(java.time.ZoneId.systemDefault())
                .toInstant().toEpochMilli());
        binding.cdrvCalendar.listen(true, (start, end) ->
                date = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(start.getTime()));
        binding.btnNsDate.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()));
        binding.btnNsDate.setOnClickListener(view -> {
            Calendar now = Calendar.getInstance();
            new android.app.TimePickerDialog(this, (picker, hour, minute) ->
                    binding.btnNsDate.setText(String.format(Locale.ROOT, "%02d:%02d", hour, minute)),
                    now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true).show();
        });
        binding.btnViewSetTime.setVisibility(View.GONE);
        schedule(false);
        updateNext();
    }

    private void proceed() {
        FormField phone = binding.edtPhone;
        FormField email = binding.edtEmail;
        phone.reset();
        email.reset();
        if (phone.getEditText() != null) phone.getEditText().setBackgroundResource(R.drawable.shape_edt);
        if (email.getEditText() != null) email.getEditText().setBackgroundResource(R.drawable.shape_edt);
        if (!PhoneAndTime.isValidPhone(phone.getText())) {
            showError(phone, R.string.error_input_phone_empty);
            return;
        }
        if (email.validate()) {
            showError(email, R.string.error_email_empty);
            return;
        }
        String timer = "";
        if (binding.viewTime.getVisibility() == View.VISIBLE) {
            if (date.isEmpty()) {
                Toast.makeText(this, "Chọn ngày gửi quà trước khi tiếp tục.", Toast.LENGTH_SHORT).show();
                return;
            }
            timer = date + " " + binding.btnNsDate.getText().toString().trim() + ":00";
        }
        var recipient = new TransactionTreeRequestModel.InfoSend(binding.edtName.getText().toString().trim(),
                phone.getText(), email.getText(), binding.edtNote.getText().toString().trim(), timer);
        AppLayerManager.getInstance().titleUserGift = recipient.name;
        selectProject.launch(new Intent(this, SelectProjectActivity.class)
                .putExtra("selectProjectType", SelectProjectTypeEnum.TREE_GIFT)
                .putExtra("holidayJson", getIntent().getStringExtra("holidayJson"))
                .putExtra("infoSendJson", new Gson().toJson(recipient)));
    }

    private void schedule(boolean scheduled) {
        binding.viewTime.setVisibility(scheduled ? View.VISIBLE : View.GONE);
        binding.iconTimer.setImageResource(scheduled ? R.drawable.ic_selector_active : R.drawable.ic_selector);
        binding.iconNow.setImageResource(scheduled ? R.drawable.ic_selector : R.drawable.ic_selector_active);
    }

    private void watch(EditText field) {
        if (field == null) return;
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable text) {
                updateNext();
            }
        });
    }

    private void updateNext() {
        boolean ready = binding.edtName.length() > 0 && hasValue(binding.edtPhone.getText()) && hasValue(binding.edtEmail.getText());
        binding.btnNext.setEnabled(ready);
        binding.btnNext.setBackgroundResource(ready ? R.color.colorPrimary : R.color.backgroundBtnDisable);
    }

    private static boolean hasValue(String value) {
        return value != null && !value.isEmpty();
    }

    private void showError(FormField field, int message) {
        if (field.getEditText() != null) {
            field.getEditText().setBackgroundResource(R.drawable.shape_edt_error);
            Keyboard.showSoftKeyboard(this, field.getEditText());
        }
        if (field.getTvError() != null) {
            field.getTvError().setText(message);
            field.getTvError().setVisibility(View.VISIBLE);
        }
    }
}
