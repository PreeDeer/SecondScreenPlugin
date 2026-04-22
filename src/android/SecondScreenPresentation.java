package com.secondscreencordova.secondscreen;

import android.app.Presentation;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.Display;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class SecondScreenPresentation extends Presentation {

    private static final String TAG = "SecondScreenPresentation";
    private WebView webView;
    private boolean isPageReady = false;
    private String pendingMessage;

    public SecondScreenPresentation(Context context, Display display) {
        super(context, display);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(getContext());
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                isPageReady = true;

                if (pendingMessage != null) {
                    dispatchMessage(pendingMessage);
                    pendingMessage = null;
                }
            }
        });

        // 🔥 HTML ของ second screen
        webView.loadUrl(
                "file:///android_asset/www/assets/second-screen/index.html");

        Log.d(TAG, "Second screen HTML loaded");
    }

    /** รับ message จาก native แล้วส่งเข้า JS */
    public void sendMessage(String json) {

        if (webView == null)
            return;

        if (!isPageReady) {
            pendingMessage = json;
            return;
        }

        dispatchMessage(json);

        Log.d(TAG, "sendMessage to second screen: " + json);
    }

    private void dispatchMessage(String json) {

        String js = "window.onNativeMessage && window.onNativeMessage(" + json + ");";

        webView.post(() -> webView.evaluateJavascript(js, null));
    }

    public void dismissSafely() {
        try {
            if (webView != null) {
                webView.post(() -> {
                    try {
                        webView.stopLoading();
                        webView.loadUrl("about:blank");
                        webView.onPause();
                        webView.pauseTimers();
                        webView.clearHistory();
                    } catch (Exception e) {
                        Log.w(TAG, "Error while clearing second screen webview", e);
                    }
                });
            }
        } catch (Exception e) {
            Log.w(TAG, "dismissSafely webview cleanup failed", e);
        }

        try {
            dismiss();
        } catch (Exception e) {
            Log.w(TAG, "dismissSafely dismiss failed", e);
        }
    }
}
