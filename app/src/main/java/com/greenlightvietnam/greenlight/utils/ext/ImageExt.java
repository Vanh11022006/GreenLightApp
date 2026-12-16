package com.greenlightvietnam.greenlight.utils.ext;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.util.Base64;
import android.widget.ImageView;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.BitmapImageViewTarget;
import com.bumptech.glide.request.target.Target;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.greenlightvietnam.greenlight.BuildConfig;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SPKeyEnum;
import com.greenlightvietnam.greenlight.utils.sharePreferences.SharePreferencesManager;
import java.util.regex.Pattern;
import java.util.function.Consumer;

public final class ImageExt {
    private static final Pattern CERTIFICATE_PATH = Pattern.compile("/api/mobile/certificates/[0-9a-f-]{36}");

    private ImageExt() {
    }

    public static Bitmap convertBase64ToBitmap(String value) {
        byte[] bytes = Base64.decode(value, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }

    public static Bitmap createQRCode(String value) throws WriterException {
        BitMatrix matrix = new MultiFormatWriter().encode(value, BarcodeFormat.QR_CODE, 600, 600);
        int width = matrix.getWidth();
        int height = matrix.getHeight();
        int[] pixels = new int[width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (matrix.get(x, y)) pixels[y * width + x] = Color.BLACK;
            }
        }
        return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888);
    }

    public static void loadCertificate(ImageView view, String input, Consumer<Boolean> finished) {
        var requests = Glide.with(view);
        RequestBuilder<Drawable> request;
        if (!BuildConfig.BACKEND_URL.isEmpty() && CERTIFICATE_PATH.matcher(input).matches()) {
            String base = BuildConfig.BACKEND_URL;
            if (base.endsWith("/api/")) base = base.substring(0, base.length() - 5);
            String token = SharePreferencesManager.getInstance().getValue(SPKeyEnum.TOKEN, "");
            GlideUrl certificate = new GlideUrl(base + input, new LazyHeaders.Builder().addHeader("token", token).build());
            request = requests.load(certificate).diskCacheStrategy(DiskCacheStrategy.NONE).skipMemoryCache(true);
        } else {
            request = requests.load(input);
        }
        request.fitCenter().listener(new RequestListener<Drawable>() {
            @Override
            public boolean onLoadFailed(GlideException error, Object model, Target<Drawable> target,
                                        boolean first) {
                finished.accept(false);
                return false;
            }

            @Override
            public boolean onResourceReady(Drawable image, Object model, Target<Drawable> target,
                                           DataSource source, boolean first) {
                finished.accept(true);
                return false;
            }
        }).into(view);
    }

    public static void setImage(ImageView view, Context context, String input, int placeholder) {
        load(view, context, input, placeholder);
    }

    public static void setImage(Context context, ImageView view, String input) {
        load(view, context, input, 0);
    }

    public static void setImage(Context context, ImageView view, String input, int placeholder) {
        load(view, context, input, placeholder);
    }

    public static void setImage(ImageView view, Context context, Uri input, int placeholder) {
        load(view, context, input, placeholder);
    }

    private static void load(ImageView view, Context context, Object input, int placeholder) {
        var request = Glide.with(context).load(input);
        if (view.getWidth() > 0 && view.getHeight() > 0) request.override(view.getWidth(), view.getHeight());
        if (placeholder != 0) request.placeholder(placeholder);
        request.into(view);
    }

    public static void setImageRadius(ImageView view, Context context, String input, int dimension) {
        round(view, context, input, 0, dimension);
    }

    public static void setImageDrawable(ImageView view, Context context, String input, int placeholder) {
        round(view, context, input, placeholder, 0);
    }

    private static void round(ImageView view, Context context, String input, int placeholder, int dimension) {
        RequestBuilder<Bitmap> request = Glide.with(context).asBitmap().load(input).centerCrop();
        if (placeholder != 0) request.placeholder(placeholder);
        request.into(new BitmapImageViewTarget(view) {
            @Override protected void setResource(Bitmap resource) {
                RoundedBitmapDrawable drawable = RoundedBitmapDrawableFactory.create(context.getResources(), resource);
                if (dimension != 0) drawable.setCornerRadius(context.getResources().getDimension(dimension));
                view.setImageDrawable(drawable);
            }
        });
    }
}
