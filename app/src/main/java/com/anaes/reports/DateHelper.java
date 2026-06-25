package com.anaes.reports;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class DateHelper {
    private DateHelper() { }

    private static final SimpleDateFormat FORMAT_SLASH = new SimpleDateFormat("yyyy/MM/dd", Locale.US);
    private static final SimpleDateFormat FORMAT_DASH = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    static {
        FORMAT_SLASH.setLenient(false);
        FORMAT_DASH.setLenient(false);
    }

    public static String normalize(String raw) {
        if (raw == null) return "";
        String value = raw.trim().replace('-', '/');
        if (value.length() == 0) return "";
        Date parsed = parse(value);
        if (parsed == null) return value;
        synchronized (FORMAT_SLASH) {
            return FORMAT_SLASH.format(parsed);
        }
    }

    public static boolean isValidDate(String raw) {
        return parse(normalize(raw)) != null;
    }

    public static String nextDateAfter(String raw) {
        Date parsed = parse(normalize(raw));
        if (parsed == null) return "";
        Calendar c = Calendar.getInstance(Locale.US);
        c.setTime(parsed);
        c.add(Calendar.DAY_OF_MONTH, 1);
        synchronized (FORMAT_SLASH) {
            return FORMAT_SLASH.format(c.getTime());
        }
    }

    public static String dayName(String raw) {
        Date parsed = parse(normalize(raw));
        if (parsed == null) return "-";
        Calendar c = Calendar.getInstance(Locale.US);
        c.setTime(parsed);
        switch (c.get(Calendar.DAY_OF_WEEK)) {
            case Calendar.SATURDAY: return "السبت";
            case Calendar.SUNDAY: return "الأحد";
            case Calendar.MONDAY: return "الإثنين";
            case Calendar.TUESDAY: return "الثلاثاء";
            case Calendar.WEDNESDAY: return "الأربعاء";
            case Calendar.THURSDAY: return "الخميس";
            case Calendar.FRIDAY: return "الجمعة";
            default: return "-";
        }
    }

    public static int compareDates(String a, String b) {
        Date da = parse(normalize(a));
        Date db = parse(normalize(b));
        if (da != null && db != null) return da.compareTo(db);
        return normalize(a).compareTo(normalize(b));
    }

    private static Date parse(String raw) {
        if (raw == null) return null;
        String value = raw.trim();
        if (value.length() == 0) return null;
        try {
            synchronized (FORMAT_SLASH) { return FORMAT_SLASH.parse(value.replace('-', '/')); }
        } catch (ParseException ignored) { }
        try {
            synchronized (FORMAT_DASH) { return FORMAT_DASH.parse(value.replace('/', '-')); }
        } catch (ParseException ignored) { }
        return null;
    }
}
