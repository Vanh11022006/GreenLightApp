package com.greenlightvietnam.greenlight.ui.home.spread;

import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import com.greenlightvietnam.greenlight.data.model.spread.SpreadMemberModel;
import com.greenlightvietnam.greenlight.data.model.spread.SpreadTotalModel;
import com.greenlightvietnam.greenlight.data.rest.Repository;
import com.greenlightvietnam.greenlight.data.rest.RestAPI;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.ui.home.spread.adapter.SpreadAdapter;
import androidx.recyclerview.widget.RecyclerView;
import io.reactivex.rxjava3.core.Single;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

final class SpreadMembers {
    private final AppCompatActivity host;
    private final Repository repository;
    private final View empty;
    private final TextView count;
    private final TextView more;
    private final Consumer<SpreadTotalModel.Data> onTotal;
    private final SpreadAdapter adapter = new SpreadAdapter(true);
    private final Map<String, SpreadMemberModel.Data> loaded = new LinkedHashMap<>();
    private int next;

    SpreadMembers(AppCompatActivity host, Repository repository, RecyclerView list, View empty,
                  TextView count, TextView more, Consumer<SpreadTotalModel.Data> onTotal) {
        this.host = host;
        this.repository = repository;
        this.empty = empty;
        this.count = count;
        this.more = more;
        this.onTotal = onTotal;
        if (RestAPI.serverMode) adapter.onMemberClick = item -> ReferralProgressDialog.show(host, repository, item.id);
        adapter.setRecyclerView(list, empty, RecyclerView.VERTICAL);
        empty.setVisibility(View.GONE);
        count.setText("Đang tải…");
        more.setOnClickListener(view -> load());
    }

    void load() {
        int index = next;
        more.setVisibility(View.GONE);
        Single<SpreadPage> request = Single.zip(repository.onGetSpreadMember("", index),
                repository.onGetSpreadTotal(""), SpreadPage::new);
        LifecycleRequests.subscribeUntilDestroyNotCheckError(request, host, LoadingType.NOT, observer -> {
            observer.onNext(page -> {
                for (SpreadMemberModel.Data item : page.members.list) loaded.put(item.id, item);
                adapter.setItems(new ArrayList<>(loaded.values()), 0);
                count.setText(page.total.data.count_people + " người");
                onTotal.accept(page.total.data);
                next = page.members.page_count;
                more.setText("Xem thêm");
                more.setVisibility(next > index ? View.VISIBLE : View.GONE);
            });
            observer.onError((message, code, type) -> {
                count.setText("Không tải được danh sách");
                empty.setVisibility(View.GONE);
                more.setText("Thử lại");
                more.setVisibility(View.VISIBLE);
            });
        });
    }

    private static final class SpreadPage extends ResponseBase {
        private final SpreadMemberModel members;
        private final SpreadTotalModel total;

        SpreadPage(SpreadMemberModel members, SpreadTotalModel total) {
            this.members = members;
            this.total = total;
            error = members.error || total.error;
        }
    }
}
