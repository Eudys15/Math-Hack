package app.morphe.extension.mathhacker;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

public class MathHackerPopup {
    
    private static boolean popupMostrado = false;

    // Método universal para iniciar el ciclo de vida
    public static void init(final Context context) {
        try {
            if (context instanceof Application) {
                Application app = (Application) context;
                app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                    @Override
                    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}
                    @Override
                    public void onActivityStarted(Activity activity) {}
                    @Override
                    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
                    @Override
                    public void onActivityPaused(Activity activity) {}
                    @Override
                    public void onActivityStopped(Activity activity) {}
                    @Override
                    public void onActivityDestroyed(Activity activity) {}

                    @Override
                    public void onActivityResumed(Activity activity) {
                        // Se ejecuta cuando la app está visible en pantalla
                        if (!popupMostrado) {
                            popupMostrado = true;
                            showPopup(activity);
                        }
                    }
                });
            } else {
                // Respaldo por si el contexto no es Application
                showPopup(context);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void showPopup(final Context context) {
        try {
            if (context == null) return;

            SharedPreferences prefs = context.getSharedPreferences("math_hacker_prefs", Context.MODE_PRIVATE);
            if (!prefs.getBoolean("show_popup", true)) return;

            WebView webView = new WebView(context);
            webView.getSettings().setJavaScriptEnabled(true);

            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setView(webView);
            final AlertDialog dialog = builder.create();

            webView.addJavascriptInterface(new WebAppInterface(context, dialog), "Android");
            webView.loadUrl("file:///android_asset/popup.html");

            dialog.show();
        } catch (Exception e) {
            e.printStackTrace(); // Si falla, la app no se cierra
        }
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
            try { if (mDialog != null && mDialog.isShowing()) mDialog.dismiss(); } catch (Exception e) {}
        }

        @JavascriptInterface
        public void noMostrar() {
            try {
                mContext.getSharedPreferences("math_hacker_prefs", Context.MODE_PRIVATE)
                        .edit().putBoolean("show_popup", false).apply();
                ocultar();
            } catch (Exception e) {}
        }
    }
}
