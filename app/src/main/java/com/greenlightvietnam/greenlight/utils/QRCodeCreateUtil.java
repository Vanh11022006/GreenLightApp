package com.greenlightvietnam.greenlight.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.util.Log;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import java.util.EnumMap;
import java.util.Map;

public final class QRCodeCreateUtil {
    private QRCodeCreateUtil() {
    }

    public static Bitmap createQRCode(Context context, String content, int width, int height, int logoResource) {
        if (content == null || content.isEmpty() || width <= 0 || height <= 0) {
            return null;
        }
        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.CHARACTER_SET, "utf-8");
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        try {
            BitMatrix matrix = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, width, height, hints);
            int[] pixels = new int[width * height];
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    pixels[y * width + x] = matrix.get(x, y) ? Color.BLACK : Color.WHITE;
                }
            }
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
            if (logoResource != 0) {
                Bitmap logo = BitmapFactory.decodeResource(context.getResources(), logoResource);
                if (logo != null && logo.getWidth() > 0 && logo.getHeight() > 0) {
                    Canvas canvas = new Canvas(bitmap);
                    float scale = width / 5f / logo.getWidth();
                    canvas.scale(scale, scale, width / 2, height / 2);
                    canvas.drawBitmap(logo, (width - logo.getWidth()) / 2, (height - logo.getHeight()) / 2, null);
                }
            }
            return bitmap;
        } catch (WriterException error) {
            Log.w("QRCodeCreateUtil", "Could not generate referral QR code", error);
            return null;
        }
    }
}
