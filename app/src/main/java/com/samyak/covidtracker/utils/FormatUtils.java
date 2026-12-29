package com.samyak.covidtracker.utils;

import java.text.DateFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public final class FormatUtils {

    private FormatUtils() {
    }

    public static long parseLong(String value) {
        if (value == null) {
            return 0L;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return 0L;
        }
        try {
            return Long.parseLong(trimmed);
        } catch (NumberFormatException e) {
            try {
                // WHO CSV emits scientific notation/decimals for Global totals (e.g. 7.79884552E8)
                return Math.round(Double.parseDouble(trimmed));
            } catch (NumberFormatException ignored) {
                return 0L;
            }
        }
    }

    public static String formatNumber(long value) {
        return NumberFormat.getInstance().format(value);
    }

    public static String formatHttpDate(String httpDateHeader) {
        if (httpDateHeader == null || httpDateHeader.trim().isEmpty()) {
            return "Source: WHO Open Data";
        }
        SimpleDateFormat parser = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.US);
        parser.setTimeZone(TimeZone.getTimeZone("GMT"));
        DateFormat output = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
        try {
            Date date = parser.parse(httpDateHeader.trim());
            if (date != null) {
                return "Updated " + output.format(date) + " · WHO";
            }
        } catch (ParseException ignored) {
        }
        return "Updated · WHO";
    }

    public static String getInitials(String countryName) {
        if (countryName == null || countryName.trim().isEmpty()) {
            return "?";
        }
        String[] parts = countryName.trim().split("\\s+");
        if (parts.length >= 2) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase(Locale.US);
        }
        String word = parts[0];
        return word.substring(0, Math.min(2, word.length())).toUpperCase(Locale.US);
    }
}
