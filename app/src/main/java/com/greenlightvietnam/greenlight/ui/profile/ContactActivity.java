package com.greenlightvietnam.greenlight.ui.profile;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import com.greenlightvietnam.greenlight.data.model.profile.ContactModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityContactBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import java.util.ArrayList;
import java.util.List;

public final class ContactActivity extends BaseActivity<ActivityContactBinding> {
    public ContactActivity() {
        super(ActivityContactBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar("Liên hệ");
        binding.viewPhone2.setVisibility(View.GONE);
        binding.btnPhone1.setOnClickListener(view -> openDialer(binding.btnPhone1.getText().toString()));
        binding.btnPhone2.setOnClickListener(view -> openDialer(binding.btnPhone2.getText().toString()));
        binding.btnWebsite.setOnClickListener(view -> {
            Uri address = Uri.parse(binding.btnWebsite.getText().toString());
            if ("https".equals(address.getScheme()) || "http".equals(address.getScheme())) {
                openContactLink(Intent.ACTION_VIEW, address);
            }
        });

        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onContact(), this, LoadingType.NOT,
                observer -> {
                    observer.onNext(response -> {
                        showContact(response.data);
                    });
                });
    }

    private void showContact(ContactModel.Data contact) {
        if (contact == null) {
            return;
        }
        if (!"Green Light".equals(contact.title)) {
            setWhenPresent(binding.tvTitle, contact.title);
        }
        setWhenPresent(binding.tvAddress, contact.address);
        setWhenPresent(binding.tvTime, contact.time);
        setWhenPresent(binding.btnWebsite, contact.website);
        if (hasText(contact.email)) {
            binding.tvEmail.setText("Email: " + contact.email);
        }

        List<String> phones = new ArrayList<>();
        if (contact.phone != null) {
            for (String part : contact.phone.split("-")) {
                String phone = part.trim();
                if (!phone.isEmpty()) {
                    phones.add(phone);
                }
            }
        }
        if (!phones.isEmpty()) {
            binding.btnPhone1.setText(phones.get(0));
        }
        binding.viewPhone2.setVisibility(phones.size() > 1 ? View.VISIBLE : View.GONE);
        if (phones.size() > 1) {
            binding.btnPhone2.setText(phones.get(1));
        }
    }

    private void setWhenPresent(TextView view, String value) {
        if (hasText(value)) {
            view.setText(value);
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private void openDialer(String phone) {
        openContactLink(Intent.ACTION_DIAL, Uri.fromParts("tel", phone.replace(" ", ""), null));
    }

    private void openContactLink(String action, Uri uri) {
        try {
            startActivity(new Intent(action, uri));
        } catch (ActivityNotFoundException error) {
            Toast.makeText(this, "Thiết bị không có ứng dụng để mở liên kết này.", Toast.LENGTH_SHORT).show();
        }
    }
}
