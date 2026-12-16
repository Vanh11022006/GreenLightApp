package com.greenlightvietnam.greenlight.ui.onboarding;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import com.greenlightvietnam.greenlight.data.model.base.OnboardingModel;
import com.greenlightvietnam.greenlight.databinding.FragmentOnbroadingBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseFragment;

public final class OnboardingFragment extends BaseFragment<FragmentOnbroadingBinding> {
    private static final String PAGE = "page";

    public OnboardingFragment() {
        super(FragmentOnbroadingBinding::inflate);
    }

    static OnboardingFragment create(int page) {
        OnboardingFragment fragment = new OnboardingFragment();
        Bundle arguments = new Bundle();
        arguments.putInt(PAGE, page);
        fragment.setArguments(arguments);
        return fragment;
    }

    @Override
    public void onCreate() {
    }

    @Override
    public void onViewCreated(@NonNull View view) {
        OnboardingActivity activity = (OnboardingActivity) requireActivity();
        OnboardingModel item = activity.pageAt(requireArguments().getInt(PAGE));
        binding.imvOnboarding.setImageResource(item.image);
        binding.tvTitle.setText(item.title);
        binding.tvDescription.setText(item.description);
        binding.btnNext.setText(item.textBtn);
        binding.btnSkip.setOnClickListener(button -> activity.onSkip());
        binding.btnNext.setOnClickListener(button -> activity.nextPage());
    }
}
