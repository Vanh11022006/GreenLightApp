package com.greenlightvietnam.greenlight.utils.ext;

import android.text.TextUtils;
import android.util.Patterns;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

public final class PhoneAndTime {
    private static final Pattern CAPITAL = Pattern.compile("[A-Z]");
    private static final Pattern SMALL = Pattern.compile("[a-z]");

    private PhoneAndTime() {
    }

    public static boolean isLowercaseValidator(String value) {
        return CAPITAL.matcher(value).find();
    }

    public static boolean isUppercaseValidator(String value) {
        return SMALL.matcher(value).find();
    }

    public static boolean isPhone(String phone) {
        return Patterns.PHONE.matcher(phone).matches();
    }

    public static boolean isValidPhone(String phone) {
        int length = TextUtils.getTrimmedLength(phone);
        return length >= 10 && length <= 13 && isPhone(phone);
    }

    public static String timeConversion(long millis) {
        long seconds = TimeUnit.MILLISECONDS.toSeconds(millis);
        long minutes = seconds / 60 % 60;
        long hours = seconds / 3600 % 24;
        return hours > 0
                ? String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds % 60)
                : String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds % 60);
    }

    public static String timeConverter(long millis) {
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(millis - minutes * 60 * 1000);
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }
}
