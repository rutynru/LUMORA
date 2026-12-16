package com.lumora.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.net.URI;

public class MainActivity extends Activity {
    private WebView view;

    public class LumoraBridge {
        @JavascriptInterface
        public void playVideo(String rawUrl, String title) {
            runOnUiThread(() -> {
                try {
                    URI uri = new URI(rawUrl == null ? "" : rawUrl.trim());
                    String scheme = uri.getScheme();
                    if (scheme == null || !scheme.equalsIgnoreCase("https") ||
                        uri.getHost() == null || uri.getUserInfo() != null) {
                        Toast.makeText(MainActivity.this,
                            "Нужна прямая HTTPS-ссылка на видео от разрешённого источника",
                            Toast.LENGTH_LONG).show();
                        return;
                    }
                    Intent intent = new Intent(MainActivity.this, PlayerActivity.class);
                    intent.putExtra("url", uri.toString());
                    intent.putExtra("title", title == null ? "LUMORA" : title);
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Некорректная ссылка", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        view = new WebView(this);
        WebSettings settings = view.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        view.addJavascriptInterface(new LumoraBridge(), "Lumora");
        view.setWebChromeClient(new WebChromeClient());
        view.setWebViewClient(new WebViewClient());
        view.setBackgroundColor(0xFF080808);
        setContentView(view);
        view.loadUrl("file:///android_asset/index.html");
    }

    @Override public void onBackPressed() {
        if (view != null && view.canGoBack()) view.goBack();
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        if (view != null) { view.removeJavascriptInterface("Lumora"); view.destroy(); }
        super.onDestroy();
    }
}
