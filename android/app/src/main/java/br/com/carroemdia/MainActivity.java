package br.com.carroemdia;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.webkit.DownloadListener;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private WebView web;
    private ValueCallback<Uri[]> filePicker;
    private static final int PICK = 1;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowFileAccessFromFileURLs(false);
        s.setAllowUniversalAccessFromFileURLs(false);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if ("http".equals(u.getScheme()) || "https".equals(u.getScheme())) {
                    startActivity(new Intent(Intent.ACTION_VIEW, u));
                    return true;
                }
                return false;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (filePicker != null) filePicker.onReceiveValue(null);
                filePicker = cb;
                try { startActivityForResult(p.createIntent(), PICK); } catch (Exception e) { filePicker = null; return false; }
                return true;
            }
        });
        web.setDownloadListener(new DownloadListener() {
            @Override public void onDownloadStart(String url, String ua, String cd, String mime, long len) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            }
        });
        web.addJavascriptInterface(new Object() {
            @android.webkit.JavascriptInterface public void compartilhar(String json) {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain");
                i.putExtra(Intent.EXTRA_SUBJECT, "Backup Meu Carro em Dia");
                i.putExtra(Intent.EXTRA_TEXT, json);
                startActivity(Intent.createChooser(i, "Salvar backup"));
            }
            @android.webkit.JavascriptInterface public void pedirPermissao() {
                runOnUiThread(() -> {
                    if (Build.VERSION.SDK_INT >= 33)
                        requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
                });
            }
            /** quando = epoch em ms; cancela se quando <= 0. */
            @android.webkit.JavascriptInterface public void agendar(double quando, String titulo, String texto) {
                Context c = getApplicationContext();
                if (quando <= 0) { AvisoReceiver.cancelar(c); return; }
                SharedPreferences p = c.getSharedPreferences(AvisoReceiver.PREFS, Context.MODE_PRIVATE);
                p.edit().putLong("quando", (long) quando).putString("titulo", titulo).putString("texto", texto).apply();
                AvisoReceiver.agendar(c, (long) quando);
            }
            @android.webkit.JavascriptInterface public void avisarAgora(String titulo, String texto) {
                AvisoReceiver.mostrar(getApplicationContext(), titulo, texto);
            }
        }, "CarroAndroid");
        web.loadUrl("file:///android_asset/index.html");
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        if (req == PICK && filePicker != null) {
            filePicker.onReceiveValue(res == RESULT_OK && data != null && data.getData() != null
                ? new Uri[]{data.getData()} : null);
            filePicker = null;
        }
    }

    @Override public void onBackPressed() {
        web.evaluateJavascript("(window.__voltar && window.__voltar()) === true", value -> {
            if (!"true".equals(value)) MainActivity.super.onBackPressed();
        });
    }
}
