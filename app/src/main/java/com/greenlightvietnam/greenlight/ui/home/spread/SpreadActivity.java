package com.greenlightvietnam.greenlight.ui.home.spread;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.view.View;
import android.widget.Toast;
import androidx.core.text.HtmlCompat;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests;
import com.greenlightvietnam.greenlight.databinding.ActivitySpreadBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.utils.QRCodeCreateUtil;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;

public final class SpreadActivity extends BaseActivity<ActivitySpreadBinding> {
    public SpreadActivity() {
        super(ActivitySpreadBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar("Lan tỏa");
        binding.tvDescription.setText(HtmlCompat.fromHtml("Mời bạn bè tham gia bằng mã giới thiệu của bạn.",
                HtmlCompat.FROM_HTML_MODE_LEGACY));
        binding.imvQrCode.setVisibility(View.INVISIBLE);
        binding.tvCodeShare.setText("");
        binding.btnShare.setEnabled(false);
        binding.btnCopyCode.setEnabled(false);
        binding.btnShare.setOnClickListener(view -> {
            Intent share = new Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, "Mã giới thiệu GreenLight: " + binding.tvCodeShare.getText());
            startActivity(Intent.createChooser(share, null));
        });
        binding.btnCopyCode.setOnClickListener(view -> {
            ClipboardManager clipboard = getSystemService(ClipboardManager.class);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText("Mã giới thiệu", binding.tvCodeShare.getText()));
                Toast.makeText(this, "Đã sao chép mã", Toast.LENGTH_SHORT).show();
            }
        });
        loadCode();
        new SpreadMembers(this, repository, binding.rvSpreadList, binding.viewEmpty,
                binding.tvCount, binding.btnMoreInvestmentPackage, total -> {
                    boolean noActivity = total.total == 0 && total.count_tree == 0 && total.balance_seed == 0;
                    binding.viewInfoValue.setVisibility(noActivity ? View.GONE : View.VISIBLE);
                    binding.tvTotalMoney.setText(total.total + " " + Defaults.MONEY_UNIT);
                    binding.tvTotalTree.setText(total.count_tree + " " + Defaults.TREE_UNIT);
                    binding.tvTotalSeedPoint.setText(String.valueOf(total.balance_seed));
                }).load();
    }

    private void loadCode() {
        LifecycleRequests.subscribeUntilDestroyNotCheckError(repository.onGetSpreadInfo(), this, LoadingType.NOT,
                observer -> {
                    observer.onNext(result -> {
                        showCode(result.data.code);
                    });
                    observer.onError((message, code, type) -> {
                        binding.tvCodeShare.setText("Không tải được mã");
                    });
                });
    }

    private void showCode(String code) {
        binding.tvCodeShare.setText(code);
        binding.btnShare.setEnabled(true);
        binding.btnCopyCode.setEnabled(true);
        binding.imvQrCode.setVisibility(View.VISIBLE);
        binding.imvQrCode.post(() -> {
            if (!isFinishing() && binding.imvQrCode.getWidth() > 0 && binding.imvQrCode.getHeight() > 0) {
                binding.imvQrCode.setImageBitmap(QRCodeCreateUtil.createQRCode(this, code, binding.imvQrCode.getWidth(),
                        binding.imvQrCode.getHeight(), R.drawable.ic_logo_qr));
            }
        });
    }
}
