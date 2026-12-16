package com.greenlightvietnam.greenlight.utils.ext;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.Locale;

public final class DisplayFormats {
    public static final String DATE_FORMAT = "dd/MM/yyyy";
    public static final String DATE_FORMAT3 = "HH:mm dd/MM/yyyy";
    public static final String DATE_FORMAT_TIME_ZONE = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";

    private DisplayFormats() {}

    public static String formatNumber(long value) {
        return formatGroupedNumber(value, ".");
    }

    public static String formatGroupedNumber(long value, String separator) {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.ROOT);
        symbols.setGroupingSeparator(separator.charAt(0));
        return new DecimalFormat("#,##0", symbols).format(value);
    }

    public static String convertDate(String value, String sourcePattern, String targetPattern) {
        if (value == null || value.trim().isEmpty()) return "";
        try {
            Date date;
            if (DATE_FORMAT_TIME_ZONE.equals(sourcePattern)) {
                date = Date.from(Instant.parse(value));
            } else {
                SimpleDateFormat parser = new SimpleDateFormat(sourcePattern, Locale.ROOT);
                parser.setLenient(false);
                date = parser.parse(value);
            }
            return new SimpleDateFormat(targetPattern, Locale.getDefault()).format(date);
        } catch (ParseException | java.time.format.DateTimeParseException error) {
            return value;
        }
    }
}
