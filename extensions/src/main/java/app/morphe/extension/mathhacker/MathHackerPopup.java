package app.morphe.extension.mathhacker;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

public class MathHackerPopup {
    public static void showPopup(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("math_hacker_prefs", Context.MODE_PRIVATE);
        if (!prefs.getBoolean("show_popup", true)) return;

        WebView webView = new WebView(context);
        webView.getSettings().setJavaScriptEnabled(true);

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setView(webView);
        AlertDialog dialog = builder.create();

        webView.addJavascriptInterface(new WebAppInterface(context, dialog), "Android");
        webView.loadUrl("file:///android_asset/popup.html");

        dialog.show();
    }

    public static class WebAppInterface {
        Context mContext;
        AlertDialog mDialog;

        WebAppInterface(Context c, AlertDialog d) {
            mContext = c;
            mDialog = d;
        }

        @JavascriptInterface
        public void ocultar() {
            mDialog.dismiss();
        }

        @JavascriptInterface
        public void noMostrar() {
            mContext.getSharedPreferences("math_hacker_prefs", Context.MODE_PRIVATE).edit().putBoolean("show_popup", false).apply();
            mDialog.dismiss();
        }
    }
}
