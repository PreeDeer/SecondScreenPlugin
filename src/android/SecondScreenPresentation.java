package com.secondscreencordova.secondscreen;

import android.app.Presentation;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.Display;
import android.webkit.WebSettings;
import android.webkit.WebView;

public class SecondScreenPresentation extends Presentation {

    private static final String TAG = "SecondScreenPresentation";
    private WebView webView;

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

        // 🔥 HTML ของ second screen
        webView.loadUrl(
            "file:///android_asset/www/assets/second-screen/index.html"
        );

        Log.d(TAG, "Second screen HTML loaded");
    }

    /** รับ message จาก native แล้วส่งเข้า JS */
    public void sendMessage(String json) {

        String js =
            "window.onNativeMessage && window.onNativeMessage(" + json + ");";

        webView.post(() ->
            webView.evaluateJavascript(js, null)
        );

        Log.d(TAG, "sendMessage to second screen: " + json);
    }
}
