package com.anaes.reports;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class InvoiceRepository {
    private static final String PREF = "A_NAES_DATA";
    private static final String KEY = "invoices_json_v3";
    private final SharedPreferences prefs;

    public InvoiceRepository(Context context) {
        prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public List<Invoice> load() {
        String raw = prefs.getString(KEY, null);
        if (raw == null || raw.trim().length() == 0) {
            List<Invoice> initial = seed();
            save(initial);
            return initial;
        }
        ArrayList<Invoice> items = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) items.add(Invoice.fromJson(arr.getJSONObject(i)));
            normalize(items);
        } catch (Exception e) {
            items = new ArrayList<>(seed());
            save(items);
        }
        return items;
    }

    public void upsert(Invoice invoice) {
        List<Invoice> list = load();
        String targetDate = DateHelper.normalize(invoice.date);
        boolean updated = false;
        for (int x = 0; x < list.size(); x++) {
            if (DateHelper.normalize(list.get(x).date).equals(targetDate)) {
                invoice.id = list.get(x).id;
                list.set(x, invoice);
                updated = true;
                break;
            }
        }
        if (!updated) list.add(invoice);
        normalize(list);
        save(list);
    }

    public boolean deleteByDate(String rawDate) {
        String target = DateHelper.normalize(rawDate);
        if (target.length() == 0) return false;
        List<Invoice> list = load();
        boolean removed = false;
        for (int i = list.size() - 1; i >= 0; i--) {
            if (DateHelper.normalize(list.get(i).date).equals(target)) {
                list.remove(i);
                removed = true;
            }
        }
        if (removed) {
            normalize(list);
            save(list);
        }
        return removed;
    }

    public boolean deleteLast() {
        List<Invoice> list = load();
        if (list.isEmpty()) return false;
        list.remove(list.size() - 1);
        normalize(list);
        save(list);
        return true;
    }

    public void resetToSeed() {
        save(seed());
    }

    public String nextSuggestedDate() {
        List<Invoice> list = load();
        if (list.isEmpty()) return "2026/06/20";
        String next = DateHelper.nextDateAfter(list.get(list.size() - 1).date);
        return next.length() == 0 ? "" : next;
    }

    public void save(List<Invoice> list) {
        try {
            normalize(list);
            JSONArray arr = new JSONArray();
            for (Invoice i : list) arr.put(i.toJson());
            prefs.edit().putString(KEY, arr.toString()).apply();
        } catch (Exception ignored) { }
    }

    private void normalize(List<Invoice> list) {
        Collections.sort(list, new Comparator<Invoice>() {
            @Override public int compare(Invoice a, Invoice b) {
                return DateHelper.compareDates(a.date, b.date);
            }
        });
        for (int i = 0; i < list.size(); i++) list.get(i).id = i + 1;
    }

    private List<Invoice> seed() {
        ArrayList<Invoice> list = new ArrayList<>();
        list.add(new Invoice(1, "2026/06/20", 220, 3115, 0, 450, 100));
        list.add(new Invoice(2, "2026/06/21", 222, 2315, 550, 450, 0));
        list.add(new Invoice(3, "2026/06/22", 221, 1800, 0, 450, 0));
        list.add(new Invoice(4, "2026/06/23", 232, 2000, 0, 450, 0));
        normalize(list);
        return list;
    }
}
