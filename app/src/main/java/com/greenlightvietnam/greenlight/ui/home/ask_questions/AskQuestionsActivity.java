package com.greenlightvietnam.greenlight.ui.home.ask_questions;

import android.content.Intent;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityAskQuestionsBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.home.ask_questions.adapter.AskQuestionAdapter;
import androidx.recyclerview.widget.RecyclerView;

public final class AskQuestionsActivity extends BaseActivity<ActivityAskQuestionsBinding> {
    public AskQuestionsActivity() {
        super(ActivityAskQuestionsBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar("Câu hỏi thường gặp");
        AskQuestionAdapter adapter = new AskQuestionAdapter();
        adapter.setRecyclerView(binding.rvListAskQuestion, null, RecyclerView.VERTICAL);
        adapter.setOnAdapterListener((action, item, position) -> startActivity(
                new Intent(this, AskQuestionDetailActivity.class).putExtra("itemQuestion", new Gson().toJson(item))));
        adapter.setLoadData(null, index -> LifecycleRequests.subscribeUntilDestroy(repository.onGetQuestion(), this,
                LoadingType.NOT, observer -> {
                    observer.onNext(response -> {
                        adapter.setItems(response.data, 0);
                    });
                }));
    }
}
