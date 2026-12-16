package com.greenlightvietnam.greenlight.ui.home.ask_questions;

import androidx.core.text.HtmlCompat;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.data.model.home.QuestionModel;
import com.greenlightvietnam.greenlight.databinding.ActivityAskQuestionDetailBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;

public final class AskQuestionDetailActivity extends BaseActivity<ActivityAskQuestionDetailBinding> {
    public AskQuestionDetailActivity() {
        super(ActivityAskQuestionDetailBinding::inflate);
    }

    @Override
    public void onCreate() {
        String payload = getIntent().getStringExtra("itemQuestion");
        QuestionModel.Data question = new Gson().fromJson(payload, QuestionModel.Data.class);
        if (question == null) {
            initViewTopBar("Câu hỏi thường gặp");
            return;
        }
        initViewTopBar(question.title);
        binding.tvContent.setText(HtmlCompat.fromHtml(question.content, HtmlCompat.FROM_HTML_MODE_LEGACY));
    }
}
