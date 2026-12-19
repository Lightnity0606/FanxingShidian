package com.lightnity.fanxingshidian;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.JavascriptInterface;
import android.content.Intent;
import android.net.Uri;
import android.util.Base64;
import android.widget.Toast;
import java.io.OutputStream;
import java.io.InputStream;
import java.io.IOException;
import androidx.webkit.WebViewAssetLoader;
import androidx.webkit.WebViewClientCompat;

public class MainActivity extends Activity {
    private static final int CREATE_JSON_FILE = 7421;
    private static final int OPEN_JSON_FILE = 7422;
    private String pendingJson = null;
    private WebView webView;

    public class AndroidImportBridge {
        @JavascriptInterface
        public void openJson() {
            runOnUiThread(() -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("application/json");
                    startActivityForResult(intent, OPEN_JSON_FILE);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "无法打开文件选择窗口", Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    public class AndroidSaveBridge {
        @JavascriptInterface
        public void saveJson(String filename, String base64Content) {
            runOnUiThread(() -> {
                try {
                    pendingJson = base64Content;
                    Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("application/json");
                    intent.putExtra(Intent.EXTRA_TITLE, filename);
                    startActivityForResult(intent, CREATE_JSON_FILE);
                } catch (Exception e) {
                    pendingJson = null;
                    Toast.makeText(MainActivity.this, "无法打开文件保存窗口", Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(android.graphics.Color.rgb(6, 19, 47));
        getWindow().setNavigationBarColor(android.graphics.Color.rgb(4, 13, 34));
        getWindow().getDecorView().setSystemUiVisibility(0);

        webView = new WebView(this);
        webView.setBackgroundColor(android.graphics.Color.rgb(6, 19, 47));
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        webView.setVerticalScrollBarEnabled(false);
        webView.setHorizontalScrollBarEnabled(false);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMediaPlaybackRequiresUserGesture(true);
        webView.addJavascriptInterface(new AndroidSaveBridge(), "AndroidSave");
        webView.addJavascriptInterface(new AndroidImportBridge(), "AndroidImportBridge");

        WebViewAssetLoader assetLoader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        webView.setWebViewClient(new WebViewClientCompat() {
            @Override
            public android.webkit.WebResourceResponse shouldInterceptRequest(
                    WebView view, android.webkit.WebResourceRequest request) {
                return assetLoader.shouldInterceptRequest(request.getUrl());
            }
        });

        setContentView(webView);
        webView.loadUrl("https://appassets.androidplatform.net/assets/index.html");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == OPEN_JSON_FILE) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                try (InputStream in = getContentResolver().openInputStream(data.getData())) {
                    if (in == null) throw new IOException("No input stream");
                    java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
                    byte[] chunk = new byte[8192]; int count;
                    while ((count = in.read(chunk)) != -1) buffer.write(chunk, 0, count);
                    String base64 = Base64.encodeToString(buffer.toByteArray(), Base64.NO_WRAP);
                    webView.evaluateJavascript("window.handleImportedJson('" + base64 + "')", null);
                } catch (Exception e) { Toast.makeText(this, "读取文件失败，请检查文件格式", Toast.LENGTH_LONG).show(); }
            }
            return;
        }
        if (requestCode != CREATE_JSON_FILE) return;
        if (resultCode == RESULT_OK && data != null && data.getData() != null && pendingJson != null) {
            Uri uri = data.getData();
            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                if (out == null) throw new IOException("No output stream");
                byte[] bytes = Base64.decode(pendingJson, Base64.DEFAULT);
                out.write(bytes);
                out.flush();
                Toast.makeText(this, "诗歌备份已保存", Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "保存失败，请重新尝试", Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, "已取消保存", Toast.LENGTH_SHORT).show();
        }
        pendingJson = null;
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
