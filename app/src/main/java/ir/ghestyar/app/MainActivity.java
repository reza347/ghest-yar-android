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
        getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        persian.setMaximumFractionDigits(0);
        persian.setMinimumFractionDigits(0);
        persian.setGroupingUsed(true);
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
        // All calculator information is visible on one screen without a scrolling container.
        LinearLayout page = vertical();
        page.setBackgroundColor(BACK);
        page.setPadding(dp(11), dp(6), dp(11), dp(8));
        setContentView(page);

        LinearLayout header = horizontal();
        TextView icon = text("◈", 23, Color.WHITE, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(bg(BLUE, 11));
        header.addView(icon, lp(38, 38));
        LinearLayout heading = vertical();
        heading.setPadding(dp(8), 0, 0, 0);
        heading.addView(text("قسط‌یار", 20, NAVY, true));
        heading.addView(text("محاسبه هوشمند فروش اقساطی", 10, MUTED, false));
        header.addView(heading, new LinearLayout.LayoutParams(0, -2, 1f));
        page.addView(header, lp(-1, 44));

        LinearLayout entryCard = vertical();
        entryCard.setPadding(dp(11), dp(7), dp(11), dp(9));
        entryCard.setBackground(bg(Color.WHITE, 14));
        entryCard.setElevation(dp(2));
        LinearLayout.LayoutParams cardLp = lp(-1, -2);
        cardLp.topMargin = dp(7);
        page.addView(entryCard, cardLp);
        entryCard.addView(text("اطلاعات خرید  ·  تومان", 13, NAVY, true), lp(-1, 24));

        LinearLayout amountRow = horizontal();
        LinearLayout priceColumn = vertical();
        LinearLayout advanceColumn = vertical();
        price = addCompactInput(priceColumn, "قیمت نقدی کالا");
        advance = addCompactInput(advanceColumn, "پیش‌پرداخت");
        LinearLayout.LayoutParams colA = new LinearLayout.LayoutParams(0, -2, 1f);
        colA.setMargins(dp(3), 0, dp(3), 0);
        LinearLayout.LayoutParams colB = new LinearLayout.LayoutParams(0, -2, 1f);
        colB.setMargins(dp(3), 0, dp(3), 0);
        amountRow.addView(priceColumn, colA);
        amountRow.addView(advanceColumn, colB);
        entryCard.addView(amountRow, lp(-1, -2));

        TextView rateTitle = text("درصد سود ماهانه", 12, NAVY, true);
        LinearLayout.LayoutParams rateTitleLp = lp(-1, 22);
        rateTitleLp.topMargin = dp(5);
        entryCard.addView(rateTitle, rateTitleLp);
        LinearLayout rateRow = horizontal();
        for (int i = 0; i < rates.length; i++) {
            final int index = i;
            Button b = new Button(this);
            b.setAllCaps(false);
            b.setTextSize(11);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setPadding(0, 0, 0, 0);
            b.setText(percent(rates[i]) + "٪");
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(36), 1f);
            p.setMargins(dp(2), 0, dp(2), 0);
            rateRow.addView(b, p);
            rateButtons[i] = b;
            b.setOnClickListener(v -> { rateIndex = index; updateRates(); calculate(); });
        }
        entryCard.addView(rateRow, lp(-1, 36));
        updateRates();

        LinearLayout monthRow = horizontal();
        LinearLayout.LayoutParams monthRowLp = lp(-1, 39);
        monthRowLp.topMargin = dp(5);
        entryCard.addView(monthRow, monthRowLp);
        TextView monthTitle = text("تعداد اقساط", 12, NAVY, true);
        monthRow.addView(monthTitle, new LinearLayout.LayoutParams(0, -1, 1f));
        months = new Spinner(this);
        String[] choices = new String[14];
        for (int i = 0; i < 14; i++) choices[i] = digits(i + 1) + " ماه";
        ArrayAdapter<String> ad = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, choices);
        months.setAdapter(ad);
        months.setBackground(bordered(BACK, Color.rgb(226, 234, 245), 10));
        months.setPadding(dp(9), 0, dp(9), 0);
        monthRow.addView(months, new LinearLayout.LayoutParams(0, dp(35), 1f));

        errorText = text("", 11, Color.rgb(184, 42, 59), false);
        errorText.setGravity(Gravity.CENTER);
        errorText.setVisibility(View.GONE);
        entryCard.addView(errorText, lp(-1, -2));

        LinearLayout report = vertical();
        report.setPadding(dp(12), dp(8), dp(12), dp(9));
        GradientDrawable dark = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[] { Color.rgb(17, 50, 92), NAVY });
        dark.setCornerRadius(dp(14));
        report.setBackground(dark);
        report.setElevation(dp(2));
        LinearLayout.LayoutParams repLp = lp(-1, -2);
        repLp.topMargin = dp(8);
        page.addView(report, repLp);
        report.addView(text("نتیجه محاسبه", 14, Color.WHITE, true), lp(-1, 24));

        LinearLayout headline = horizontal();
        headline.addView(text("مبلغ هر قسط", 12, Color.rgb(186, 210, 237), false),
                new LinearLayout.LayoutParams(0, -1, 1f));
        installmentText = text("—", 21, Color.WHITE, true);
        installmentText.setSingleLine(true);
        installmentText.setGravity(Gravity.CENTER_VERTICAL | Gravity.LEFT);
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            installmentText.setAutoSizeTextTypeUniformWithConfiguration(15, 21, 1,
                    android.util.TypedValue.COMPLEX_UNIT_SP);
        }
        headline.addView(installmentText, new LinearLayout.LayoutParams(0, -1, 2f));
        report.addView(headline, lp(-1, 47));

        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(65, 89, 127));
        LinearLayout.LayoutParams dividerLp = lp(-1, 1);
        dividerLp.bottomMargin = dp(5);
        report.addView(divider, dividerLp);

        balanceText = addResultRow(report, "مانده پس از پیش‌پرداخت");
        monthlyProfitText = addResultRow(report, "سود ماهانه");
        totalProfitText = addResultRow(report, "سود کل");
        totalInstallmentsText = addResultRow(report, "مجموع اقساط");
        overallText = addResultRow(report, "جمع کل پرداختی");

        LinearLayout actions = horizontal();
        Button save = action("ذخیره نتیجه", BLUE);
        Button share = action("اشتراک‌گذاری", Color.rgb(18, 126, 118));
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(0, dp(42), 1f);
        ap.setMargins(dp(2), 0, dp(2), 0);
        actions.addView(save, ap);
        LinearLayout.LayoutParams ap2 = new LinearLayout.LayoutParams(0, dp(42), 1f);
        ap2.setMargins(dp(2), 0, dp(2), 0);
        actions.addView(share, ap2);
        LinearLayout.LayoutParams actionsLp = lp(-1, 42);
        actionsLp.topMargin = dp(8);
        page.addView(actions, actionsLp);

        attachAmountFormatting(price);
        attachAmountFormatting(advance);
        months.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int position, long id) { calculate(); }
            public void onNothingSelected(AdapterView<?> p) {}
        });
        save.setOnClickListener(v -> {
            if (result == null) {
                Toast.makeText(this, "ابتدا مقادیر معتبر وارد کنید", Toast.LENGTH_SHORT).show();
                return;
            }
            getPreferences(MODE_PRIVATE).edit()
                    .putString("price", price.getText().toString())
                    .putString("advance", advance.getText().toString())
                    .putInt("rate", rateIndex)
                    .putInt("months", months.getSelectedItemPosition() + 1).apply();
            Toast.makeText(this, "محاسبه ذخیره شد", Toast.LENGTH_SHORT).show();
        });
        share.setOnClickListener(v -> {
            if (result == null) {
                Toast.makeText(this, "ابتدا مقادیر معتبر وارد کنید", Toast.LENGTH_SHORT).show();
                return;
            }
            String message = "گزارش قسط‌یار\n"
                    + "قیمت نقدی: " + money(parse(price.getText().toString())) + "\n"
                    + "پیش‌پرداخت: " + money(parse(advance.getText().toString())) + "\n"
                    + "درصد سود ماهانه: " + percent(rates[rateIndex]) + "٪\n"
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
    private EditText addCompactInput(LinearLayout column, String label) {
        column.addView(text(label, 11, NAVY, true), lp(-1, 22));
        EditText field = new EditText(this);
        field.setSingleLine(true);
        field.setTextSize(16);
        field.setTextColor(NAVY);
        field.setGravity(Gravity.CENTER);
        field.setSelectAllOnFocus(true);
        field.setInputType(InputType.TYPE_CLASS_NUMBER);
        field.setBackground(bordered(BACK, Color.rgb(226, 234, 245), 10));
        field.setPadding(dp(4), 0, dp(4), 0);
        column.addView(field, lp(-1, 41));
        return field;
    }
    private void attachAmountFormatting(EditText field) {
        field.addTextChangedListener(new TextWatcher() {
            private boolean changing = false;
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            public void afterTextChanged(Editable editable) {
                if (changing) return;
                String current = editable.toString();
                int cursor = Math.max(0, field.getSelectionStart());
                int digitsBefore = 0;
                for (int i = 0; i < Math.min(cursor, current.length()); i++) {
                    if (Character.isDigit(current.charAt(i))) digitsBefore++;
                }
                String number = stripGrouping(current);
                String formatted = number;
                if (!number.isEmpty()) {
                    try { formatted = persian.format(new BigDecimal(number)); }
                    catch (NumberFormatException ignored) {}
                }
                if (!current.equals(formatted)) {
                    changing = true;
                    field.setText(formatted);
                    int target = 0, seen = 0;
                    while (target < formatted.length() && seen < digitsBefore) {
                        if (Character.isDigit(formatted.charAt(target))) seen++;
                        target++;
                    }
                    field.setSelection(Math.min(formatted.length(), target));
                    changing = false;
                }
                calculate();
            }
        });
    }
    private String stripGrouping(String raw) {
        String s = raw.replace(",", "").replace("٬", "").replace(" ", "")
                .replace("\u00A0", "").replace("\u200E", "").replace("\u200F", "");
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '۰' && c <= '۹') out.append((char) ('0' + c - '۰'));
            else if (c >= '٠' && c <= '٩') out.append((char) ('0' + c - '٠'));
            else if (c >= '0' && c <= '9') out.append(c);
        }
        return out.toString();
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

    private TextView addResultRow(LinearLayout report, String label) {
        LinearLayout row = horizontal();
        TextView title = text(label, 12, Color.rgb(204, 222, 244), false);
        title.setSingleLine(true);
        row.addView(title, new LinearLayout.LayoutParams(0, -1, 1f));
        TextView value = text("—", 12, Color.WHITE, true);
        value.setSingleLine(true);
        value.setGravity(Gravity.CENTER_VERTICAL | Gravity.LEFT);
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            value.setAutoSizeTextTypeUniformWithConfiguration(10, 12, 1,
                    android.util.TypedValue.COMPLEX_UNIT_SP);
        }
        row.addView(value, new LinearLayout.LayoutParams(0, -1, 1.2f));
        report.addView(row, lp(-1, 27));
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
            errorText.setVisibility(View.GONE);
            installmentText.setText(money(result.installment));
            balanceText.setText(money(result.balance));
            monthlyProfitText.setText(money(result.monthlyProfit));
            totalProfitText.setText(money(result.totalProfit));
            totalInstallmentsText.setText(money(result.installmentSum));
            overallText.setText(money(result.overall));
        } catch (Exception e) {
            result = null;
            errorText.setText("مبلغ‌ها نامعتبرند یا پیش‌پرداخت بیشتر از قیمت است.");
            errorText.setVisibility(View.VISIBLE);
            installmentText.setText("—");
            balanceText.setText("—");
            monthlyProfitText.setText("—");
            totalProfitText.setText("—");
            totalInstallmentsText.setText("—");
            overallText.setText("—");
        }
    }
}
