package com.greenlightvietnam.greenlight.ui.home.project;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import com.bumptech.glide.Glide;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.home.ProjectModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivityProjectBinding;
import com.greenlightvietnam.greenlight.databinding.ItemProjectBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import io.reactivex.rxjava3.core.Single;
import java.text.Normalizer;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class ProjectActivity extends BaseActivity<ActivityProjectBinding> {
    private static final Pattern ACCENTS = Pattern.compile("\\p{M}+");
    private List<ProjectModel.Data> projects = Collections.emptyList();
    private boolean savedOnly;
    private int loadGeneration;
    private boolean loading;
    private boolean failed;

    public ProjectActivity() {
        super(ActivityProjectBinding::inflate);
    }

    @Override
    public void onCreate() {
        isAutoCheckHiderKeyboard = false;
        savedOnly = savedInstanceState == null
                ? getIntent().getBooleanExtra("savedOnly", false)
                : savedInstanceState.getBoolean("savedOnly");
        binding.searchProject.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable text) { showProjects(); }
        });
        binding.btnProjectMode.setOnClickListener(view -> {
            savedOnly = !savedOnly;
            loadProjects();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProjects();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle state) {
        state.putBoolean("savedOnly", savedOnly);
        super.onSaveInstanceState(state);
    }

    private void loadProjects() {
        int generation = ++loadGeneration;
        loading = true;
        failed = false;
        projects = Collections.emptyList();
        initViewTopBar(savedOnly ? "Dự án đã lưu" : "Khu vực rừng trồng");
        binding.btnProjectMode.setText(savedOnly ? "Khám phá dự án" : "Dự án đã lưu");
        showProjects();
        Single<ProjectModel> request = savedOnly ? repository.favorites() : repository.onProject();
        LifecycleRequests.subscribeUntilDestroyNotCheckError(request, this, LoadingType.NOT, observer -> {
            observer.onNext(response -> {
                if (generation == loadGeneration) {
                    loading = false;
                    projects = response.data;
                    showProjects();
                }
            });
            observer.onError((message, code, type) -> {
                if (generation == loadGeneration) {
                    loading = false;
                    failed = true;
                    showProjects();
                }
            });
        });
    }

    private void showProjects() {
        String query = normalize(binding.searchProject.getText().toString().trim());
        binding.projectList.removeAllViews();
        for (ProjectModel.Data project : projects) {
            if (normalize(project.title + " " + project.address + " " + project.description).contains(query)) {
                addProjectCard(project);
            }
        }
        boolean empty = binding.projectList.getChildCount() == 0;
        binding.emptyProjects.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.emptyProjects.setText(emptyMessage(query));
        binding.btnProjectRetry.setVisibility(empty && (failed || (!loading && !query.isEmpty())) ? View.VISIBLE : View.GONE);
        binding.btnProjectRetry.setText(failed ? "Thử lại" : "Xóa tìm kiếm");
        binding.btnProjectRetry.setOnClickListener(view -> {
            if (failed) loadProjects();
            else binding.searchProject.getText().clear();
        });
    }

    private String emptyMessage(String query) {
        if (loading) return "Đang tải dự án…";
        if (failed) return "Không tải được danh sách dự án.";
        if (!query.isEmpty()) return "Không tìm thấy dự án";
        return savedOnly ? "Bạn chưa lưu dự án nào." : "Chưa có dự án đang nhận đăng ký.";
    }

    private void addProjectCard(ProjectModel.Data project) {
        ItemProjectBinding card = ItemProjectBinding.inflate(getLayoutInflater(), binding.projectList, false);
        card.getRoot().getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
        card.tvTitle.setText(project.title);
        card.tvAndress.setText(project.address);
        card.tvDescription.setText(project.description);
        card.tvProjectStatus.setText(project.status == 0
                ? getString(R.string.project_registration_paused) : "Đang nhận đăng ký");
        Glide.with(this).load(project.image).into(card.imvTree);
        card.getRoot().setOnClickListener(view -> startActivity(new Intent(this, ProjectDetailActivity.class)
                .putExtra("idProject", project._id)));
        card.btnRemoveFavorite.setVisibility(savedOnly ? View.VISIBLE : View.GONE);
        card.btnRemoveFavorite.setOnClickListener(view -> removeFavorite(project._id, card));
        binding.projectList.addView(card.getRoot());
    }

    private void removeFavorite(String id, ItemProjectBinding card) {
        card.btnRemoveFavorite.setEnabled(false);
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.setFavorite(id, false), this,
                LoadingType.NOT, observer -> {
                    observer.onNext(response -> {
                        if (savedOnly) loadProjects();
                    });
                    observer.onError((message, code, type) -> {
                        card.btnRemoveFavorite.setEnabled(true);
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                    });
                });
    }

    private String normalize(String text) {
        return ACCENTS.matcher(Normalizer.normalize(text.toLowerCase(Locale.ROOT), Normalizer.Form.NFD))
                .replaceAll("").replace('đ', 'd');
    }
}
