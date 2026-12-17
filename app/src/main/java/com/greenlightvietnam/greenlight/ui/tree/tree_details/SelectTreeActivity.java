package com.greenlightvietnam.greenlight.ui.tree.tree_details;

import android.content.Intent;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.data.model.home.TreeModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivitySelectTreeBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.tree.SelectProjectTypeEnum;
import com.greenlightvietnam.greenlight.ui.tree.tree_details.adapter.TreeAdapter;
import com.youth.banner.indicator.CircleIndicator;
import com.youth.banner.listener.OnPageChangeListener;
import java.util.List;
import java.util.stream.Collectors;

public final class SelectTreeActivity extends BaseActivity<ActivitySelectTreeBinding> {
    private final ActivityResultLauncher<Intent> selectQuantity = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), this::finishIfRequested);
    private TreeModel.Data tree;
    private SelectProjectTypeEnum projectType;
    private PackageTypeEnum packageType;

    public SelectTreeActivity() {
        super(ActivitySelectTreeBinding::inflate);
    }

    @Override
    public void onCreate() {
        projectType = getIntent().getSerializableExtra("selectProjectType") instanceof SelectProjectTypeEnum type
                ? type : SelectProjectTypeEnum.PLANTED;
        packageType = getIntent().getSerializableExtra("packageType") instanceof PackageTypeEnum type
                ? type : PackageTypeEnum.CLIMATE_ENTREPRENEURS;
        boolean gift = projectType == SelectProjectTypeEnum.TREE_GIFT;
        initViewTopBar(gift ? "Tặng quà" : "Trồng cây");
        if (gift) binding.tvDescription.setText("Hãy chọn giống cây mà bạn muốn\ntặng!");
        binding.btnNext.setEnabled(false);
        binding.btnNext.setOnClickListener(view -> openQuantity());
        LifecycleRequests.subscribeUntilDestroy(repository.onGetTree(), this, LoadingType.SHOW_SHADOW, observer -> {
            observer.onNext(response -> {
                showTrees(response.data.stream().filter(item -> item.price > 0).collect(Collectors.toList()));
            });
        });
    }

    private void showTrees(List<TreeModel.Data> trees) {
        if (trees.isEmpty()) {
            binding.tvDescription.setText("Chưa có loài cây có đơn giá VNĐ để chọn.");
            binding.adBanner.setVisibility(android.view.View.GONE);
            return;
        }
        tree = trees.get(0);
        binding.btnNext.setEnabled(true);
        TreeAdapter adapter = new TreeAdapter(trees);
        binding.adBanner.setAdapter(adapter);
        binding.adBanner.addBannerLifecycleObserver(this)
                .setIndicator(new CircleIndicator(this))
                .setBannerGalleryEffect(40, 0)
                .addOnPageChangeListener(new OnPageChangeListener() {
                    @Override public void onPageScrolled(int position, float offset, int pixels) {
                    }
                    @Override public void onPageSelected(int position) {
                        tree = trees.get(position);
                        adapter.updatePos(position);
                    }
                    @Override public void onPageScrollStateChanged(int state) {
                    }
                });
    }

    private void openQuantity() {
        if (tree == null) return;
        Intent source = getIntent();
        boolean climate = packageType == PackageTypeEnum.CLIMATE_ENTREPRENEURS;
        Intent next = new Intent(this, climate ? NumberOfTreeActivity.class : AccumulationDetailActivity.class)
                .putExtra("projectId", source.getStringExtra("projectId"))
                .putExtra("projectName", source.getStringExtra("projectName"))
                .putExtra("itemPackageInvest", source.getStringExtra("itemPackageInvest"))
                .putExtra("itemTree", new Gson().toJson(tree));
        if (climate) {
            next.putExtra("selectProjectType", projectType).putExtra("treeName", tree.name)
                    .putExtra("infoSendJson", source.getStringExtra("infoSendJson"))
                    .putExtra("holidayJson", source.getStringExtra("holidayJson"));
        }
        selectQuantity.launch(next);
    }
}
