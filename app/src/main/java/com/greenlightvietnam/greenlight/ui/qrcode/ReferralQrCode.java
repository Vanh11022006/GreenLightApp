package com.greenlightvietnam.greenlight.ui.qrcode;

import androidx.annotation.Nullable;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.util.Locale;
import java.util.regex.Pattern;

final class ReferralQrCode {
    private static final Pattern REFERRAL_CODE = Pattern.compile("GL[0-9]+");

    private ReferralQrCode() {}

    @Nullable
    static String read(String payload) {
        String text = trim(payload);
        String plain = normalize(text);
        if (plain != null) return plain;

        try {
            URI url = new URI(text);
            String scheme = url.getScheme();
            String query = url.getRawQuery();
            if (!("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
                    || url.getHost() == null || query == null) return null;
            String result = null;
            for (String parameter : query.split("&")) {
                String[] parts = parameter.split("=", 2);
                if (!URLDecoder.decode(parts[0], "UTF-8").equals("code")) continue;
                if (result != null) return null;
                result = parts.length == 2 ? URLDecoder.decode(parts[1], "UTF-8") : "";
            }
            return result == null ? null : normalize(result);
        } catch (URISyntaxException | IllegalArgumentException | UnsupportedEncodingException error) {
            return null;
        }
    }

    @Nullable
    private static String normalize(String value) {
        String code = trim(value).toUpperCase(Locale.ROOT);
        return REFERRAL_CODE.matcher(code).matches() ? code : null;
    }

    private static String trim(String text) {
        int start = 0;
        int end = text.length();
        while (start < end && isWhitespace(text.charAt(start))) start++;
        while (end > start && isWhitespace(text.charAt(end - 1))) end--;
        return text.substring(start, end);
    }

    private static boolean isWhitespace(char value) {
        return Character.isWhitespace(value) || Character.isSpaceChar(value);
    }
}
