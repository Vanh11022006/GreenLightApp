package com.greenlightvietnam.greenlight.ui.home.news;

import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.home.NewsModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityNewsDetail2Binding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.utils.ext.WebviewExt;
import com.greenlightvietnam.greenlight.utils.ext.ImageExt;

public final class NewsDetailActivity extends BaseActivity<ActivityNewsDetail2Binding> {
    public NewsDetailActivity() {
        super(ActivityNewsDetail2Binding::inflate);
    }

    @Override
    public void onCreate() {
        NewsModel.Data article = new Gson().fromJson(getIntent().getStringExtra("itemNews"), NewsModel.Data.class);
        if (article == null) {
            finish();
            return;
        }
        binding.btnBack.setOnClickListener(view -> finish());
        binding.btnBack.setImageResource(R.drawable.ic_back);
        binding.tvCategory.setTextColor(getColor(android.R.color.black));
        binding.viewTop.setBackgroundResource(android.R.color.white);
        binding.webDescription.setVerticalScrollBarEnabled(false);
        binding.webDescription.setHorizontalScrollBarEnabled(false);
        binding.webDescription.setScrollContainer(false);
        ImageExt.setImage(this, binding.imvNews, article.image);
        binding.tvTitle.setText(article.title);
        LifecycleRequests.subscribeUntilDestroy(repository.onGetDetailNews(article.id), this, LoadingType.NOT,
                observer -> {
                    observer.onNext(response -> {
                        binding.tvTitle.setText(response.data.title);
                        WebviewExt.setContentHtml(binding.webDescription, response.data.content);
                    });
                });
    }
}
