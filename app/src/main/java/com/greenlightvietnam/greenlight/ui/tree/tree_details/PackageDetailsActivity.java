package com.greenlightvietnam.greenlight.ui.tree.tree_details;

import android.content.Intent;
import android.view.View;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.text.HtmlCompat;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.home.PackageInvestModel;
import com.greenlightvietnam.greenlight.databinding.ActivityPackageDetailsBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.profile.ApprovedKyc;
import com.greenlightvietnam.greenlight.ui.tree.SelectProjectTypeEnum;
import com.greenlightvietnam.greenlight.utils.ext.ImageExt;

public final class PackageDetailsActivity extends BaseActivity<ActivityPackageDetailsBinding> {
    private final ActivityResultLauncher<Intent> chooseProject = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), this::finishIfRequested);

    public PackageDetailsActivity() {
        super(ActivityPackageDetailsBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar(getString(R.string.pack_details));
        String json = getIntent().getStringExtra("itemPackageInvest");
        PackageInvestModel.Data item = new Gson().fromJson(json, PackageInvestModel.Data.class);
        if (item == null) {
            finish();
            return;
        }
        PackageTypeEnum type = item.type_flow == 1 ? PackageTypeEnum.CLIMATE_ENTREPRENEURS : PackageTypeEnum.ACCUMULATION;
        binding.tvContent.setText(item.title);
        ImageExt.setImage(this, binding.imageIcon, item.icon);
        binding.tvDescription.setText(HtmlCompat.fromHtml(item.content.trim(), HtmlCompat.FROM_HTML_MODE_LEGACY));
        binding.tvBenefit.setText(HtmlCompat.fromHtml(item.benefit, HtmlCompat.FROM_HTML_MODE_LEGACY));
        binding.tvProfit.setText("Lợi nhuận " + item.profit + "%/năm");
        binding.tvProfit.setVisibility(item.profit_status ? View.VISIBLE : View.INVISIBLE);
        binding.btnChoosePackage.setOnClickListener(view -> ApprovedKyc.require(this, repository,
                () -> chooseProject.launch(new Intent(this, SelectProjectActivity.class)
                        .putExtra("selectProjectType", SelectProjectTypeEnum.PLANTED)
                        .putExtra("packageType", type)
                        .putExtra("itemPackageInvest", json))));
    }
}
