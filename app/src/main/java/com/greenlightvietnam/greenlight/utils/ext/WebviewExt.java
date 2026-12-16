package com.greenlightvietnam.greenlight.utils.ext;

import android.annotation.SuppressLint;
import android.webkit.WebView;

public final class WebviewExt {
    private static final String STYLES = "<style>*{color: #475569; font-size: 14px; font-family: '-apple-system',"
            + " sans-serif; line-height: 1.5 !important; color: #475569 !important; }"
            + " p { font-family: '-apple-system', sans-serif; font-size: 14px; line-height: 1.5 !important;"
            + " color: #475569; } img{ max-width: 100%; height: auto; margin:0 auto; }</style>";

    private WebviewExt() {
    }

    @SuppressLint("SetJavaScriptEnabled")
    public static void setContentHtml(WebView view, String content) {
        view.getSettings().setJavaScriptEnabled(true);
        view.loadDataWithBaseURL(null, "<html><head></head><body>" + STYLES + "<p>" + content
                + "</p></body></html>", "text/html", "UTF-8", null);
    }
}
