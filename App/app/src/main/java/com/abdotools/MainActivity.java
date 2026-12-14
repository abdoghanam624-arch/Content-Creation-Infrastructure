package com.abdotools;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {

    private static final int BG = 0xFF0B1410;
    private static final int CARD = 0xFF14261C;
    private static final int STROKE = 0xFF22452F;
    private static final int GREEN = 0xFF22C55E;
    private static final int PINK = 0xFFFF4D8D;
    private static final int TEXT = 0xFFF2F6F3;
    private static final int MUTED = 0xFF9BA9A0;

    private static final String PREFS = "abdo_tools";
    private static final String KEY_APPS = "custom_apps";

    private static final String[][] ITEMS = {
        {"\uD83D\uDCCB", "لوحة المرشحين", "متابعة المتقدمين والمراحل", "https://files.instinct.com/6ul6vuseolt0"},
        {"\uD83D\uDCAC", "صفحة الرسايل", "رسايل جاهزة للنسخ", "https://files.instinct.com/32n2crd94pvb"},
        {"\uD83C\uDFA8", "المحرر", "تعديل الصور والفيديو", "https://abdo-tools.surge.sh/image/"},
        {"\uD83D\uDCC5", "جدول النهارده", "مذاكرة ومراجعة", "https://files.instinct.com/6rjhzszsi9e3"},
        {"\uD83D\uDCCA", "الداشبورد", "نشاطك اليومي", "https://files.instinct.com/h2eh9akvpytv"}
    };

    private SharedPreferences prefs;
    private LinearLayout list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (BuildConfig.START_URL != null && BuildConfig.START_URL.length() > 0) {
            Intent direct = new Intent(this, WebActivity.class);
            direct.putExtra("url", BuildConfig.START_URL);
            direct.putExtra("name", BuildConfig.APP_NAME);
            direct.putExtra("onlineUrl", BuildConfig.ONLINE_URL);
            startActivity(direct);
            finish();
            return;
        }

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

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

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list, new LinearLayout.LayoutParams(-1, -2));

        TextView foot = new TextView(this);
        foot.setText("دوس على أي أداة تفتح جوه التطبيق. ضغطة طويلة على أي أداة ضفتها تعدّلها أو تمسحها.");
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

        renderList();
    }

    private void renderList() {
        list.removeAllViews();

        for (int i = 0; i < ITEMS.length; i++) {
            int accent = i == 0 ? GREEN : (i == 2 ? PINK : GREEN);
            list.addView(makeCard(ITEMS[i][0], ITEMS[i][1], ITEMS[i][2], ITEMS[i][3], accent, -1));
        }

        JSONArray apps = loadApps();
        for (int i = 0; i < apps.length(); i++) {
            JSONObject o = apps.optJSONObject(i);
            if (o == null) continue;
            String name = o.optString("name", "");
            String url = o.optString("url", "");
            String label = o.optString("label", "");
            if (label.length() == 0) label = firstChar(name);
            int accent = accentOf(o.optString("color", ""));
            list.addView(makeCard(label, name, hostOf(url), url, accent, i));
        }

        list.addView(makeAddCard());
    }

    private View makeCard(final String icon, final String name, String sub, final String url, int accent, final int customIndex) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackground(rounded(CARD, dp(18), STROKE));
        card.setClickable(true);
        card.setFocusable(true);
        card.setMinimumHeight(dp(72));

        TextView iconView = new TextView(this);
        iconView.setText(icon);
        iconView.setTextSize(26);
        iconView.setTextColor(TEXT);
        iconView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(-2, -2);
        iconLp.setMarginEnd(dp(14));
        card.addView(iconView, iconLp);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        TextView t = new TextView(this);
        t.setText(name);
        t.setTextColor(TEXT);
        t.setTextSize(18);
        t.setTypeface(Typeface.DEFAULT_BOLD);

        TextView s = new TextView(this);
        s.setText(sub);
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
                i.putExtra("url", url);
                i.putExtra("name", name);
                startActivity(i);
            }
        });

        card.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (customIndex >= 0) {
                    showCardMenu(customIndex);
                } else {
                    toast("الأدوات الأساسية دي ثابتة");
                }
                return true;
            }
        });

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(12);
        card.setLayoutParams(lp);
        return card;
    }

    private View makeAddCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        card.setPadding(dp(16), dp(18), dp(16), dp(18));
        card.setBackground(rounded(CARD, dp(18), GREEN));
        card.setClickable(true);
        card.setFocusable(true);
        card.setMinimumHeight(dp(72));

        TextView t = new TextView(this);
        t.setText("\uFF0B  أضف تطبيق");
        t.setTextColor(GREEN);
        t.setTextSize(17);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.CENTER);

        TextView s = new TextView(this);
        s.setText("أي أداة أو لينك جديد");
        s.setTextColor(MUTED);
        s.setTextSize(12);
        s.setGravity(Gravity.CENTER);

        card.addView(t);
        card.addView(s);

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAppDialog(-1);
            }
        });

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(12);
        card.setLayoutParams(lp);
        return card;
    }

    private void showCardMenu(final int index) {
        JSONObject o = loadApps().optJSONObject(index);
        String name = o == null ? "" : o.optString("name", "");
        final String[] options = {"تعديل", "حذف"};
        new AlertDialog.Builder(this)
            .setTitle(name)
            .setItems(options, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface d, int which) {
                    if (which == 0) {
                        showAppDialog(index);
                    } else {
                        confirmDelete(index);
                    }
                }
            })
            .setNegativeButton("إلغاء", null)
            .show();
    }

    private void confirmDelete(final int index) {
        JSONObject o = loadApps().optJSONObject(index);
        String name = o == null ? "" : o.optString("name", "");
        new AlertDialog.Builder(this)
            .setMessage("تمسح «" + name + "»؟")
            .setPositiveButton("امسح", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface d, int which) {
                    deleteApp(index);
                }
            })
            .setNegativeButton("إلغاء", null)
            .show();
    }

    private void showAppDialog(final int index) {
        final boolean editing = index >= 0;
        JSONObject cur = editing ? loadApps().optJSONObject(index) : null;
        String name = cur == null ? "" : cur.optString("name", "");
        String url = cur == null ? "" : cur.optString("url", "");
        String label = cur == null ? "" : cur.optString("label", "");
        String color = cur == null ? "" : cur.optString("color", "");

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        int p = dp(20);
        box.setPadding(p, dp(8), p, 0);

        final EditText nameIn = field("اسم التطبيق", name);
        final EditText urlIn = field("اللينك https://...", url);
        final EditText labelIn = field("حرف أو رمز (اختياري)", label);
        final EditText colorIn = field("لون زي #22C55E (اختياري)", color);

        box.addView(nameIn);
        box.addView(urlIn);
        box.addView(labelIn);
        box.addView(colorIn);

        AlertDialog.Builder b = new AlertDialog.Builder(this);
        b.setTitle(editing ? "تعديل التطبيق" : "أضف تطبيق");
        b.setView(box);
        b.setPositiveButton("حفظ", null);
        b.setNegativeButton("إلغاء", null);
        final AlertDialog d = b.create();
        d.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialog) {
                d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String n = nameIn.getText().toString().trim();
                        String u = urlIn.getText().toString().trim();
                        if (n.length() == 0) {
                            toast("اكتب اسم التطبيق");
                            return;
                        }
                        if (u.length() == 0) {
                            toast("اكتب اللينك");
                            return;
                        }
                        if (!u.startsWith("http://") && !u.startsWith("https://")) {
                            u = "https://" + u;
                        }
                        saveApp(index, n, u, labelIn.getText().toString().trim(), colorIn.getText().toString().trim());
                        d.dismiss();
                    }
                });
            }
        });
        d.show();
    }

    private void saveApp(int index, String name, String url, String label, String color) {
        JSONArray apps = loadApps();
        JSONObject o = new JSONObject();
        try {
            o.put("name", name);
            o.put("url", url);
            o.put("label", label);
            o.put("color", color);
            if (index >= 0 && index < apps.length()) {
                apps.put(index, o);
            } else {
                apps.put(o);
            }
        } catch (Exception e) {
            toast("حصلت مشكلة، جرّب تاني");
            return;
        }
        saveApps(apps);
        renderList();
        toast(index >= 0 ? "تم التعديل" : "تمت الإضافة");
    }

    private void deleteApp(int index) {
        JSONArray apps = loadApps();
        JSONArray out = new JSONArray();
        for (int i = 0; i < apps.length(); i++) {
            if (i == index) continue;
            JSONObject o = apps.optJSONObject(i);
            if (o != null) out.put(o);
        }
        saveApps(out);
        renderList();
        toast("تم المسح");
    }

    private JSONArray loadApps() {
        try {
            return new JSONArray(prefs.getString(KEY_APPS, "[]"));
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    private void saveApps(JSONArray apps) {
        prefs.edit().putString(KEY_APPS, apps.toString()).apply();
    }

    private String firstChar(String s) {
        if (s == null || s.length() == 0) return "?";
        int cp = s.codePointAt(0);
        return new String(Character.toChars(cp));
    }

    private String hostOf(String url) {
        try {
            String h = Uri.parse(url).getHost();
            if (h != null && h.length() > 0) return h;
        } catch (Exception e) {
            // ignore
        }
        return url;
    }

    private int accentOf(String color) {
        if (color == null || color.trim().length() == 0) return GREEN;
        try {
            String c = color.trim();
            if (!c.startsWith("#")) c = "#" + c;
            return Color.parseColor(c);
        } catch (Exception e) {
            return GREEN;
        }
    }

    private EditText field(String hint, String value) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        e.setTextSize(15);
        e.setTextColor(TEXT);
        e.setHintTextColor(MUTED);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT);
        e.setBackground(rounded(0xFF0F1D16, dp(12), STROKE));
        e.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(10);
        e.setLayoutParams(lp);
        return e;
    }

    private void toast(String m) {
        Toast.makeText(this, m, Toast.LENGTH_SHORT).show();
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
