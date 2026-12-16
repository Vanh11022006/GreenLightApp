package com.greenlightvietnam.greenlight.ui.login;

import android.content.Intent;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.databinding.ActivityPersonRegisteredBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.login.login_enum.PersonTypeEnum;

public final class PersonRegisteredActivity extends BaseActivity<ActivityPersonRegisteredBinding> {
    private PersonTypeEnum personType = PersonTypeEnum.EMPTY;
    private final ActivityResultLauncher<Intent> activityLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), this::finishIfRequested);

    public PersonRegisteredActivity() {
        super(ActivityPersonRegisteredBinding::inflate);
    }

    @Override
    public void onCreate() {
        binding.include.btnBack.setOnClickListener(view -> finish());
        binding.include.tvCategory.setText(R.string.user_register);
        binding.btnRegister.setEnabled(false);
        binding.btnPersonal.setOnClickListener(view -> selectType(PersonTypeEnum.PERSONAL));
        binding.btnBusiness.setOnClickListener(view -> selectType(PersonTypeEnum.BUSINESS));
        binding.btnRegister.setOnClickListener(view -> activityLauncher.launch(
                new Intent(this, PersonUpdateInfoActivity.class).putExtra("personTypeEnum", personType)));
    }

    private void selectType(PersonTypeEnum type) {
        personType = type;
        boolean personal = type == PersonTypeEnum.PERSONAL;
        binding.btnPersonal.setBackgroundResource(personal ? R.drawable.shape_white_focus : android.R.color.white);
        binding.btnBusiness.setBackgroundResource(personal ? android.R.color.white : R.drawable.shape_white_focus);
        binding.btnRegister.setBackgroundResource(R.color.colorPrimary);
        binding.btnRegister.setEnabled(true);
    }
}
