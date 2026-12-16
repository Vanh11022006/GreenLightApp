package com.greenlightvietnam.greenlight.ui.home.news;

import android.content.Intent;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityNewsBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.home.news.adapter.NewsAdapter;
import androidx.recyclerview.widget.RecyclerView;

public final class NewsActivity extends BaseActivity<ActivityNewsBinding> {
    private boolean showLoading = true;

    public NewsActivity() {
        super(ActivityNewsBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar("Tin tức");
        NewsAdapter adapter = new NewsAdapter();
        adapter.setRecyclerView(binding.rvListNews, null, RecyclerView.VERTICAL);
        adapter.setOnAdapterListener((action, item, position) -> startActivity(
                new Intent(this, NewsDetailActivity.class).putExtra("itemNews", new Gson().toJson(item))));
        adapter.setLoadData(null, index -> LifecycleRequests.subscribeUntilDestroy(repository.onGetNews(index), this,
                showLoading ? LoadingType.SHOW_SHADOW : LoadingType.NOT, observer -> {
                    observer.onNext(response -> {
                        showLoading = response.index > 0;
                        adapter.setItems(response.data, response.index);
                    });
                }));
    }
}
