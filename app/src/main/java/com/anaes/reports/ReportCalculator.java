package com.anaes.reports;

import java.util.List;

public class ReportCalculator {
    public static ReportTotals calculate(List<Invoice> invoices) {
        ReportTotals t = new ReportTotals();
        for (Invoice i : invoices) {
            t.arrivals += i.arrivals;
            t.income += i.income();
            t.fuel += i.fuel;
            t.repairs += i.repairs;
            t.driver += i.driver;
            t.assistant += i.assistant;
        }
        t.expenses = t.fuel + t.repairs + t.driver + t.assistant;
        t.net = t.income - t.expenses;
        t.remainingDriver = 0;
        int countedDaysForAssistant = Math.max(0, invoices.size() - 1);
        t.remainingAssistant = countedDaysForAssistant * AppConfig.ASSISTANT_REMAINING_PER_DAY_AFTER_FIRST;
        return t;
    }
}
