package com.greenlightvietnam.greenlight.ui.home.spread;

import com.greenlightvietnam.greenlight.data.rest.RestAPI;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivitySpreadAllBinding;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.home.spread.adapter.SpreadAdapter;
import androidx.recyclerview.widget.RecyclerView;

public final class SpreadAllActivity extends BaseActivity<ActivitySpreadAllBinding> {
    public SpreadAllActivity() {
        super(ActivitySpreadAllBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar("Danh sách lan tỏa");
        String userId = AppLayerManager.getInstance().profileUser.user.id;
        SpreadAdapter adapter = new SpreadAdapter();
        if (RestAPI.serverMode) adapter.onMemberClick = item -> ReferralProgressDialog.show(this, repository, item.id);
        adapter.setRecyclerView(binding.rvSpreadAll, binding.viewEmpty, RecyclerView.VERTICAL);
        adapter.setLoadData(null, index -> LifecycleRequests.subscribeUntilDestroy(repository.onGetSpreadMember(userId, index),
                this, LoadingType.SHOW_SHADOW, observer -> {
                    observer.onNext(response -> {
                        adapter.setItems(response.list, 0);
                    });
                }));
    }
}
