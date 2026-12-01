package com.mano.khatma;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#06150C"), CARD = Color.parseColor("#102A1B"), ACC = Color.parseColor("#34D399"),
            TXT = Color.parseColor("#ECFDF3"), SUB = Color.parseColor("#8DB5A0"), GRN = Color.parseColor("#4ADE80"), AMB = Color.parseColor("#FBBF24"), RD = Color.parseColor("#F87171"), DEEP = Color.parseColor("#0F4A2C");
    static final int TOTAL = 604;
    static final long DAY = 86400000L;
    SharedPreferences sp; LinearLayout body;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    long dayIdx(long t) { Calendar c = Calendar.getInstance(); c.setTimeInMillis(t); return (c.getTimeInMillis() + c.getTimeZone().getOffset(t)) / DAY; }
    int page() { return sp.getInt("page", 0); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("📖 ختمتي", 30, ACC, true));
        c.addView(tv("خطة ختم القرآن: كام صفحة في اليوم وإنت فين", 14, SUB, false));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(14));
        setContentView(sv); render();
    }

    void render() {
        body.removeAllViews();
        if (!sp.contains("start")) {
            body.addView(tv("اختار هتختم في كام يوم، والتطبيق يحسب لك الصفحات اليومية (المصحف ٦٠٤ صفحة).", 14, SUB, false));
            int[] ds = {30, 60, 90, 180};
            for (final int d : ds) { TextView t = tv("ختمة في " + d + " يوم  •  " + String.format(Locale.US, "%.1f", TOTAL / (double) d) + " صفحة/يوم", 16, TXT, true); t.setPadding(dp(14), dp(14), dp(14), dp(14)); t.setBackground(bg(CARD, 14)); t.setOnClickListener(v -> begin(d)); body.addView(t, lp(10)); }
            TextView o = tv("مدة أخرى...", 15, ACC, true); o.setPadding(dp(14), dp(14), dp(14), dp(14)); o.setBackground(bg(CARD, 14)); o.setOnClickListener(v -> custom()); body.addView(o, lp(10));
            return;
        }
        int days = sp.getInt("days", 30), pg = page(); long today = dayIdx(System.currentTimeMillis()), st = sp.getLong("start", today);
        int elapsed = (int) (today - st); int dayNo = Math.min(days, elapsed + 1);
        double perDay = TOTAL / (double) days; int expected = (int) Math.min(TOTAL, Math.round(perDay * dayNo));
        int diff = pg - expected;
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setGravity(Gravity.CENTER); s.setPadding(dp(16), dp(18), dp(16), dp(18)); s.setBackground(bg(DEEP, 24));
        s.addView(tv("الصفحة", 13, SUB, false));
        s.addView(tv(pg + " / " + TOTAL, 40, ACC, true), lp(2));
        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); pb.setMax(TOTAL); pb.setProgress(pg); s.addView(pb, lp(6));
        s.addView(tv(String.format(Locale.US, "%.1f", pg * 100.0 / TOTAL) + "%   •   اليوم " + dayNo + " من " + days, 14, TXT, true), lp(6));
        body.addView(s);
        if (pg >= TOTAL) body.addView(tv("🎉 ما شاء الله، ختمت القرآن! تقبل الله.", 18, GRN, true), lp(14));
        else {
            int daysLeft = Math.max(1, days - elapsed); double need = (TOTAL - pg) / (double) daysLeft;
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(14), dp(16), dp(14)); c.setBackground(bg(CARD, 16));
            c.addView(tv(diff >= 0 ? "✅ قدام الخطة بـ " + diff + " صفحة" : "⏳ متأخر " + (-diff) + " صفحة عن الخطة", 16, diff >= 0 ? GRN : AMB, true));
            c.addView(tv("المتبقي " + (TOTAL - pg) + " صفحة في " + daysLeft + " يوم  =  " + String.format(Locale.US, "%.1f", need) + " صفحة/يوم", 14, TXT, false), lp(4));
            body.addView(c, lp(12));
        }
        LinearLayout r = new LinearLayout(this);
        int[] add = {1, 5, 10, 20};
        for (final int a : add) { TextView t = tv("+" + a, 17, Color.BLACK, true); t.setGravity(Gravity.CENTER); t.setPadding(dp(8), dp(14), dp(8), dp(14)); t.setBackground(bg(ACC, 14)); t.setOnClickListener(v -> { sp.edit().putInt("page", Math.min(TOTAL, page() + a)).apply(); render(); }); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMarginEnd(dp(6)); r.addView(t, p); }
        body.addView(r, lp(14));
        LinearLayout r2 = new LinearLayout(this);
        TextView set = tv("📍 حدد صفحتي", 14, TXT, true), rs = tv("↺ خطة جديدة", 14, TXT, true);
        for (TextView t : new TextView[]{set, rs}) { t.setGravity(Gravity.CENTER); t.setPadding(dp(8), dp(12), dp(8), dp(12)); t.setBackground(bg(CARD, 14)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMarginEnd(dp(6)); r2.addView(t, p); }
        set.setOnClickListener(v -> setPage());
        rs.setOnClickListener(v -> new AlertDialog.Builder(this).setMessage("مسح الخطة الحالية والبدء من جديد؟").setPositiveButton("مسح", (x, w) -> { sp.edit().clear().apply(); render(); }).setNegativeButton("إلغاء", null).show());
        body.addView(r2, lp(10));
        body.addView(tv("عدد الصفحات ٦٠٤ (مصحف المدينة). لو مصحفك بعدد مختلف الأرقام تقريبية. أزرار + تضيف لصفحتك الحالية.", 12, SUB, false), lp(14));
    }

    void begin(int d) { sp.edit().putInt("days", d).putLong("start", dayIdx(System.currentTimeMillis())).putInt("page", 0).apply(); render(); }

    void custom() {
        final EditText e = new EditText(this); e.setHint("عدد الأيام (مثال 45)"); e.setInputType(InputType.TYPE_CLASS_NUMBER); e.setSingleLine(true);
        LinearLayout f = new LinearLayout(this); f.setPadding(dp(20), dp(10), dp(20), 0); f.addView(e, new LinearLayout.LayoutParams(-1, -2));
        new AlertDialog.Builder(this).setTitle("مدة الختمة").setView(f).setPositiveButton("ابدأ", (x, w) -> { try { int d = Integer.parseInt(e.getText().toString().trim()); if (d < 1 || d > 1000) throw new Exception(); begin(d); } catch (Exception ex) { Toast.makeText(this, "اكتب عدد أيام من ١ إلى ١٠٠٠", Toast.LENGTH_SHORT).show(); } }).setNegativeButton("إلغاء", null).show();
    }

    void setPage() {
        final EditText e = new EditText(this); e.setHint("رقم الصفحة اللي وصلت لها (0-604)"); e.setInputType(InputType.TYPE_CLASS_NUMBER); e.setSingleLine(true);
        LinearLayout f = new LinearLayout(this); f.setPadding(dp(20), dp(10), dp(20), 0); f.addView(e, new LinearLayout.LayoutParams(-1, -2));
        new AlertDialog.Builder(this).setTitle("صفحتي الحالية").setView(f).setPositiveButton("حفظ", (x, w) -> { try { int p = Integer.parseInt(e.getText().toString().trim()); if (p < 0 || p > TOTAL) throw new Exception(); sp.edit().putInt("page", p).apply(); render(); } catch (Exception ex) { Toast.makeText(this, "اكتب رقم من ٠ إلى ٦٠٤", Toast.LENGTH_SHORT).show(); } }).setNegativeButton("إلغاء", null).show();
    }
}
