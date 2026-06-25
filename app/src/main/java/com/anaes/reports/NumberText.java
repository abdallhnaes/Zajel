package com.anaes.reports;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class NumberText {
    private NumberText() { }

    private static final DecimalFormat FORMATTER = new DecimalFormat("#,###", new DecimalFormatSymbols(Locale.US));

    public static String amount(int value) {
        synchronized (FORMATTER) {
            return FORMATTER.format(value) + " ل.ت";
        }
    }

    public static int parseInt(String raw) {
        if (raw == null) return 0;
        String cleaned = raw.trim().replace(",", "").replace(" ", "");
        if (cleaned.length() == 0) return 0;
        try { return Integer.parseInt(cleaned); }
        catch (Exception ignored) { return 0; }
    }
}
