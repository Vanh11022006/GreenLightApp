package com.greenlightvietnam.greenlight.ui.home.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.data.model.home.QuestionModel;
import com.greenlightvietnam.greenlight.databinding.ItemFrequentlyQuestionBinding;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;

public final class FrequentlyQuestionAdapter extends ListAdapter<QuestionModel.Data, FrequentlyQuestionAdapter.AdapterHolder> {
    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemFrequentlyQuestionBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, QuestionModel.Data item, int position, int size) {
        if (item == null) return;
        ItemFrequentlyQuestionBinding b = holder.binding;
        b.tvQuestion.setText(item.title);
        b.line.setVisibility(position == getItemCount() - 1 ? View.GONE : View.VISIBLE);
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemFrequentlyQuestionBinding binding;

        AdapterHolder(ItemFrequentlyQuestionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
