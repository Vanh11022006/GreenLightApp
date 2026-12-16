package com.greenlightvietnam.greenlight.ui.base;

import android.icu.util.Calendar;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.viewbinding.ViewBinding;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.profit.TransactionCacheModel;
import com.greenlightvietnam.greenlight.data.rest.Repository;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SPKeyEnum;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SharePreferencesManager;
import com.greenlightvietnam.greenlight.utils.ext.Keyboard;
import com.trello.rxlifecycle4.components.support.RxFragment;
import java.util.function.Function;

public abstract class BaseFragment<VB extends ViewBinding> extends RxFragment {
    private final Function<LayoutInflater, VB> bindingFactory;
    protected Repository repository;
    protected VB binding;

    protected BaseFragment(Function<LayoutInflater, VB> bindingFactory) {
        this.bindingFactory = bindingFactory;
    }

    @Override
    public void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        repository = new Repository();
        Keyboard.hideSoftKeyboard(requireActivity());
        onCreate();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle state) {
        binding = bindingFactory.apply(inflater);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        super.onViewCreated(view, state);
        Keyboard.hideSoftKeyboard(requireActivity());
        Keyboard.dismissOnOutsideTouch(requireActivity(), view);
        onViewCreated(view);
    }

    public void initViewTopBar(String category) {
        initViewTopBar(category, () -> {
            Keyboard.hideSoftKeyboard(requireActivity());
            getParentFragmentManager().popBackStack();
        });
    }

    public void initViewTopBar(String category, Runnable onBack) {
        View back = requireView().findViewById(R.id.btnBack);
        TextView title = requireView().findViewById(R.id.tvCategory);
        back.setOnClickListener(view -> onBack.run());
        title.setText(category);
    }

    protected void checkTransactionCache() {
        SharePreferencesManager preferences = SharePreferencesManager.getInstance();
        String cached = preferences.getValue(SPKeyEnum.TRANSACTION_CACHE, "");
        if (!cached.isEmpty()) {
            TransactionCacheModel transaction = new Gson().fromJson(cached, TransactionCacheModel.class);
            long timeRemaining = transaction.timerCreate - Calendar.getInstance().getTimeInMillis();
            if (timeRemaining >= Defaults.TIMER_TRANSACTION) {
                preferences.setValue(SPKeyEnum.TRANSACTION_CACHE, "");
            }
        }
    }

    public abstract void onCreate();

    public abstract void onViewCreated(@NonNull View view);
}
