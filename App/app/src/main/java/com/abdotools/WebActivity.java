package com.abdotools;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class WebActivity extends Activity {

    private static final int PICK_FILE = 41;
    private static final int BAR = 0xFF10201A;
    private static final int GREEN = 0xFF22C55E;
    private static final int TEXT = 0xFFF2F6F3;
    private static final String OFFLINE_ASSET = "file:///android_asset/wazafni.html";

    private WebView web;
    private SwipeRefreshLayout swipe;
    private ValueCallback<Uri[]> fileCallback;
    private String onlineUrl;
    private String offlineUrl;
    private TextView toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        final String url = getIntent().getStringExtra("url");
        String name = getIntent().getStringExtra("name");
        onlineUrl = getIntent().getStringExtra("onlineUrl");
        if (url == null) { finish(); return; }
        offlineUrl = url.startsWith("file://") ? url : OFFLINE_ASSET;
        final boolean hasOnline = onlineUrl != null && onlineUrl.length() > 0;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BAR);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(BAR);
        bar.setPadding(dp(4), dp(4), dp(4), dp(4));

        TextView back = button("رجوع");
        TextView title = new TextView(this);
        title.setText(name == null ? "" : name);
        title.setTextColor(TEXT);
        title.setTextSize(15);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        TextView reload = button("تحديث");
        TextView browser = button("متصفح");

        bar.addView(back);
        bar.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        if (hasOnline) {
            toggle = button("أونلاين");
            bar.addView(toggle);
        }
        bar.addView(reload);
        bar.addView(browser);
        root.addView(bar, new LinearLayout.LayoutParams(-1, -2));

        swipe = new SwipeRefreshLayout(this);
        swipe.setColorSchemeColors(GREEN);

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);

        web.addJavascriptInterface(new Bridge(), "AbdoSave");
        web.addJavascriptInterface(new InstinctBridge(), "InstinctAndroid");

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                return handle(r.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, String u) {
                return handle(Uri.parse(u));
            }

            @Override
            public void onPageFinished(WebView v, String u) {
                swipe.setRefreshing(false);
                v.evaluateJavascript(PATCH_JS, null);
                if (toggle != null) {
                    toggle.setText(u != null && u.startsWith("file://") ? "أونلاين" : "أوفلاين");
                }
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                swipe.setRefreshing(false);
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams params) {
                fileCallback = cb;
                try {
                    Intent i = params.createIntent();
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    startActivityForResult(i, PICK_FILE);
                    return true;
                } catch (Exception ex) {
                    fileCallback = null;
                    return false;
                }
            }
        });

        web.setDownloadListener(new android.webkit.DownloadListener() {
            @Override
            public void onDownloadStart(String u, String ua, String cd, String mime, long len) {
                if (u != null && u.startsWith("data:")) {
                    try {
                        String head = u.substring(0, u.indexOf(','));
                        String data = u.substring(u.indexOf(',') + 1);
                        String nm = "wazafni.xlsx";
                        if (cd != null && cd.contains("filename=")) {
                            nm = cd.substring(cd.indexOf("filename=") + 9).replace("\"", "").trim();
                        }
                        saveBlob(nm, mime, data, head.contains("base64"));
                        return;
                    } catch (Exception e) {
                        toast("استخدم «انسخ الجدول»");
                        return;
                    }
                }
                if (u != null && u.startsWith("blob:")) {
                    toast("استخدم «انسخ الجدول» لو الملف مانزلش");
                    return;
                }
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u)));
                } catch (Exception e) {
                    toast("مش قادر أفتح الملف");
                }
            }
        });

        swipe.addView(web, new ViewGroup.LayoutParams(-1, -1));
        swipe.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                web.reload();
            }
        });

        root.addView(swipe, new LinearLayout.LayoutParams(-1, 0, 1f));
        setContentView(root);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goBackOrClose();
            }
        });
        reload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                web.reload();
            }
        });
        browser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String u = web == null ? null : web.getUrl();
                if (u == null || u.length() == 0) u = url;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u)));
                } catch (Exception e) {
                    toast("مش قادر أفتح المتصفح");
                }
            }
        });
        if (toggle != null) {
            toggle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String cur = web.getUrl();
                    boolean offline = cur != null && cur.startsWith("file://");
                    web.loadUrl(offline ? onlineUrl : offlineUrl);
                }
            });
        }

        web.loadUrl(url);
    }

    private static final String PATCH_JS =
        "(function(){if(window.__abdoPatch)return;window.__abdoPatch=1;" +
        "var oc=URL.createObjectURL;var blobs={};" +
        "URL.createObjectURL=function(b){var u=oc.call(URL,b);try{blobs[u]=b;}catch(e){}return u;};" +
        "var ok=HTMLAnchorElement.prototype.click;" +
        "HTMLAnchorElement.prototype.click=function(){" +
        "try{var h=this.getAttribute('href')||'';var dl=this.getAttribute('download');" +
        "if(dl&&blobs[h]){var b=blobs[h];var fr=new FileReader();" +
        "fr.onload=function(){try{var s=String(fr.result);var i=s.indexOf(',');" +
        "AbdoSave.save(dl,b.type||'application/octet-stream',s.substring(i+1));}catch(e){}};" +
        "fr.readAsDataURL(b);return;} }catch(e){}" +
        "return ok.apply(this,arguments);};})();";

    public class Bridge {
        @JavascriptInterface
        public void save(final String name, final String mime, final String b64) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    saveBlob(name, mime, b64, true);
                }
            });
        }
    }

    public class InstinctBridge {
        @JavascriptInterface
        public boolean openExternal(String url, String targetPackage) {
            if (url == null || url.trim().length() == 0) {
                return false;
            }
            Uri uri;
            try {
                uri = Uri.parse(url.trim());
            } catch (Exception e) {
                return false;
            }
            String pkg = targetPackage == null ? "" : targetPackage.trim();
            if (pkg.length() > 0) {
                try {
                    Intent direct = new Intent(Intent.ACTION_VIEW, uri);
                    direct.setPackage(pkg);
                    direct.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(direct);
                    return true;
                } catch (Exception notInstalled) {
                    // preferred app is missing: fall back to a plain view below
                }
            }
            try {
                Intent plain = new Intent(Intent.ACTION_VIEW, uri);
                plain.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(plain);
                return true;
            } catch (Exception e) {
                return false;
            }
        }
    }

    private void saveBlob(String name, String mime, String b64, boolean base64) {
        try {
            byte[] data = base64 ? Base64.decode(b64, Base64.DEFAULT) : b64.getBytes("UTF-8");
            String safe = (name == null || name.trim().length() == 0) ? "wazafni.xlsx" : name.trim();
            String type = (mime == null || mime.length() == 0) ? "application/octet-stream" : mime;
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, safe);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, type);
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) { toast("مش قادر أحفظ الملف"); return; }
                OutputStream os = getContentResolver().openOutputStream(uri);
                os.write(data);
                os.close();
                toast("اتحفظ في التنزيلات: " + safe);
            } else {
                File dir = new File(getExternalFilesDir(null), "Download");
                if (!dir.exists()) dir.mkdirs();
                File f = new File(dir, safe);
                FileOutputStream fos = new FileOutputStream(f);
                fos.write(data);
                fos.close();
                toast("اتحفظ في: " + f.getAbsolutePath());
            }
        } catch (Exception e) {
            toast("مش قادر أحفظ الملف — استخدم «انسخ الجدول»");
        }
    }

    private TextView button(String label) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextColor(GREEN);
        t.setTextSize(13);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(10), dp(8), dp(10), dp(8));
        t.setClickable(true);
        return t;
    }

    private boolean handle(Uri u) {
        String scheme = u.getScheme() == null ? "" : u.getScheme().toLowerCase();
        String host = u.getHost() == null ? "" : u.getHost().toLowerCase();
        boolean whatsapp = host.equals("wa.me") || host.endsWith(".wa.me")
                || host.equals("api.whatsapp.com") || host.equals("chat.whatsapp.com")
                || host.equals("web.whatsapp.com") || scheme.equals("whatsapp");
        if (whatsapp) {
            if (!new InstinctBridge().openExternal(u.toString(), "com.whatsapp")) {
                toast("مش قادر أفتح واتساب");
            }
            return true;
        }
        if (scheme.equals("http") || scheme.equals("https")) {
            return false;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, u));
        } catch (Exception e) {
            toast("مش قادر أفتح اللينك");
        }
        return true;
    }

    private void goBackOrClose() {
        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            finish();
        }
    }

    @Override
    public void onBackPressed() {
        goBackOrClose();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == PICK_FILE) {
            if (fileCallback != null) {
                fileCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode, data));
                fileCallback = null;
            }
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void toast(String m) {
        Toast.makeText(this, m, Toast.LENGTH_SHORT).show();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }
}
