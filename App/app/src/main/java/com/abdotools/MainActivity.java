package com.abdotools;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    private static final int BG = 0xFF0B1410;
    private static final int CARD = 0xFF14261C;
    private static final int STROKE = 0xFF22452F;
    private static final int GREEN = 0xFF22C55E;
    private static final int PINK = 0xFFFF4D8D;
    private static final int TEXT = 0xFFF2F6F3;
    private static final int MUTED = 0xFF9BA9A0;

    private static final String[][] ITEMS = {
        {"\uD83D\uDCCB", "لوحة المرشحين", "متابعة المتقدمين والمراحل", "https://files.instinct.com/6ul6vuseolt0"},
        {"\uD83D\uDCAC", "صفحة الرسايل", "رسايل جاهزة للنسخ", "https://files.instinct.com/32n2crd94pvb"},
        {"\uD83C\uDFA8", "المحرر", "تعديل الصور والفيديو", "https://abdo-tools.surge.sh/image/"},
        {"\uD83D\uDCC5", "جدول النهارده", "مذاكرة ومراجعة", "https://files.instinct.com/2nj7zyb6f38a-to-do-monday-14-12"},
        {"\uD83D\uDCCA", "الداشبورد", "نشاطك اليومي", "https://files.instinct.com/h2eh9akvpytv"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        int pad = dp(18);
        root.setPadding(pad, dp(32), pad, pad);

        TextView title = new TextView(this);
        title.setText("أدوات عبده");
        title.setTextColor(TEXT);
        title.setTextSize(27);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("كل حاجة في مكان واحد");
        sub.setTextColor(MUTED);
        sub.setTextSize(14);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-1, -2);
        subLp.bottomMargin = dp(20);
        root.addView(sub, subLp);

        for (int i = 0; i < ITEMS.length; i++) {
            root.addView(makeCard(ITEMS[i], i == 0 ? GREEN : (i == 2 ? PINK : GREEN)));
        }

        TextView foot = new TextView(this);
        foot.setText("اضغط على أي أداة تفتح جوه التطبيق");
        foot.setTextColor(0xFF6B7A72);
        foot.setTextSize(12);
        foot.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footLp = new LinearLayout.LayoutParams(-1, -2);
        footLp.topMargin = dp(14);
        root.addView(foot, footLp);

        ScrollView sc = new ScrollView(this);
        sc.setBackgroundColor(BG);
        sc.setFillViewport(true);
        sc.addView(root);
        setContentView(sc);
    }

    private View makeCard(final String[] item, int accent) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackground(rounded(CARD, dp(18), STROKE));
        card.setClickable(true);
        card.setFocusable(true);

        TextView icon = new TextView(this);
        icon.setText(item[0]);
        icon.setTextSize(26);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(-2, -2);
        iconLp.setMarginEnd(dp(14));
        card.addView(icon, iconLp);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        TextView t = new TextView(this);
        t.setText(item[1]);
        t.setTextColor(TEXT);
        t.setTextSize(18);
        t.setTypeface(Typeface.DEFAULT_BOLD);

        TextView s = new TextView(this);
        s.setText(item[2]);
        s.setTextColor(MUTED);
        s.setTextSize(13);

        col.addView(t);
        col.addView(s);
        card.addView(col, new LinearLayout.LayoutParams(0, -2, 1f));

        View bar = new View(this);
        bar.setBackground(rounded(accent, dp(2), accent));
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(dp(4), dp(38));
        barLp.setMarginStart(dp(12));
        card.addView(bar, barLp);

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(MainActivity.this, WebActivity.class);
                i.putExtra("url", item[3]);
                i.putExtra("name", item[1]);
                startActivity(i);
            }
        });

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(12);
        card.setLayoutParams(lp);
        return card;
    }

    private GradientDrawable rounded(int fill, int radius, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(radius);
        g.setStroke(dp(1), stroke);
        return g;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }
}
