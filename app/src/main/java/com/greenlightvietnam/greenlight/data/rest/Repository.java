package com.greenlightvietnam.greenlight.data.rest;

import android.content.Context;
import android.net.Uri;
import com.greenlightvietnam.greenlight.data.model.bank.ConfigBackModel;
import com.greenlightvietnam.greenlight.data.model.bank.UserBankModel;
import com.greenlightvietnam.greenlight.data.model.base.ProfileUserModel;
import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import com.greenlightvietnam.greenlight.data.model.base.TermsOfServiceModel;
import com.greenlightvietnam.greenlight.data.model.base.UploadFileModel;
import com.greenlightvietnam.greenlight.data.model.contract.ContractModel;
import com.greenlightvietnam.greenlight.data.model.gift.CheckGiftModel;
import com.greenlightvietnam.greenlight.data.model.gift.GiftInboxModel;
import com.greenlightvietnam.greenlight.data.model.home.AdsModel;
import com.greenlightvietnam.greenlight.data.model.home.ComplainModel;
import com.greenlightvietnam.greenlight.data.model.home.DetailTreeModel;
import com.greenlightvietnam.greenlight.data.model.home.NewsDetailModel;
import com.greenlightvietnam.greenlight.data.model.home.NewsModel;
import com.greenlightvietnam.greenlight.data.model.home.PackageInvestModel;
import com.greenlightvietnam.greenlight.data.model.home.ProjectDetailModel;
import com.greenlightvietnam.greenlight.data.model.home.ProjectModel;
import com.greenlightvietnam.greenlight.data.model.home.QuestionModel;
import com.greenlightvietnam.greenlight.data.model.home.TransactionTreeModel;
import com.greenlightvietnam.greenlight.data.model.home.TreeModel;
import com.greenlightvietnam.greenlight.data.model.home.TreePackageModel;
import com.greenlightvietnam.greenlight.data.model.notification.NotificationModel;
import com.greenlightvietnam.greenlight.data.model.profile.ContactModel;
import com.greenlightvietnam.greenlight.data.model.profile.ForestModel;
import com.greenlightvietnam.greenlight.data.model.profit.InfoKYCModel;
import com.greenlightvietnam.greenlight.data.model.profit.ProfitModel;
import com.greenlightvietnam.greenlight.data.model.request.AddBankRequestModel;
import com.greenlightvietnam.greenlight.data.model.request.BaseRequestModel;
import com.greenlightvietnam.greenlight.data.model.request.CertificationRequestModel;
import com.greenlightvietnam.greenlight.data.model.request.ChangePassRequestModel;
import com.greenlightvietnam.greenlight.data.model.request.CollaboratorsRequestModel;
import com.greenlightvietnam.greenlight.data.model.request.ComplainRequestModel;
import com.greenlightvietnam.greenlight.data.model.request.ContractCreateRequestModel;
import com.greenlightvietnam.greenlight.data.model.request.DefaultIDRequestModel;
import com.greenlightvietnam.greenlight.data.model.request.FileUploadRequestModel;
import com.greenlightvietnam.greenlight.data.model.request.GiftRequestModel;
import com.greenlightvietnam.greenlight.data.model.request.InfoRequestModel;
import com.greenlightvietnam.greenlight.data.model.request.KYCRequsetModel;
import com.greenlightvietnam.greenlight.data.model.request.PointContentModel;
import com.greenlightvietnam.greenlight.data.model.request.TransactionTreeRequestModel;
import com.greenlightvietnam.greenlight.data.model.request.UpdateAvatarRequestModel;
import com.greenlightvietnam.greenlight.data.model.request.WithdrawRequestModel;
import com.greenlightvietnam.greenlight.data.model.spread.ReferralProgressModel;
import com.greenlightvietnam.greenlight.data.model.spread.SpreadInfoModel;
import com.greenlightvietnam.greenlight.data.model.spread.SpreadMemberModel;
import com.greenlightvietnam.greenlight.data.model.spread.SpreadTotalModel;
import com.greenlightvietnam.greenlight.data.model.wallet.SeedOffersModel;
import com.greenlightvietnam.greenlight.data.model.wallet.SeedRedemptionModel;
import com.greenlightvietnam.greenlight.data.model.wallet.SeedRedemptionRequest;
import com.greenlightvietnam.greenlight.data.model.wallet.SeedStatusModel;
import com.greenlightvietnam.greenlight.data.model.wallet.TransactionHistoryModel;
import com.greenlightvietnam.greenlight.data.model.wallet.WalletBalanceModel;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.ui.base.dialog.AppDialogs;
import com.greenlightvietnam.greenlight.ui.wallet.WalletTypeEnum;
import com.greenlightvietnam.greenlight.utils.custom.InputStreamRequestBody;
import com.greenlightvietnam.greenlight.utils.ext.ActivityActions;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SPKeyEnum;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SharePreferencesManager;
import com.greenlightvietnam.greenlight.utils.ext.DisplayFormats;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

public class Repository {
    private final RestAPI.IRequestService restAPI = RestAPI.getRestAPI();
    private final EngagementApi engagement = RestAPI.getEngagementAPI();

    private String token() {
        return Objects.requireNonNull(SharePreferencesManager.getInstance().getValue(SPKeyEnum.TOKEN));
    }

    public Single<ProfileUserModel> onVerifyOtp(String account, String otp) {
        BaseRequestModel requestBody = new BaseRequestModel();
        requestBody.account = account;
        requestBody.otp = otp;
        return restAPI.verifyOtp(requestBody);
    }

    public Single<ResponseBase> onForgotPassword(String account) {
        BaseRequestModel requestBody = new BaseRequestModel();
        requestBody.account = account;
        return restAPI.forgotPassword(requestBody);
    }

    public Single<com.greenlightvietnam.greenlight.data.model.base.EmailAuthResponse> onVerifyOtpForgotPassword(String account, String otp) {
        BaseRequestModel requestBody = new BaseRequestModel();
        requestBody.account = account;
        requestBody.otp = otp;
        return restAPI.verifyOtpForgotPassword(requestBody);
    }

    public Single<ResponseBase> onChangePasswordForgot(String account, String otp, String resetToken, String password) {
        InfoRequestModel requestBody = new InfoRequestModel();
        requestBody.account = account;
        requestBody.otp = otp;
        requestBody.reset_token = resetToken;
        requestBody.password = password;
        requestBody.token = token();
        return restAPI.changePasswordForgot(requestBody);
    }

    public Single<ProfileUserModel> onRegistryAccount(
            String name, String password, String account, boolean enterprise, String company,
            String tax_code, String code_ref, String firebase_token, String business_certificate, String email
    ) {
        InfoRequestModel requestBody = new InfoRequestModel();
        requestBody.code_ref = code_ref;
        requestBody.name = name;
        requestBody.email = email;
        requestBody.password = password;
        requestBody.company = company;
        requestBody.enterprise = enterprise;
        requestBody.account = account;
        requestBody.tax_code = tax_code;
        requestBody.token = token();
        requestBody.firebase_token = firebase_token;
        requestBody.business_certificate = business_certificate;
        return restAPI.registryAccount(requestBody);
    }

    public Single<com.greenlightvietnam.greenlight.data.model.base.EmailAuthResponse> verifiedEmail() {
        return restAPI.verifiedEmail(token());
    }

    public Single<ResponseBase> requestEmailVerification(String email, String password) {
        return restAPI.requestEmailVerification(token(), Map.of("email", email, "password", password));
    }

    public Single<ResponseBase> confirmEmailVerification(String code) {
        return restAPI.confirmEmailVerification(token(), Map.of("otp", code));
    }

    public Single<ProfileUserModel> onRefreshToken() {
        String refresh_token = Objects.requireNonNull(SharePreferencesManager.getInstance().getValue(SPKeyEnum.REFRESH_TOKEN));
        InfoRequestModel requestBody = new InfoRequestModel();
        requestBody.refresh_token = refresh_token;
        return restAPI.refreshToken(requestBody);
    }

    public Single<ProfileUserModel> onCheckToken() {
        return restAPI.checkToken(token());
    }

    public Single<ProfileUserModel> onLoginAccount(String firebase_token, String account, String password) {
        InfoRequestModel requestBody = new InfoRequestModel();
        requestBody.account = account;
        requestBody.password = password;
        requestBody.token = token();
        requestBody.firebase_token = firebase_token;
        return restAPI.loginAccount(requestBody);
    }

    public Single<ResponseBase> onGetCO2() {
        return restAPI.getCO2(token());
    }

    public Single<PackageInvestModel> onGetPackageInvest() {
        return restAPI.getPackageInvest(token());
    }

    public Single<TermsOfServiceModel> onGetTermsOfService(String id) {
        return restAPI.getTermsOfService(id);
    }

    public Single<TreeModel> onGetTree() {
        return restAPI.getTree(token());
    }

    public Single<AdsModel> onGetAds() {
        return restAPI.getAds(token());
    }

    public Single<QuestionModel> onGetQuestion() {
        return restAPI.getQuestion(token()).map(response -> {
            if (!response.error && response.data.isEmpty()) {
                return new QuestionModel(new ArrayList<>(HomeGuideContent.questions()));
            }
            return response;
        });
    }

    public Single<NewsModel> onGetNews(int index) {
        return restAPI.getNews(token(), index).map(response -> {
            if (index == 0 && !response.error && response.data.isEmpty()) {
                return new NewsModel(new ArrayList<>(HomeGuideContent.news()));
            }
            return response;
        });
    }

    public Single<NewsDetailModel> onGetDetailNews(String id) {
        NewsDetailModel localArticle = HomeGuideContent.article(id);
        return localArticle == null ? restAPI.getDetailNews(token(), id) : Single.just(localArticle);
    }

    public Single<SpreadInfoModel> onGetSpreadInfo() {
        return restAPI.getSpreadInfo(token());
    }

    public Single<ReferralProgressModel> onReferralProgress(String phone) {
        return restAPI.referralProgress(token(), phone);
    }

    public Single<DetailTreeModel> onTreeDetail(String id) {
        return restAPI.treeDetail(token(), id);
    }

    public Single<ProjectModel> onProject() {
        return restAPI.project(token());
    }

    public Single<ProjectDetailModel> onProjectDetail(String id) {
        return restAPI.projectDetail(token(), id);
    }

    public Single<SpreadTotalModel> onGetSpreadTotal(String user_id) {
        return restAPI.getSpreadTotal(token(), user_id);
    }

    public Single<SpreadMemberModel> onGetSpreadMember(String user_id, int index) {
        return restAPI.getSpreadMember(token(), user_id, index);
    }

    public Single<TreePackageModel> onGetTreePackage(String projectId) {
        return restAPI.getTreePackage(token(), "person", projectId);
    }

    public Single<ComplainModel> onAddComplain(ComplainRequestModel complainRequestModel) {
        return restAPI.addComplain(token(), complainRequestModel);
    }

    public Single<TransactionTreeModel> onCreateTransaction(TransactionTreeRequestModel treeRequestModel) {
        return restAPI.createTransaction(token(), treeRequestModel);
    }

    public Single<ProfitModel> onGetProfit(int count, String treeId) {
        return restAPI.getProfit(token(), treeId, count);
    }

    public Single<ResponseBase> onCheckStatusTransaction(String id) {
        return restAPI.checkStatusTransaction(token(), id);
    }

    public Single<ResponseBase> onConfirmDemoPayment(String id) {
        return restAPI.confirmDemoPayment(token(), id);
    }

    public Single<ContractModel> onContractList(int page) {
        return restAPI.contractList(token(), page);
    }

    public void onUploadFile(Context context, Uri uri, Consumer<UploadFileModel> listener) {
        onUploadFile(context, uri, true, listener);
    }

    public void onUploadFile(
            Context context, Uri uri, boolean dismissDialog, Consumer<UploadFileModel> listener
    ) {
        AppDialogs.onDialogLoadingShadow(context);
        String filename = Objects.requireNonNull(ActivityActions.getFileName(context, uri));
        LifecycleRequests.subscribeUntilDestroy(
                restAPI.uploadFileName(token(), new FileUploadRequestModel(filename)),
                context, LoadingType.NOT, observer -> {
                    observer.onNext(upload -> {
                        uploadToServer(context, upload, uri, dismissDialog, listener);
                    });
                });
    }

    private void uploadToServer(
            Context context, UploadFileModel upload, Uri uri, boolean dismissDialog,
            Consumer<UploadFileModel> listener
    ) {
        String mimeType = context.getContentResolver().getType(uri);
        if (mimeType == null) {
            return;
        }
        String path = upload.upload.replace(RestAPI.URLS3, "");
        InputStreamRequestBody body = new InputStreamRequestBody(context.getContentResolver(), uri);
        RestAPI.getRestAPIUpFile().uploadToServer(mimeType, path, body)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        result -> finishUpload(upload, dismissDialog, listener),
                        error -> finishUpload(upload, dismissDialog, listener));
    }

    private void finishUpload(
            UploadFileModel upload, boolean dismissDialog, Consumer<UploadFileModel> listener
    ) {
        listener.accept(upload);
        if (dismissDialog) {
            AppDialogs.onDismissDialogLoading(500);
        }
    }

    public Single<ResponseBase> onContractCreate(String id) {
        return restAPI.contractCreate(token(), new ContractCreateRequestModel(id));
    }

    public Single<CheckGiftModel> onCheckGive() {
        return restAPI.checkGive(token());
    }

    public Single<GiftInboxModel> onGiftInbox() {
        return restAPI.giftInbox(token());
    }

    public Single<ResponseBase> onUpdateGift(GiftRequestModel giftRequestModel) {
        return restAPI.updateGift(token(), giftRequestModel);
    }

    public Single<WalletBalanceModel> onWalletBalance() {
        return restAPI.walletBalance(token());
    }

    public Single<TransactionHistoryModel> onTransactionHistory(
            WalletTypeEnum typeEnum, int index, String start_time, String start_end
    ) {
        String part = switch (typeEnum) {
            case MONEY -> "history_vn";
            case GREEN_POINT -> "history_green";
            case SEED_POINT -> "history_seed";
        };
        return restAPI.transactionHistory(token(), part, index,
                DisplayFormats.convertDate(start_time, DisplayFormats.DATE_FORMAT, "yyyy-MM-dd"),
                DisplayFormats.convertDate(start_end, DisplayFormats.DATE_FORMAT, "yyyy-MM-dd"));
    }

    public Single<UserBankModel> onBank() {
        return restAPI.bank(token());
    }

    public Single<ResponseBase> onSetDefaultBankAccount(String id) {
        return restAPI.defaultBankAccount(token(), new DefaultIDRequestModel(id));
    }

    public Single<PointContentModel> onPointContent(WalletTypeEnum typeEnum) {
        String part = switch (typeEnum) {
            case GREEN_POINT -> "content_green";
            case SEED_POINT -> "content_seed";
            default -> "content_vn";
        };
        return restAPI.pointContent(token(), part);
    }

    public Single<ResponseBase> onAddBank(AddBankRequestModel addBankRequestModel) {
        return restAPI.addBank(token(), addBankRequestModel);
    }

    public Single<ResponseBase> onAddWithdraw(WithdrawRequestModel withdrawRequestModel) {
        return restAPI.addWithdraw(token(), withdrawRequestModel);
    }

    public Single<ResponseBase> onDepositDemo(int amount, String requestId) {
        Map<String, Object> body = new HashMap<>();
        body.put("total", amount);
        body.put("request_id", requestId);
        return restAPI.depositDemo(token(), body);
    }

    public Single<SeedStatusModel> onSeedStatus() {
        return restAPI.seedStatus(token());
    }

    public Single<SeedStatusModel> onSeedCheckIn() {
        return restAPI.seedCheckIn(token());
    }

    public Single<SeedOffersModel> onSeedOffers() {
        return restAPI.seedOffers(token());
    }

    public Single<SeedRedemptionModel> onRedeemSeed(SeedRedemptionRequest request) {
        return restAPI.redeemSeed(token(), request);
    }

    public Single<ConfigBackModel> onConfigBanks() {
        return restAPI.configBanks(token());
    }

    public Single<ResponseBase> onDeleteBankAccount(String idBank) {
        return restAPI.deleteBankAccount(token(), new WithdrawRequestModel(idBank, "", "", "", 0, null));
    }

    public Single<ForestModel> onForest() {
        return restAPI.forest(token());
    }

    public Single<ResponseBase> updateProfile(String name, String email, String address) {
        return restAPI.updateKyc(token(), java.util.Map.of("name", name, "email", email, "address", address));
    }

    public Single<ResponseBase> submitKyc(KYCRequsetModel form) {
        return restAPI.submitKyc(token(), form);
    }

    public Single<ResponseBase> onChangePassword(ChangePassRequestModel changePassRequestModel) {
        return restAPI.changePassword(token(), changePassRequestModel);
    }

    public Single<InfoKYCModel> onGetKYC() {
        return restAPI.getKYC(token());
    }

    public Single<InfoKYCModel> getKycDetails(boolean images) {
        return restAPI.getKycDetails(token(), images);
    }

    public Single<InfoKYCModel> reviewKyc(String phone) {
        return restAPI.reviewKyc(token(), phone);
    }

    public Single<ResponseBase> approveReviewedKyc(String phone) {
        return restAPI.approveReviewedKyc(token(), phone);
    }

    public Single<ResponseBase> onRequestKyc() {
        return restAPI.requestKyc(token());
    }

    public Single<CertificationRequestModel> onCertification() {
        return restAPI.certification(token());
    }

    public Single<ContactModel> onContact() {
        return restAPI.contact(token());
    }

    public Single<NotificationModel> onNotification(int index) {
        return restAPI.notification(token(), index);
    }

    public Single<ContractModel.Detail> onRegistrationDetail(String id) {
        return restAPI.registrationDetail(token(), id);
    }

    public Single<ProjectModel> favorites() {
        return engagement.favorites(token());
    }

    public Single<EngagementResponse<FavoriteState>> favorite(String id) {
        return engagement.favorite(token(), id);
    }

    public Single<EngagementResponse<FavoriteState>> setFavorite(String id, boolean saved) {
        return saved ? engagement.save(token(), id) : engagement.remove(token(), id);
    }

    public Single<EngagementResponse<List<OrderFeedback>>> orderFeedback(String id, boolean admin) {
        return admin ? engagement.adminFeedback(token(), id) : engagement.userFeedback(token(), id);
    }

    public Single<EngagementResponse<OrderFeedback>> sendFeedback(String id, String content) {
        return engagement.send(token(), id, new FeedbackMessage(content));
    }

    public Single<EngagementResponse<OrderFeedback>> replyToFeedback(String id, String entry, String content) {
        return engagement.reply(token(), id, entry, new FeedbackReply(content));
    }

    public Single<Boolean> hasUnreadNotifications() {
        return hasUnreadNotifications(0);
    }

    public Single<Boolean> hasUnreadNotifications(int index) {
        return onNotification(index).flatMap(page -> {
            if (page.error) {
                return Single.error(new IllegalStateException(page.msg));
            }
            for (NotificationModel.Data item : page.data) {
                if (!item.isRead) {
                    return Single.just(true);
                }
            }
            if (page.index > index && !page.data.isEmpty()) {
                return hasUnreadNotifications(page.index);
            }
            return Single.just(false);
        });
    }

    public Single<ResponseBase> onUpdateAvatar(UpdateAvatarRequestModel updateAvatarRequestModel) {
        return restAPI.updateAvatar(token(), updateAvatarRequestModel);
    }

    public Single<ResponseBase> onReadNotification(DefaultIDRequestModel defaultIDRequestModel) {
        return restAPI.readNotification(token(), defaultIDRequestModel);
    }

    public Single<ResponseBase> onSubmitCtv(CollaboratorsRequestModel collaborators) {
        return restAPI.submitCtv(token(), collaborators);
    }
}
