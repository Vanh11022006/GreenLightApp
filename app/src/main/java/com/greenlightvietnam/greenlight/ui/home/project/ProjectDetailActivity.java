package com.greenlightvietnam.greenlight.ui.home.project;

import android.content.Intent;
import android.view.View;
import android.widget.Toast;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.BuildConfig;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.home.PackageInvestModel;
import com.greenlightvietnam.greenlight.data.model.home.ProjectDetailModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityProjectDetailBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.home.project.adapter.ImageSlideAdapter;
import com.greenlightvietnam.greenlight.ui.profile.ApprovedKyc;
import com.greenlightvietnam.greenlight.ui.tree.tree_details.SelectTreeActivity;
import com.greenlightvietnam.greenlight.ui.wallet.SeedShopActivity;
import com.greenlightvietnam.greenlight.utils.ext.WebviewExt;
import com.greenlightvietnam.greenlight.utils.ext.DisplayFormats;
import com.greenlightvietnam.greenlight.utils.ext.ImageExt;
import com.yarolegovich.discretescrollview.transform.ScaleTransformer;
import java.util.Collections;
import java.util.List;

public final class ProjectDetailActivity extends BaseActivity<ActivityProjectDetailBinding> {
    private ImageSlideAdapter adapter;
    private List<String> images = Collections.emptyList();
    private String projectId;
    private boolean projectOpen;
    private boolean saved;

    public ProjectDetailActivity() {
        super(ActivityProjectDetailBinding::inflate);
    }

    @Override
    public void onCreate() {
        setTransparentStatusBar();
        projectId = getIntent().getStringExtra("idProject");
        if (projectId == null) projectId = "";
        binding.btnBack.setOnClickListener(view -> finish());
        adapter = new ImageSlideAdapter(position -> binding.rvImageSlide.smoothScrollToPosition(position));
        binding.rvImageSlide.setAdapter(adapter);
        binding.rvImageSlide.setItemTransformer(new ScaleTransformer.Builder().setMinScale(0.8f).build());
        binding.rvImageSlide.addOnItemChangedListener((holder, position) -> showImage(position));
        binding.btnRegisterInfo.setOnClickListener(view -> {
            if (!projectOpen) return;
            if (BuildConfig.SHARED_SERVER) {
                startActivity(new Intent(this, SeedShopActivity.class).putExtra(SeedShopActivity.PROJECT_ID, projectId));
                return;
            }
            ApprovedKyc.require(this, repository, () -> startActivity(new Intent(this, SelectTreeActivity.class)
                    .putExtra("projectId", projectId)
                    .putExtra("projectName", binding.tvTitle.getText().toString())
                    .putExtra("itemPackageInvest", new Gson().toJson(new PackageInvestModel.Data("climate", "Doanh nhân khí hậu")))));
        });
        if (BuildConfig.SHARED_SERVER) binding.btnRegisterInfo.setText("Đổi gói cây bằng Seed");
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onProjectDetail(projectId), this, LoadingType.NOT, observer -> {
            observer.onNext(response -> {
                showProject(response.data);
            });
            observer.onError((message, code, error) -> {
                toast(message);
            });
        });
    }

    private void showProject(ProjectDetailModel.Data project) {
        projectOpen = project.status != 0;
        binding.btnRegisterInfo.setEnabled(projectOpen);
        binding.tvRegistrationPaused.setVisibility(projectOpen ? View.GONE : View.VISIBLE);
        binding.tvArea.setText(DisplayFormats.formatNumber(project.area) + " ha");
        binding.tvTreeCount.setText(project.count_tree + " triệu");
        binding.tvRatio.setText(project.occupancy + "%");
        binding.tvTitle.setText(project.title);
        binding.tvAndress.setText(project.address);
        WebviewExt.setContentHtml(binding.webViewContent, project.content);
        images = project.images;
        adapter.setItems(images, 0);
        showImage(0);
        loadFavorite();
    }

    private void showImage(int position) {
        if (position >= 0 && position < images.size()) {
            ImageExt.setImage(this, binding.imvTree, images.get(position), R.drawable.ic_logo_image_empt);
        }
    }

    private void loadFavorite() {
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.favorite(projectId), this, LoadingType.NOT, observer -> {
            observer.onNext(response -> {
                showFavorite(response.data.saved);
            });
            observer.onError((message, code, type) -> {
                binding.btnSaveProject.setText("Tải lại trạng thái lưu");
                binding.btnSaveProject.setEnabled(true);
                binding.btnSaveProject.setOnClickListener(view -> {
                    binding.btnSaveProject.setEnabled(false);
                    loadFavorite();
                });
            });
        });
    }

    private void showFavorite(boolean value) {
        saved = value;
        binding.btnSaveProject.setText(value ? "Bỏ lưu dự án" : "Lưu dự án");
        binding.btnSaveProject.setEnabled(value || projectOpen);
        binding.btnSaveProject.setOnClickListener(view -> {
            binding.btnSaveProject.setEnabled(false);
            LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.setFavorite(projectId, !saved), this,
                    LoadingType.NOT, observer -> {
                        observer.onNext(response -> {
                            showFavorite(response.data.saved);
                        });
                        observer.onError((message, code, type) -> {
                            toast(message);
                            loadFavorite();
                        });
                    });
        });
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
