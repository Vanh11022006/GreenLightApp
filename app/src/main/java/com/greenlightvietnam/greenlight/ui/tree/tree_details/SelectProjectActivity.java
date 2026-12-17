package com.greenlightvietnam.greenlight.ui.tree.tree_details;

import android.content.Intent;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.data.model.gift.GiftModel;
import com.greenlightvietnam.greenlight.data.model.home.PackageInvestModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivitySelectProjectBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.tree.SelectProjectTypeEnum;
import com.greenlightvietnam.greenlight.ui.tree.tree_details.adapter.SelectProjectAdapter;
import androidx.recyclerview.widget.RecyclerView;

public final class SelectProjectActivity extends BaseActivity<ActivitySelectProjectBinding> {
    private final ActivityResultLauncher<Intent> selectTree = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), this::finishIfRequested);

    public SelectProjectActivity() {
        super(ActivitySelectProjectBinding::inflate);
    }

    @Override
    public void onCreate() {
        Intent args = getIntent();
        SelectProjectTypeEnum type = args.getSerializableExtra("selectProjectType") instanceof SelectProjectTypeEnum selection
                ? selection : SelectProjectTypeEnum.PLANTED;
        PackageTypeEnum packType = args.getSerializableExtra("packageType") instanceof PackageTypeEnum selection
                ? selection : PackageTypeEnum.CLIMATE_ENTREPRENEURS;
        String holiday = args.getStringExtra("holidayJson");
        String packageJson;
        if (type == SelectProjectTypeEnum.TREE_GIFT) {
            Gson gson = new Gson();
            GiftModel occasion = gson.fromJson(holiday, GiftModel.class);
            if (occasion == null) {
                finish();
                return;
            }
            packageJson = gson.toJson(new PackageInvestModel.Data(String.valueOf(occasion.id), occasion.title));
        } else {
            packageJson = args.getStringExtra("itemPackageInvest");
        }
        initViewTopBar(type == SelectProjectTypeEnum.PLANTED ? "Trồng cây" : "Khu vực trồng rừng");
        SelectProjectAdapter adapter = new SelectProjectAdapter(type);
        adapter.setRecyclerView(binding.rvListSelectorProject, null, RecyclerView.VERTICAL);
        adapter.setOnAdapterListener((action, project, position) -> selectTree.launch(new Intent(this, SelectTreeActivity.class)
                .putExtra("selectProjectType", type).putExtra("packageType", packType)
                .putExtra("projectId", project._id).putExtra("projectName", project.title)
                .putExtra("itemPackageInvest", packageJson).putExtra("holidayJson", holiday)
                .putExtra("infoSendJson", args.getStringExtra("infoSendJson"))));
        LifecycleRequests.subscribeUntilDestroy(repository.onProject(), this, LoadingType.SHOW_SHADOW, observer -> {
            observer.onNext(response -> {
                adapter.setItems(response.data, 0);
                if (response.data.isEmpty()) {
                    binding.tvProjectSelectionMessage.setText("Hiện chưa có dự án đang mở để chọn.");
                }
            });
        });
    }
}
