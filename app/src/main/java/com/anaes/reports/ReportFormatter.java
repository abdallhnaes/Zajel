package com.anaes.reports;

import java.util.List;

public final class ReportFormatter {
    private ReportFormatter() { }

    public static String toShareText(List<Invoice> invoices, ReportTotals totals) {
        StringBuilder sb = new StringBuilder();
        sb.append(AppConfig.APP_NAME).append(" - ").append(AppConfig.REPORT_TITLE).append('\n');
        sb.append("الخط: ").append(AppConfig.ROUTE).append('\n');
        sb.append("أجرة الراكب: ").append(AppConfig.FARE_PER_PASSENGER).append(" ل.ت").append('\n');
        sb.append("--------------------------------\n");
        for (Invoice i : invoices) {
            sb.append(i.id).append(") ")
                    .append(DateHelper.dayName(i.date)).append(" ").append(i.date)
                    .append(" | الوصول: ").append(i.arrivals)
                    .append(" | المدخول: ").append(i.income())
                    .append(" | الوقود: ").append(i.fuel)
                    .append(" | الأعطال: ").append(i.repairs)
                    .append(" | السائق: ").append(i.driver)
                    .append(" | المعاون: ").append(i.assistant)
                    .append(" | الصافي: ").append(i.net())
                    .append('\n');
        }
        sb.append("--------------------------------\n");
        sb.append("إجمالي الوصول: ").append(totals.arrivals).append('\n');
        sb.append("إجمالي المدخول: ").append(totals.income).append(" ل.ت").append('\n');
        sb.append("إجمالي المصاريف: ").append(totals.expenses).append(" ل.ت").append('\n');
        sb.append("الصافي النهائي: ").append(totals.net).append(" ل.ت").append('\n');
        sb.append("الباقي للسائق: ").append(totals.remainingDriver).append(" ل.ت").append('\n');
        sb.append("الباقي للمعاون: ").append(totals.remainingAssistant).append(" ل.ت").append('\n');
        sb.append(AppConfig.NOTE).append('\n');
        return sb.toString();
    }
}
