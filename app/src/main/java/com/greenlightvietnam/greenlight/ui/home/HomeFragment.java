package com.greenlightvietnam.greenlight.ui.home;

import android.content.Intent;
import android.view.View;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.BuildConfig;
import com.greenlightvietnam.greenlight.data.model.profit.TransactionCacheModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.databinding.FragmentHomeBinding;
import com.greenlightvietnam.greenlight.ui.base.AppLayerManager;
import com.greenlightvietnam.greenlight.ui.base.BaseFragment;
import com.greenlightvietnam.greenlight.ui.give_a_gift.GiftDialog;
import com.greenlightvietnam.greenlight.ui.give_a_gift.GiftTreeActivity;
import com.greenlightvietnam.greenlight.ui.home.adapter.*;
import com.greenlightvietnam.greenlight.ui.home.ask_questions.AskQuestionDetailActivity;
import com.greenlightvietnam.greenlight.ui.home.ask_questions.AskQuestionsActivity;
import com.greenlightvietnam.greenlight.ui.home.news.NewsActivity;
import com.greenlightvietnam.greenlight.ui.home.news.NewsDetailActivity;
import com.greenlightvietnam.greenlight.ui.home.notification.NotificationActivity;
import com.greenlightvietnam.greenlight.ui.home.profit.ProfitActivity;
import com.greenlightvietnam.greenlight.ui.home.project.ProjectActivity;
import com.greenlightvietnam.greenlight.ui.home.spread.SpreadActivity;
import com.greenlightvietnam.greenlight.ui.main.MainActivity;
import com.greenlightvietnam.greenlight.ui.profile.AccountInformationActivity;
import com.greenlightvietnam.greenlight.ui.profile.ApprovedKyc;
import com.greenlightvietnam.greenlight.ui.profile.ContractActivity;
import com.greenlightvietnam.greenlight.ui.profile.MyForestActivity;
import com.greenlightvietnam.greenlight.ui.tree.tree_details.PackageDetailsActivity;
import com.greenlightvietnam.greenlight.ui.tree.tree_details.PaymentActivity;
import com.greenlightvietnam.greenlight.ui.wallet.SeedNavigation;
import com.greenlightvietnam.greenlight.ui.wallet.SeedRewardsActivity;
import com.greenlightvietnam.greenlight.ui.wallet.SeedShopActivity;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SPKeyEnum;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SharePreferencesManager;
import androidx.recyclerview.widget.RecyclerView;
import com.youth.banner.indicator.CircleIndicator;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.disposables.Disposable;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import static com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests.subscribeUntilDestroy;
import static com.greenlightvietnam.greenlight.utils.ext.ImageExt.setImage;

public final class HomeFragment extends BaseFragment<FragmentHomeBinding> {
    private final Gson gson = new Gson();
    private final ActivityResultLauncher<Intent> contract = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                Intent data = result.getData();
                if (data != null && data.getIntExtra("code", 0) == Defaults.CONTRACT_ACTIVITY_OPEN_KYC) {
                    startActivity(new Intent(requireContext(), AccountInformationActivity.class).putExtra("isEditInfo", true));
                }
            });
    private Disposable notificationRefresh, giftRefresh;
    private String promptedGiftId;
    private InvestmentPackageAdapter investments;
    private FrequentlyQuestionAdapter questions;
    private NewsHomeAdapter news;
    private TreeAdapter trees;

    public HomeFragment() {
        super(FragmentHomeBinding::inflate);
    }

    @Override
    public void onCreate() {
        investments = new InvestmentPackageAdapter();
        questions = new FrequentlyQuestionAdapter();
        news = new NewsHomeAdapter();
        trees = new TreeAdapter();
        if (!EventBus.getDefault().isRegistered(this)) EventBus.getDefault().register(this);
    }

    @Override
    public void onViewCreated(@NonNull View view) {
        binding.btnProfile.setOnClickListener(button ->
                ((MainActivity) requireActivity()).clickBtnBottomBar(R.id.btnProfile));
        if (BuildConfig.SHARED_SERVER) {
            ((View) binding.tvMoreInvestmentPackage.getParent()).setVisibility(View.GONE);
            binding.rvInvestmentPackageList.setVisibility(View.GONE);
            binding.btnProfit.setVisibility(View.GONE);
            binding.btnGiftTree.setVisibility(View.GONE);
            binding.btnSpread.setVisibility(View.GONE);
        } else {
            bindPackages();
        }
        bindNewsAndQuestions();
        binding.rvTree.setAdapter(trees);
        trees.setOnAdapterListener((id, tree, position) ->
                startActivity(new Intent(requireContext(), TreeDetailActivity.class)
                        .putExtra("idTree", tree.id).putExtra("title", tree.name)));
        subscribeUntilDestroy(repository.onGetTree(), requireContext(), LoadingType.NOT, observer -> {
            observer.onNext(result -> {
                trees.setItems(result.data, 0);
            });
        });

        binding.btnMoreNews.setOnClickListener(button -> open(NewsActivity.class));
        binding.btnGiftTree.setOnClickListener(button -> ApprovedKyc.require(
                (AppCompatActivity) requireActivity(), repository, () -> open(GiftTreeActivity.class)));
        binding.btnDailyCheckIn.setOnClickListener(button -> SeedNavigation.open(this, SeedRewardsActivity.class));
        binding.btnSeedShop.setOnClickListener(button -> SeedNavigation.open(this, SeedShopActivity.class));
        binding.btnProfit.setOnClickListener(button -> open(ProfitActivity.class));
        binding.btnSpread.setOnClickListener(button -> open(SpreadActivity.class));
        binding.tvMoreQuestion.setOnClickListener(button -> open(AskQuestionsActivity.class));
        binding.btnNotification.setOnClickListener(button -> open(NotificationActivity.class));
        binding.btnContract.setOnClickListener(button -> contract.launch(new Intent(requireContext(), ContractActivity.class)));
        binding.btnProject.setOnClickListener(button -> open(ProjectActivity.class));

        binding.adBanner.setAdapter(new AdsAdapter(BuildConfig.SHARED_SERVER
                ? Arrays.asList(HomeBanner.PROJECTS, HomeBanner.FOREST) : Arrays.asList(HomeBanner.values())));
        binding.adBanner.addBannerLifecycleObserver(this).setIndicator(new CircleIndicator(requireContext()))
                .setBannerGalleryEffect(0, 0).setOnBannerListener((item, position) -> {
                    if (!(item instanceof HomeBanner banner)) return;
                    switch (banner) {
                        case REFERRALS -> open(SpreadActivity.class);
                        case PROJECTS -> open(ProjectActivity.class);
                        case ESTIMATE -> open(ProfitActivity.class);
                        case FOREST -> open(MyForestActivity.class);
                    }
                });
    }

    private void bindPackages() {
        investments.setRecyclerView(binding.rvInvestmentPackageList, null,
                RecyclerView.HORIZONTAL);
        investments.setOnAdapterListener((id, item, position) -> {
            if (item.isHide) return;
            checkTransactionCache();
            String json = SharePreferencesManager.getInstance().getValue(SPKeyEnum.TRANSACTION_CACHE, "");
            TransactionCacheModel cache = gson.fromJson(json, TransactionCacheModel.class);
            if (cache != null) {
                startActivity(new Intent(requireContext(), PaymentActivity.class)
                        .putExtra("transactionTree", gson.toJson(cache.transactionTree))
                        .putExtra("totalMoneyPayment", cache.totalMoneyPayment)
                        .putExtra("projectName", cache.projectName)
                        .putExtra("selectProjectType", cache.selectProjectType));
            } else {
                startActivity(new Intent(requireContext(), PackageDetailsActivity.class)
                        .putExtra("itemPackageInvest", gson.toJson(item)));
            }
        });
        investments.setLoadData(null, page -> subscribeUntilDestroy(
                repository.onGetPackageInvest(), requireContext(), LoadingType.SHOW_SHADOW, observer -> {
                    observer.onNext(result -> {
                        investments.setItems(result.data, 0);
                    });
                }));
    }

    private void bindNewsAndQuestions() {
        questions.setRecyclerView(binding.rvListFrequentlyQuestion, null,
                RecyclerView.VERTICAL);
        questions.setOnAdapterListener((id, item, position) ->
                startActivity(new Intent(requireContext(), AskQuestionDetailActivity.class)
                        .putExtra("itemQuestion", gson.toJson(item))));
        questions.setLoadData(null, page -> subscribeUntilDestroy(
                repository.onGetQuestion(), requireContext(), LoadingType.NOT, observer -> {
                    observer.onNext(result -> {
                        questions.setItems(result.data, 0);
                    });
                }));
        news.setRecyclerView(binding.rvListNews, null, RecyclerView.HORIZONTAL);
        news.setOnAdapterListener((id, item, position) ->
                startActivity(new Intent(requireContext(), NewsDetailActivity.class)
                        .putExtra("itemNews", gson.toJson(item))));
        news.setLoadData(null, page -> subscribeUntilDestroy(
                repository.onGetNews(0), requireContext(), LoadingType.NOT, observer -> {
                    observer.onNext(result -> {
                        news.setItems(result.data, 0);
                    });
                }));
    }

    private void open(Class<?> activity) {
        startActivity(new Intent(requireContext(), activity));
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEventNotify(String event) {
        if (Defaults.NOTIFY_CONTRACT.equals(event)) refreshSummary();
    }

    private void refreshSummary() {
        if (getView() == null || !isAdded()) return;
        var user = AppLayerManager.getInstance().profileUser.user;
        binding.tvUserName.setText(user.name);
        binding.tvPhone.setText(user.phone_number);
        if (user.avatar != null && !user.avatar.isEmpty()) {
            setImage(requireContext(), binding.imvAvatar, user.avatar, R.drawable.ic_user_empty);
        }
        subscribeUntilDestroy(repository.onGetCO2(), requireContext(), LoadingType.NOT, observer -> {
            observer.onNext(result -> {
                if (getView() != null) {
                    binding.tvUnitCO2.setText(result.co2 + " tấn");
                    binding.tvMoney.setText(String.valueOf(result.count_tree));
                }
            });
        });
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (hidden) {
            stopNotificationRefresh();
        } else {
            refreshSummary();
            if (isResumed() && getView() != null) startNotificationRefresh();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        promptedGiftId = null;
        refreshSummary();
        if (!isHidden()) startNotificationRefresh();
    }

    @Override
    public void onPause() {
        stopNotificationRefresh();
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        stopNotificationRefresh();
        super.onDestroyView();
    }

    private void startNotificationRefresh() {
        stopNotificationRefresh();
        notificationRefresh = Observable.interval(0, 30, TimeUnit.SECONDS)
                .concatMapMaybe(tick -> repository.hasUnreadNotifications().toMaybe().onErrorComplete())
                .observeOn(AndroidSchedulers.mainThread()).subscribe(unread -> {
                    binding.notificationBadge.setVisibility(unread ? View.VISIBLE : View.GONE);
                    binding.btnNotification.setContentDescription(unread ? "Thông báo chưa đọc" : "Thông báo");
                });
        giftRefresh = Observable.interval(0, 30, TimeUnit.SECONDS)
                .concatMapMaybe(tick -> repository.onCheckGive().toMaybe().onErrorComplete())
                .observeOn(AndroidSchedulers.mainThread()).subscribe(gift -> {
                    if (!gift.error && gift.gift && isResumed() && !isHidden()
                            && !Objects.equals(promptedGiftId, gift.user.id)) {
                        promptedGiftId = gift.user.id;
                        GiftDialog.show(requireContext(), gift);
                    }
                });
    }

    private void stopNotificationRefresh() {
        if (notificationRefresh != null) notificationRefresh.dispose();
        if (giftRefresh != null) giftRefresh.dispose();
        notificationRefresh = giftRefresh = null;
    }

    @Override
    public void onDestroy() {
        EventBus.getDefault().unregister(this);
        super.onDestroy();
    }
}
