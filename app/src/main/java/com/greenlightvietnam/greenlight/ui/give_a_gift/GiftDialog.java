package com.greenlightvietnam.greenlight.ui.give_a_gift;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.google.gson.Gson;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.gift.CheckGiftModel;
import androidx.appcompat.app.AlertDialog;

public final class GiftDialog {
    private GiftDialog() {
    }

    public static void show(Context context, CheckGiftModel gift) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_give_a_gift, null, false);
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(view)
                .create();
        TextView content = view.findViewById(R.id.tvContent);
        content.setText("Bạn có một món quà từ " + gift.user.name + ". Bấm Mở quà để nhận vào tài khoản.");
        view.findViewById(R.id.btnClose).setOnClickListener(button -> dialog.dismiss());
        view.findViewById(R.id.btnOpenGift).setOnClickListener(button -> {
            context.startActivity(new Intent(context, OpenTheGiftPackActivity.class)
                    .putExtra("checkGift", new Gson().toJson(gift)));
            dialog.dismiss();
        });
        dialog.show();
    }
}
