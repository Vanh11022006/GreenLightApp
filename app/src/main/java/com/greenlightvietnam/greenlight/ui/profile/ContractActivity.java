package com.greenlightvietnam.greenlight.ui.profile;

import android.Manifest;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.rest.exception.LoadingType;
import com.greenlightvietnam.greenlight.databinding.ActivityContractBinding;
import com.greenlightvietnam.greenlight.ui.base.BaseActivity;
import com.greenlightvietnam.greenlight.ui.base.dialog.AppDialogs;
import com.greenlightvietnam.greenlight.ui.profile.adapter.ContractAdapter;
import com.greenlightvietnam.greenlight.utils.constant.Defaults;
import com.greenlightvietnam.greenlight.utils.ext.AppPermissions;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.app.AlertDialog;

import static com.greenlightvietnam.greenlight.data.rest.exception.LifecycleRequests.*;

public final class ContractActivity extends BaseActivity<ActivityContractBinding> {
    private final ContractAdapter adapter = new ContractAdapter();
    private BroadcastReceiver downloadReceiver;

    public ContractActivity() {
        super(ActivityContractBinding::inflate);
    }

    @Override
    public void onCreate() {
        initViewTopBar(getString(R.string.contract), () -> finishWithCode(Defaults.FINISH_ACTIVITY));
        adapter.setRecyclerView(binding.rvContractList, binding.viewEmptyContract,
                RecyclerView.VERTICAL);
        adapter.setOnAdapterListener((id, item, position) -> {
            if (id == 1) {
                subscribeUntilDestroyNotCheckError(repository.onContractCreate(item._id), this,
                        LoadingType.SHOW_SHADOW, observer -> {
                            observer.onNext(result -> {
                                showVerification(true);
                            });
                            observer.onError((message, code, type) -> {
                                if (Defaults.NOT_VERIFIED_KYC.equals(code)) showVerification(false);
                            });
                        });
            }
            if (id == 2) {
                Runnable download = () -> downloadPdf(item.certification_url);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) download.run();
                else AppPermissions.runWhenGranted(this, download, Manifest.permission.WRITE_EXTERNAL_STORAGE);
            }
        });
        binding.tvContractTotalUnsigned.setVisibility(View.GONE);
        binding.tvContractCount.setText(String.valueOf(adapter.getItemCount()));
        adapter.setLoadData(null, page -> subscribeUntilDestroy(repository.onContractList(page), this, page, observer -> {
            observer.onNext(result -> {
                adapter.setItems(result.list, result.page);
                binding.tvContractCount.setText(String.valueOf(result.total));
                binding.viewInfoContract.setVisibility(View.VISIBLE);
                binding.tvContractTotalUnsigned.setVisibility(result.total_unsigned > 0 ? View.VISIBLE : View.GONE);
                binding.tvContractTotalUnsigned.setText("Bạn có " + result.total_unsigned + " hợp đồng cần phải ký");
            });
            observer.onError((message, code, type) -> {
                binding.viewEmptyContract.setVisibility(View.VISIBLE);
                binding.viewInfoContract.setVisibility(View.GONE);
                binding.rvContractList.setVisibility(View.GONE);
            });
        }));
        binding.btnTree.setOnClickListener(view -> finishWithCode(Defaults.PROJECT_DETAIL_FINISH_ACTIVITY));
    }

    private void finishWithCode(int code) {
        setResult(RESULT_OK, new Intent().putExtra("code", code));
        finish();
    }

    private void showVerification(boolean verified) {
        View content = getLayoutInflater().inflate(R.layout.dialog_identity_verification, null, false);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(content).create();
        TextView title = content.findViewById(R.id.tvTitle);
        TextView description = content.findViewById(R.id.tvDescription);
        carbon.widget.TextView verify = content.findViewById(R.id.btnVerify);
        if (verified) {
            ImageView image = content.findViewById(R.id.imvVerify);
            image.setImageResource(R.drawable.ic_verified_identity);
            title.setText(R.string.notification);
            description.setText("Greenlight Việt Nam đã gửi hợp đồng vào\nemail của bạn. Bạn hãy truy cập email của\nmình để ký hợp đồng này.");
            verify.setText(R.string.verify);
        }
        verify.setOnClickListener(view -> {
            if (!verified) finishWithCode(Defaults.CONTRACT_ACTIVITY_OPEN_KYC);
            dialog.dismiss();
        });
        content.findViewById(R.id.btnClose).setOnClickListener(view -> dialog.dismiss());
        dialog.setOnDismissListener(ignored -> {
            if (verified) adapter.reloadData();
        });
        dialog.show();
    }

    private void downloadPdf(String url) {
        if (downloadReceiver != null || url == null || url.isBlank()) return;
        Uri source = Uri.parse(url);
        String name = source.getLastPathSegment();
        if (name == null) name = "hop-dong.pdf";
        DownloadManager manager = getSystemService(DownloadManager.class);
        try {
            long id = manager.enqueue(new DownloadManager.Request(source).setTitle(name)
                    .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name));
            downloadReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1) != id) return;
                    clearDownloadReceiver();
                    AppDialogs.onDismissDialogLoadingNow();
                    try (android.database.Cursor result = manager.query(new DownloadManager.Query().setFilterById(id))) {
                        boolean success = result != null && result.moveToFirst()
                                && result.getInt(result.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                                == DownloadManager.STATUS_SUCCESSFUL;
                        Toast.makeText(ContractActivity.this, success ? "Tải hợp đồng thành công!"
                                : "Không tải được hợp đồng.", Toast.LENGTH_LONG).show();
                    }
                }
            };
            ContextCompat.registerReceiver(this, downloadReceiver,
                    new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), ContextCompat.RECEIVER_EXPORTED);
            AppDialogs.onDialogLoadingShadow(this);
        } catch (IllegalArgumentException | SecurityException exception) {
            downloadReceiver = null;
            Toast.makeText(this, "Không tải được hợp đồng.", Toast.LENGTH_LONG).show();
        }
    }

    private void clearDownloadReceiver() {
        if (downloadReceiver != null) {
            unregisterReceiver(downloadReceiver);
            downloadReceiver = null;
        }
    }

    @Override
    public void onDestroy() {
        clearDownloadReceiver();
        super.onDestroy();
    }
}
