package com.greenlightvietnam.greenlight.ui.home.ask_questions.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.data.model.home.QuestionModel;
import com.greenlightvietnam.greenlight.databinding.ItemAskQuestionBinding;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;

public final class AskQuestionAdapter extends ListAdapter<QuestionModel.Data, AskQuestionAdapter.AdapterHolder> {
    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemAskQuestionBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, QuestionModel.Data item, int position, int size) {
        if (item == null) return;
        ItemAskQuestionBinding b = holder.binding;
        b.tvTitle.setText(item.title);
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemAskQuestionBinding binding;

        AdapterHolder(ItemAskQuestionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
