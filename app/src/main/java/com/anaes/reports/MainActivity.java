package com.anaes.reports;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class MainActivity extends Activity {
    private InvoiceRepository repository;
    private LinearLayout reportArea;
    private EditText dateInput, arrivalsInput, fuelInput, repairsInput, driverInput, assistantInput;

    private final int GREEN = Color.rgb(15, 118, 110);
    private final int GREEN_DARK = Color.rgb(17, 94, 89);
    private final int DARK = Color.rgb(31, 41, 55);
    private final int LIGHT = Color.rgb(240, 253, 250);
    private final int CARD_STROKE = Color.rgb(153, 246, 228);
    private final int ORANGE = Color.rgb(249, 115, 22);
    private final int BLUE = Color.rgb(37, 99, 235);
    private final int GRAY = Color.rgb(100, 116, 139);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            repository = new InvoiceRepository(this);
            setContentView(createContent());
            fillDefaults();
            refreshReport();
        } catch (Exception e) {
            showSafeError(e);
        }
    }

    private View createContent() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.setBackgroundColor(Color.rgb(248, 250, 252));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(16), dp(12), dp(22));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        scroll.addView(root);

        LinearLayout header = panel(GREEN, GREEN_DARK);
        TextView title = text(AppConfig.APP_NAME, 30, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        header.addView(title, matchWrap());
        TextView sub = text("تطبيق فواتير باص الزاجل - حساب تلقائي وحفظ داخل الهاتف", 14, Color.WHITE, false);
        sub.setGravity(Gravity.CENTER);
        header.addView(sub, matchWrap());
        TextView route = text("الخط: " + AppConfig.ROUTE + "   |   أجرة الراكب: " + AppConfig.FARE_PER_PASSENGER + " ل.ت", 14, Color.WHITE, true);
        route.setGravity(Gravity.CENTER);
        header.addView(route, matchWrap());
        root.addView(header);

        LinearLayout form = card();
        form.addView(sectionTitle("إضافة أو تعديل فاتورة"));
        form.addView(text("اكتب تاريخ اليوم والبيانات، وإذا كان التاريخ موجودًا سيتم تعديل نفس الفاتورة بدل تكرارها.", 13, GRAY, false));

        dateInput = input("التاريخ مثال: 2026/06/24", false);
        arrivalsInput = input("الوصول / عدد الركاب", true);
        fuelInput = input("الوقود", true);
        repairsInput = input("الأعطال", true);
        driverInput = input("أجار السائق", true);
        assistantInput = input("أجار المعاون / المدفوع للمعاون", true);

        form.addView(label("التاريخ"));
        form.addView(dateInput);
        form.addView(label("الوصول"));
        form.addView(arrivalsInput);
        form.addView(twoInputs("الوقود", fuelInput, "الأعطال", repairsInput));
        form.addView(twoInputs("أجار السائق", driverInput, "أجار المعاون", assistantInput));

        LinearLayout buttons = rowButtons();
        buttons.addView(button("حفظ الفاتورة", GREEN, new View.OnClickListener() {
            @Override public void onClick(View v) { saveInvoice(); }
        }));
        buttons.addView(button("تفريغ الحقول", GRAY, new View.OnClickListener() {
            @Override public void onClick(View v) { clearInputs(); fillDefaults(); }
        }));
        form.addView(buttons);

        LinearLayout buttons2 = rowButtons();
        buttons2.addView(button("حذف تاريخ الحقل", ORANGE, new View.OnClickListener() {
            @Override public void onClick(View v) { deleteDate(); }
        }));
        buttons2.addView(button("مشاركة التقرير", BLUE, new View.OnClickListener() {
            @Override public void onClick(View v) { shareReport(); }
        }));
        form.addView(buttons2);

        LinearLayout buttons3 = rowButtons();
        buttons3.addView(button("حذف آخر فاتورة", Color.rgb(190, 18, 60), new View.OnClickListener() {
            @Override public void onClick(View v) { deleteLast(); }
        }));
        buttons3.addView(button("استرجاع البيانات الأساسية", DARK, new View.OnClickListener() {
            @Override public void onClick(View v) { repository.resetToSeed(); fillDefaults(); refreshReport(); toast("تمت استعادة البيانات الأساسية"); }
        }));
        form.addView(buttons3);
        root.addView(form);

        reportArea = new LinearLayout(this);
        reportArea.setOrientation(LinearLayout.VERTICAL);
        root.addView(reportArea, matchWrap());
        return scroll;
    }

    private void saveInvoice() {
        String date = DateHelper.normalize(dateInput.getText().toString());
        if (date.length() == 0 || !DateHelper.isValidDate(date)) {
            dateInput.setError("اكتب التاريخ بهذا الشكل: 2026/06/24");
            toast("التاريخ غير صحيح");
            return;
        }
        int arrivals = NumberText.parseInt(arrivalsInput.getText().toString());
        if (arrivals <= 0) {
            arrivalsInput.setError("اكتب عدد الوصول");
            toast("عدد الوصول مطلوب");
            return;
        }

        Invoice invoice = new Invoice(0, date, arrivals,
                NumberText.parseInt(fuelInput.getText().toString()),
                NumberText.parseInt(repairsInput.getText().toString()),
                NumberText.parseInt(driverInput.getText().toString()),
                NumberText.parseInt(assistantInput.getText().toString()));
        repository.upsert(invoice);
        toast("تم حفظ الفاتورة");
        clearInputs();
        fillDefaults();
        refreshReport();
    }

    private void deleteDate() {
        String date = DateHelper.normalize(dateInput.getText().toString());
        if (repository.deleteByDate(date)) {
            toast("تم حذف فاتورة التاريخ " + date);
            clearInputs();
            fillDefaults();
            refreshReport();
        } else {
            toast("لم أجد فاتورة بهذا التاريخ");
        }
    }

    private void deleteLast() {
        if (repository.deleteLast()) {
            toast("تم حذف آخر فاتورة");
            fillDefaults();
            refreshReport();
        } else {
            toast("لا توجد فواتير للحذف");
        }
    }

    private void refreshReport() {
        if (reportArea == null) return;
        reportArea.removeAllViews();
        List<Invoice> invoices = repository.load();
        ReportTotals totals = ReportCalculator.calculate(invoices);

        LinearLayout summary = card();
        summary.addView(sectionTitle("ملخص الحسابات"));
        summary.addView(summaryGrid(
                metric("إجمالي الوصول", String.valueOf(totals.arrivals), Color.rgb(124, 58, 237)),
                metric("إجمالي المدخول", NumberText.amount(totals.income), ORANGE),
                metric("إجمالي الوقود", NumberText.amount(totals.fuel), GREEN),
                metric("إجمالي الأعطال", NumberText.amount(totals.repairs), BLUE),
                metric("أجار السائق", NumberText.amount(totals.driver), DARK),
                metric("أجار المعاون", NumberText.amount(totals.assistant), GRAY),
                metric("إجمالي المصاريف", NumberText.amount(totals.expenses), Color.rgb(13, 148, 136)),
                metric("الصافي النهائي", NumberText.amount(totals.net), totals.net >= 0 ? GREEN : Color.rgb(220, 38, 38)),
                metric("الباقي للسائق", NumberText.amount(totals.remainingDriver), DARK),
                metric("الباقي للمعاون", NumberText.amount(totals.remainingAssistant), ORANGE)
        ));
        reportArea.addView(summary);

        LinearLayout tableCard = card();
        tableCard.addView(sectionTitle("لائحة الفواتير"));
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        TableLayout table = new TableLayout(this);
        table.setShrinkAllColumns(false);
        table.setStretchAllColumns(false);
        table.addView(row(true, "#", "اليوم", "التاريخ", "الوصول", "المدخول", "الوقود", "الأعطال", "السائق", "المعاون", "الصافي"));
        for (int x = 0; x < invoices.size(); x++) {
            Invoice i = invoices.get(x);
            table.addView(row(false,
                    String.valueOf(i.id),
                    DateHelper.dayName(i.date),
                    i.date,
                    String.valueOf(i.arrivals),
                    NumberText.amount(i.income()),
                    NumberText.amount(i.fuel),
                    NumberText.amount(i.repairs),
                    NumberText.amount(i.driver),
                    NumberText.amount(i.assistant),
                    NumberText.amount(i.net())));
        }
        hsv.addView(table);
        tableCard.addView(hsv);
        tableCard.addView(text(AppConfig.NOTE, 14, DARK, true));
        reportArea.addView(tableCard);
    }

    private LinearLayout summaryGrid(View... items) {
        LinearLayout wrapper = new LinearLayout(this);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        LinearLayout row = null;
        for (int i = 0; i < items.length; i++) {
            if (i % 2 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                wrapper.addView(row, matchWrap());
            }
            row.addView(items[i]);
        }
        return wrapper;
    }

    private TextView metric(String title, String value, int color) {
        TextView tv = text(title + "\n" + value, 14, Color.WHITE, true);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(8), dp(10), dp(8), dp(10));
        tv.setBackground(round(color, dp(14), 0, color));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        p.setMargins(dp(4), dp(5), dp(4), dp(5));
        tv.setLayoutParams(p);
        return tv;
    }

    private TableRow row(boolean header, String... cells) {
        TableRow row = new TableRow(this);
        row.setGravity(Gravity.CENTER);
        for (String c : cells) {
            TextView tv = text(c, header ? 14 : 13, header ? Color.WHITE : DARK, header);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(dp(10), dp(8), dp(10), dp(8));
            tv.setMinWidth(dp(92));
            tv.setBackgroundColor(header ? GREEN : Color.WHITE);
            row.addView(tv);
        }
        return row;
    }

    private TextView sectionTitle(String value) {
        TextView tv = text(value, 20, GREEN, true);
        tv.setPadding(0, dp(4), 0, dp(8));
        return tv;
    }

    private TextView label(String value) {
        TextView tv = text(value, 13, DARK, true);
        tv.setPadding(dp(4), dp(8), dp(4), 0);
        return tv;
    }

    private LinearLayout twoInputs(String label1, EditText first, String label2, EditText second) {
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.HORIZONTAL);
        outer.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout c1 = inputColumn(label1, first);
        LinearLayout c2 = inputColumn(label2, second);
        outer.addView(c1);
        outer.addView(c2);
        return outer;
    }

    private LinearLayout inputColumn(String label, EditText input) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        p.setMargins(dp(4), 0, dp(4), 0);
        col.setLayoutParams(p);
        col.addView(label(label));
        col.addView(input);
        return col;
    }

    private LinearLayout rowButtons() {
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.HORIZONTAL);
        ll.setGravity(Gravity.CENTER);
        ll.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return ll;
    }

    private LinearLayout card() {
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(dp(12), dp(12), dp(12), dp(12));
        ll.setBackground(round(LIGHT, dp(18), dp(1), CARD_STROKE));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, dp(12), 0, dp(4));
        ll.setLayoutParams(p);
        return ll;
    }

    private LinearLayout panel(int colorStart, int colorEnd) {
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(dp(12), dp(14), dp(12), dp(14));
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{colorStart, colorEnd});
        bg.setCornerRadius(dp(20));
        ll.setBackground(bg);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, 0, 0, dp(4));
        ll.setLayoutParams(p);
        return ll;
    }

    private GradientDrawable round(int color, int radius, int stroke, int strokeColor) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(radius);
        if (stroke > 0) bg.setStroke(stroke, strokeColor);
        return bg;
    }

    private EditText input(String hint, boolean number) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextSize(15);
        e.setSingleLine(true);
        e.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        e.setPadding(dp(10), dp(8), dp(10), dp(8));
        e.setInputType(number ? InputType.TYPE_CLASS_NUMBER : InputType.TYPE_CLASS_TEXT);
        e.setBackground(round(Color.WHITE, dp(12), dp(1), Color.rgb(203, 213, 225)));
        return e;
    }

    private Button button(String label, int color, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(13);
        b.setAllCaps(false);
        b.setBackground(round(color, dp(12), 0, color));
        b.setOnClickListener(l);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        p.setMargins(dp(4), dp(8), dp(4), dp(4));
        b.setLayoutParams(p);
        return b;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(value);
        tv.setTextSize(size);
        tv.setTextColor(color);
        tv.setGravity(Gravity.RIGHT);
        tv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        if (bold) tv.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        tv.setPadding(0, dp(4), 0, dp(4));
        return tv;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private void fillDefaults() {
        if (dateInput != null && dateInput.getText().toString().trim().length() == 0) dateInput.setText(repository.nextSuggestedDate());
        if (repairsInput != null && repairsInput.getText().toString().trim().length() == 0) repairsInput.setText(String.valueOf(AppConfig.DEFAULT_REPAIRS));
        if (driverInput != null && driverInput.getText().toString().trim().length() == 0) driverInput.setText(String.valueOf(AppConfig.DEFAULT_DRIVER_WAGE));
        if (assistantInput != null && assistantInput.getText().toString().trim().length() == 0) assistantInput.setText(String.valueOf(AppConfig.DEFAULT_ASSISTANT_PAID));
    }

    private void clearInputs() {
        if (dateInput != null) dateInput.setText("");
        if (arrivalsInput != null) arrivalsInput.setText("");
        if (fuelInput != null) fuelInput.setText("");
        if (repairsInput != null) repairsInput.setText("");
        if (driverInput != null) driverInput.setText("");
        if (assistantInput != null) assistantInput.setText("");
    }

    private void shareReport() {
        List<Invoice> invoices = repository.load();
        ReportTotals totals = ReportCalculator.calculate(invoices);
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, AppConfig.APP_NAME + " - تقرير الباص");
        send.putExtra(Intent.EXTRA_TEXT, ReportFormatter.toShareText(invoices, totals));
        startActivity(Intent.createChooser(send, "مشاركة التقرير"));
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private void showSafeError(Exception e) {
        TextView tv = new TextView(this);
        tv.setPadding(dp(16), dp(16), dp(16), dp(16));
        tv.setText(AppConfig.APP_NAME + "\nحدث خطأ أثناء فتح التطبيق.\n" + e.getClass().getSimpleName());
        tv.setTextSize(18);
        tv.setGravity(Gravity.CENTER);
        setContentView(tv);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }
}
