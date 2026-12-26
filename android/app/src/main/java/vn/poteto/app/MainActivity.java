package vn.poteto.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.core.content.FileProvider;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.webkit.WebViewAssetLoader;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends Activity {
    // Không đổi địa chỉ này: đổi là mất dữ liệu trong localStorage.
    private static final String HOST = "appassets.androidplatform.net";
    private static final String REPO = "Luongpham789/anrie-app";
    private static final int SAVE = 1, PICK = 2;

    private WebView web;
    private ValueCallback<Uri[]> picker;
    private String saveName, saveText;
    private int declined;
    private boolean busy;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#fffbeb"));
        root.addView(web);
        setContentView(root);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowCompat.getInsetsController(getWindow(), root).setAppearanceLightStatusBars(true);
        WindowCompat.getInsetsController(getWindow(), root).setAppearanceLightNavigationBars(true);
        ViewCompat.setOnApplyWindowInsetsListener(root, (View v, WindowInsetsCompat insets) -> {
            androidx.core.graphics.Insets i = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(i.left, i.top, i.right, i.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);

        WebViewAssetLoader assets = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this)).build();
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                return assets.shouldInterceptRequest(r.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                if (HOST.equals(r.getUrl().getHost())) return false;
                open(new Intent(Intent.ACTION_VIEW, r.getUrl()));
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (picker != null) picker.onReceiveValue(null);
                picker = cb;
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT)
                        .addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
                if (!open(i, PICK)) {
                    picker = null;
                    return false;
                }
                return true;
            }
        });
        web.addJavascriptInterface(new Bridge(), "PotetoNative");
        web.loadUrl("https://" + HOST + "/assets/index.html");
    }

    private void open(Intent i) {
        try {
            startActivity(i);
        } catch (Exception e) {
            toast("Máy không có ứng dụng để mở");
        }
    }

    private boolean open(Intent i, int code) {
        try {
            startActivityForResult(i, code);
            return true;
        } catch (Exception e) {
            toast("Máy không có ứng dụng chọn tệp");
            return false;
        }
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onActivityResult(int code, int result, Intent data) {
        Uri uri = result == RESULT_OK && data != null ? data.getData() : null;
        if (code == PICK && picker != null) {
            picker.onReceiveValue(uri == null ? null : new Uri[]{uri});
            picker = null;
        }
        if (code == SAVE && uri != null) {
            try (OutputStream out = getContentResolver().openOutputStream(uri, "wt")) {
                out.write(saveText.getBytes(StandardCharsets.UTF_8));
                web.evaluateJavascript("nativeSaved(" + JSONObject.quote(saveName) + ")", null);
            } catch (Exception e) {
                toast("Chưa lưu được tệp");
            }
        }
    }

    private class Bridge {
        @JavascriptInterface
        public void save(String name, String text) {
            runOnUiThread(() -> {
                saveName = name;
                saveText = text;
                open(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                        .setType(name.endsWith(".csv") ? "text/csv" : "application/json")
                        .putExtra(Intent.EXTRA_TITLE, name), SAVE);
            });
        }

        @JavascriptInterface
        public void checkUpdate(boolean asked) {
            runOnUiThread(() -> check(asked));
        }
    }

    private int installed() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
        } catch (Exception e) {
            return 0;
        }
    }

    private static int latest() throws Exception {
        Pattern tag = Pattern.compile("android-v(\\d+)");
        try {
            HttpURLConnection c = connect("https://api.github.com/repos/" + REPO + "/releases/latest");
            try (InputStream in = c.getInputStream()) {
                java.io.ByteArrayOutputStream b = new java.io.ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                for (int n; (n = in.read(buf)) > 0; ) b.write(buf, 0, n);
                Matcher m = tag.matcher(new JSONObject(b.toString("UTF-8")).getString("tag_name"));
                if (m.matches()) return Integer.parseInt(m.group(1));
            }
        } catch (Exception ignored) {
            // API bị giới hạn lượt: thử đường chuyển hướng của trang releases.
        }
        HttpURLConnection c = connect("https://github.com/" + REPO + "/releases/latest");
        c.setInstanceFollowRedirects(false);
        Matcher m = tag.matcher(String.valueOf(c.getHeaderField("Location")));
        if (m.find()) return Integer.parseInt(m.group(1));
        throw new Exception("no release");
    }

    private static HttpURLConnection connect(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        c.setRequestProperty("User-Agent", "poteto");
        return c;
    }

    private void check(boolean asked) {
        if (busy) return;
        busy = true;
        new Thread(() -> {
            int v = 0;
            try {
                v = latest();
            } catch (Exception ignored) {
            }
            final int found = v;
            runOnUiThread(() -> {
                busy = false;
                if (isFinishing()) return;
                if (found == 0) {
                    if (asked) toast("Chưa kiểm tra được, xem lại mạng");
                } else if (found <= installed()) {
                    if (asked) toast("Đang là bản mới nhất");
                } else if (asked || found != declined) {
                    declined = found;
                    new AlertDialog.Builder(this).setTitle("Có bản mới " + found)
                            .setMessage("Tải về và cài đè. Số liệu giữ nguyên.")
                            .setPositiveButton("Tải và cài", (d, w) -> download(found))
                            .setNegativeButton("Để sau", null).show();
                }
            });
        }).start();
    }

    private void download(int v) {
        if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            toast("Bật \"Cho phép từ nguồn này\", quay lại rồi bấm Kiểm tra bản mới");
            open(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + getPackageName())));
            return;
        }
        busy = true;
        toast("Đang tải bản " + v + "…");
        new Thread(() -> {
            File dir = new File(getCacheDir(), "update");
            dir.mkdirs();
            File apk = new File(dir, "poteto.apk");
            boolean ok = false;
            try {
                HttpURLConnection c = connect("https://github.com/" + REPO
                        + "/releases/download/android-v" + v + "/poteto.apk");
                try (InputStream in = c.getInputStream(); OutputStream out = new FileOutputStream(apk)) {
                    byte[] buf = new byte[32768];
                    for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
                }
                ok = c.getResponseCode() == 200;
            } catch (Exception ignored) {
            }
            final boolean done = ok;
            runOnUiThread(() -> {
                busy = false;
                if (!done) {
                    toast("Tải chưa được, thử lại sau");
                    return;
                }
                Uri uri = FileProvider.getUriForFile(this, "vn.poteto.app.files", apk);
                open(new Intent(Intent.ACTION_VIEW)
                        .setDataAndType(uri, "application/vnd.android.package-archive")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
            });
        }).start();
    }
}
