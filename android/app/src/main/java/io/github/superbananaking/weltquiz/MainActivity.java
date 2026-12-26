package io.github.superbananaking.weltquiz;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * Das Weltkarten-Quiz als App: alle Dateien liegen in der APK (assets), es braucht kein Internet.
 * Spielstände und Rekorde speichert die Seite im lokalen Speicher der WebView.
 */
public class MainActivity extends Activity {
    private static final String START = "file:///android_asset/index.html";
    private WebView web;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setTextZoom(100);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri url = request.getUrl();
                if ("file".equals(url.getScheme())) return false;
                // Externe Links (z. B. Lizenzen) im Browser öffnen
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, url));
                } catch (Exception ignored) {
                }
                return true;
            }
        });
        setContentView(web);
        web.loadUrl(START + quizOf(getIntent()));
    }

    /** Aus einem Widget-Link wie .../weltkarten-quiz/#q-find-as den Teil "#q-find-as" holen. */
    private static String quizOf(Intent intent) {
        Uri data = intent == null ? null : intent.getData();
        String fragment = data == null ? null : data.getFragment();
        return fragment != null && fragment.matches("q-[A-Za-z]+-[a-z]+") ? "#" + fragment : "";
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        String quiz = quizOf(intent);
        if (!quiz.isEmpty()) web.evaluateJavascript("location.hash='" + quiz + "'", null);
    }

    @Override
    public void onBackPressed() {
        // Die Seite entscheidet: aus dem Quiz zurück zur Startseite, auf der Startseite die App schließen.
        web.evaluateJavascript("window.appBack?window.appBack():false", value -> {
            if (!"true".equals(value)) finish();
        });
    }

    @Override
    protected void onDestroy() {
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
