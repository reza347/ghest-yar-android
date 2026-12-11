package ir.ghestyar.app;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.AdapterView;
import android.widget.TextView;
import android.widget.Toast;
import android.text.InputType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int NAVY = Color.rgb(15, 32, 61);
    private static final int BLUE = Color.rgb(36, 104, 230);
    private static final int TEAL = Color.rgb(20, 190, 169);
    private static final int MUTED = Color.rgb(107, 123, 149);
    private static final int BACK = Color.rgb(245, 248, 253);
    private final BigDecimal[] rates = { new BigDecimal("4"), new BigDecimal("4.5"),
            new BigDecimal("5"), new BigDecimal("5.5"), new BigDecimal("6") };
    private final Button[] rateButtons = new Button[5];
    private int rateIndex = 2;
    private EditText price, advance;
    private Spinner months;
    private TextView installmentText, monthlyProfitText, totalProfitText, balanceText,
            totalInstallmentsText, overallText, errorText;
    private InstallmentCalculator.Result result;
    private final NumberFormat persian = NumberFormat.getNumberInstance(new Locale("fa", "IR"));

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(NAVY);
        getWindow().setNavigationBarColor(NAVY);
        getWindow().getDecorView().setSystemUiVisibility(0);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        persian.setMaximumFractionDigits(0);
        persian.setRoundingMode(RoundingMode.HALF_UP);
        build();
        SharedPreferences p = getPreferences(MODE_PRIVATE);
        price.setText(p.getString("price", "100000000"));
        advance.setText(p.getString("advance", "40000000"));
        rateIndex = Math.max(0, Math.min(4, p.getInt("rate", 2)));
        updateRates();
        months.setSelection(Math.max(0, Math.min(13, p.getInt("months", 6) - 1)));
        calculate();
    }

    private int dp(float value) { return (int) (getResources().getDisplayMetrics().density * value + .5f); }
    private GradientDrawable bg(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radius));
        return g;
    }
    private GradientDrawable bordered(int color, int stroke, int radius) {
        GradientDrawable g = bg(color, radius);
        g.setStroke(dp(1), stroke);
        return g;
    }
    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return l;
    }
    private LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return l;
    }
    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h));
    }
    private TextView text(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(sp);
        t.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        return t;
    }
    private void build() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BACK);
        LinearLayout page = vertical();
        page.setPadding(dp(18), dp(20), dp(18), dp(24));
        scroll.addView(page);
        setContentView(scroll);

        LinearLayout header = horizontal();
        TextView icon = text("◈", 29, Color.WHITE, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(bg(BLUE, 16));
        header.addView(icon, lp(54, 54));
        LinearLayout heading = vertical();
        heading.setPadding(dp(12), 0, 0, 0);
        heading.addView(text("قسط‌یار", 26, NAVY, true));
        heading.addView(text("محاسبه هوشمند فروش اقساطی", 12, MUTED, false));
        header.addView(heading, new LinearLayout.LayoutParams(0, -2, 1f));
        page.addView(header, lp(-1, 66));

        LinearLayout entryCard = vertical();
        entryCard.setPadding(dp(16), dp(17), dp(16), dp(16));
        entryCard.setBackground(bg(Color.WHITE, 20));
        entryCard.setElevation(dp(3));
        LinearLayout.LayoutParams cardLp = lp(-1, -2);
        cardLp.topMargin = dp(16);
        page.addView(entryCard, cardLp);
        entryCard.addView(text("اطلاعات خرید", 18, NAVY, true));
        TextView hint = text("مبلغ‌ها را به تومان وارد کنید", 12, MUTED, false);
        LinearLayout.LayoutParams hintLp = lp(-1, 28);
        hintLp.bottomMargin = dp(8);
        entryCard.addView(hint, hintLp);

        price = addInput(entryCard, "قیمت نقدی کالا (تومان)");
        advance = addInput(entryCard, "مبلغ پیش‌پرداخت (تومان)");

        TextView rateTitle = text("درصد سود ماهانه", 14, NAVY, true);
        LinearLayout.LayoutParams rateTitleLp = lp(-1, 35);
        rateTitleLp.topMargin = dp(8);
        entryCard.addView(rateTitle, rateTitleLp);
        LinearLayout rateRow = horizontal();
        for (int i=0; i<rates.length; i++) {
            final int index = i;
            Button b = new Button(this);
            b.setAllCaps(false);
            b.setTextSize(12);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setPadding(0,0,0,0);
            b.setText(percent(rates[i]) + "٪");
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(44), 1f);
            p.setMargins(dp(2), 0, dp(2), 0);
            rateRow.addView(b, p);
            rateButtons[i] = b;
            b.setOnClickListener(v -> { rateIndex = index; updateRates(); calculate(); });
        }
        entryCard.addView(rateRow, lp(-1, 46));
        updateRates();

        TextView monthTitle = text("تعداد اقساط", 14, NAVY, true);
        LinearLayout.LayoutParams monthTitleLp = lp(-1, 35);
        monthTitleLp.topMargin = dp(10);
        entryCard.addView(monthTitle, monthTitleLp);
        months = new Spinner(this);
        String[] choices = new String[14];
        for (int i=0;i<14;i++) choices[i] = digits(i + 1) + " ماه";
        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, choices);
        months.setAdapter(ad);
        months.setBackground(bordered(BACK, Color.rgb(226, 234, 245), 12));
        months.setPadding(dp(12), 0, dp(12), 0);
        entryCard.addView(months, lp(-1, 51));

        errorText = text("", 12, Color.rgb(184, 42, 59), false);
        errorText.setGravity(Gravity.CENTER);
        entryCard.addView(errorText, lp(-1, 30));

        LinearLayout report = vertical();
        report.setPadding(dp(18), dp(18), dp(18), dp(18));
        GradientDrawable dark = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[] { Color.rgb(17, 50, 92), NAVY });
        dark.setCornerRadius(dp(20));
        report.setBackground(dark);
        report.setElevation(dp(4));
        LinearLayout.LayoutParams repLp = lp(-1, -2);
        repLp.topMargin = dp(18);
        page.addView(report, repLp);
        TextView reportTitle = text("◈  نتیجه محاسبه", 18, Color.WHITE, true);
        report.addView(reportTitle, lp(-1, 35));
        TextView payCaption = text("مبلغ هر قسط", 14, Color.rgb(186, 210, 237), false);
        payCaption.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams payLp = lp(-1, 30);
        payLp.topMargin = dp(10);
        report.addView(payCaption, payLp);
        installmentText = text("—", 28, Color.WHITE, true);
        installmentText.setGravity(Gravity.CENTER);
        report.addView(installmentText, lp(-1, 50));

        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(65, 89, 127));
        LinearLayout.LayoutParams dividerLp = lp(-1, 1);
        dividerLp.topMargin = dp(14);
        dividerLp.bottomMargin = dp(12);
        report.addView(divider, dividerLp);
        balanceText = addResultRow(report, "مانده پس از پیش‌پرداخت");
        monthlyProfitText = addResultRow(report, "مبلغ سود ماهانه");
        totalProfitText = addResultRow(report, "میزان سود کل");
        totalInstallmentsText = addResultRow(report, "مجموع مبلغ اقساط");
        overallText = addResultRow(report, "جمع کل پرداختی مشتری");
        TextView rounding = text("مبلغ هر قسط به نزدیک‌ترین تومان گرد می‌شود.", 10,
                Color.rgb(165, 187, 213), false);
        rounding.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams roundingLp = lp(-1, 30);
        roundingLp.topMargin = dp(12);
        report.addView(rounding, roundingLp);

        LinearLayout actions = horizontal();
        Button save = action("ذخیره نتیجه", BLUE);
        Button share = action("اشتراک‌گذاری", Color.rgb(18, 126, 118));
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(0, dp(51), 1f);
        ap.setMargins(dp(4), 0, dp(4), 0);
        actions.addView(save, ap);
        LinearLayout.LayoutParams ap2 = new LinearLayout.LayoutParams(0, dp(51), 1f);
        ap2.setMargins(dp(4), 0, dp(4), 0);
        actions.addView(share, ap2);
        LinearLayout.LayoutParams actionsLp = lp(-1, 51);
        actionsLp.topMargin = dp(16);
        page.addView(actions, actionsLp);

        TextWatcher watcher = new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) { calculate(); }
            public void afterTextChanged(Editable s) {}
        };
        price.addTextChangedListener(watcher);
        advance.addTextChangedListener(watcher);
        months.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int position, long id) { calculate(); }
            public void onNothingSelected(AdapterView<?> p) {}
        });
        save.setOnClickListener(v -> {
            if (result == null) { Toast.makeText(this, "ابتدا مقادیر معتبر وارد کنید", Toast.LENGTH_SHORT).show(); return; }
            getPreferences(MODE_PRIVATE).edit()
                    .putString("price", price.getText().toString())
                    .putString("advance", advance.getText().toString())
                    .putInt("rate", rateIndex).putInt("months", months.getSelectedItemPosition() + 1).apply();
            Toast.makeText(this, "محاسبه ذخیره شد", Toast.LENGTH_SHORT).show();
        });
        share.setOnClickListener(v -> {
            if (result == null) { Toast.makeText(this, "ابتدا مقادیر معتبر وارد کنید", Toast.LENGTH_SHORT).show(); return; }
            String message = "گزارش قسط‌یار\n"
                    + "قیمت نقدی: " + money(parse(price.getText().toString())) + "\n"
                    + "پیش‌پرداخت: " + money(parse(advance.getText().toString())) + "\n"
                    + "سود ماهانه: " + percent(rates[rateIndex]) + "٪\n"
                    + "تعداد اقساط: " + digits(months.getSelectedItemPosition()+1) + " ماه\n"
                    + "سود ماهانه: " + money(result.monthlyProfit) + "\n"
                    + "سود کل: " + money(result.totalProfit) + "\n"
                    + "هر قسط: " + money(result.installment) + "\n"
                    + "جمع کل پرداختی: " + money(result.overall);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, message);
            startActivity(Intent.createChooser(intent, "اشتراک‌گذاری گزارش"));
        });
    }
    private Button action(String label, int color) {
        Button b = new Button(this);
        b.setAllCaps(false);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        b.setBackground(bg(color, 13));
        return b;
    }
    private EditText addInput(LinearLayout card, String label) {
        TextView title = text(label, 14, NAVY, true);
        card.addView(title, lp(-1, 32));
        EditText field = new EditText(this);
        field.setSingleLine(true);
        field.setTextSize(18);
        field.setTextColor(NAVY);
        field.setGravity(Gravity.CENTER);
        field.setSelectAllOnFocus(true);
        field.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        field.setBackground(bordered(BACK, Color.rgb(226, 234, 245), 12));
        LinearLayout.LayoutParams fp = lp(-1, 54);
        fp.bottomMargin = dp(12);
        card.addView(field, fp);
        return field;
    }
    private TextView addResultRow(LinearLayout report, String label) {
        LinearLayout row = horizontal();
        TextView title = text(label, 13, Color.rgb(204, 222, 244), false);
        row.addView(title, new LinearLayout.LayoutParams(0, dp(37), 1f));
        TextView value = text("—", 14, Color.WHITE, true);
        value.setGravity(Gravity.CENTER_VERTICAL | Gravity.LEFT);
        row.addView(value, new LinearLayout.LayoutParams(0, dp(37), 1f));
        report.addView(row, lp(-1, 37));
        return value;
    }
    private void updateRates() {
        for (int i=0;i<rateButtons.length;i++) {
            if (rateButtons[i] == null) continue;
            boolean chosen = i == rateIndex;
            rateButtons[i].setTextColor(chosen ? Color.WHITE : NAVY);
            rateButtons[i].setBackground(bordered(chosen ? BLUE : BACK,
                    chosen ? BLUE : Color.rgb(225, 233, 244), 12));
        }
    }
    private String digits(int n) { return persian.format(n); }
    private String percent(BigDecimal v) {
        NumberFormat f = NumberFormat.getNumberInstance(new Locale("fa", "IR"));
        f.setMaximumFractionDigits(1);
        return f.format(v);
    }
    private String money(BigDecimal v) { return persian.format(v) + " تومان"; }
    private BigDecimal parse(String raw) {
        String s = raw.trim().replace(",", "").replace("٬", "").replace(" ", "")
                .replace("٫", ".");
        StringBuilder out = new StringBuilder();
        for (int i=0;i<s.length();i++) {
            char c=s.charAt(i);
            if (c>='۰' && c<='۹') out.append((char)('0'+c-'۰'));
            else if (c>='٠' && c<='٩') out.append((char)('0'+c-'٠'));
            else out.append(c);
        }
        return new BigDecimal(out.toString());
    }
    private void calculate() {
        if (price == null || advance == null || months == null || installmentText == null) return;
        try {
            result = InstallmentCalculator.calculate(parse(price.getText().toString()),
                    parse(advance.getText().toString()), rates[rateIndex],
                    months.getSelectedItemPosition() + 1);
            errorText.setText("");
            installmentText.setText(money(result.installment));
            balanceText.setText(money(result.balance));
            monthlyProfitText.setText(money(result.monthlyProfit));
            totalProfitText.setText(money(result.totalProfit));
            totalInstallmentsText.setText(money(result.installmentSum));
            overallText.setText(money(result.overall));
        } catch (Exception e) {
            result = null;
            errorText.setText("مبالغ معتبر وارد کنید؛ پیش‌پرداخت نباید بیشتر از قیمت باشد.");
            installmentText.setText("—");
            balanceText.setText("—");
            monthlyProfitText.setText("—");
            totalProfitText.setText("—");
            totalInstallmentsText.setText("—");
            overallText.setText("—");
        }
    }
}
