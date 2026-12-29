package dev.ncarvis.dynamicportbridge;

import android.app.Notification;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class BridgeNotificationListener extends NotificationListenerService {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static WindowManager windowManager;
    private static View pill;
    private static Runnable dismiss;
    private static String currentKey;

    @Override public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null || sbn.getNotification() == null || !shouldBridge(sbn)) return;
        Notification n = sbn.getNotification();
        CharSequence title = n.extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence text = n.extras.getCharSequence(Notification.EXTRA_BIG_TEXT);
        if (text == null) text = n.extras.getCharSequence(Notification.EXTRA_TEXT);
        final String a = title == null ? appName(sbn.getPackageName()) : title.toString();
        final String b = text == null ? "New notification" : text.toString();
        final String key = sbn.getKey();
        final PendingOpen open = new PendingOpen(n.contentIntent == null ? null : n.contentIntent);
        MAIN.post(() -> show(getApplicationContext(), a, b, key, open));
    }

    @Override public void onNotificationRemoved(StatusBarNotification sbn) {
        if (sbn != null) MAIN.post(() -> { if (sbn.getKey().equals(currentKey)) removePill(); });
    }

    private boolean shouldBridge(StatusBarNotification s) {
        Notification n = s.getNotification();
        String pkg = s.getPackageName();
        if (pkg == null || pkg.equals(getPackageName())) return false;
        if (s.isOngoing() || (n.flags & Notification.FLAG_GROUP_SUMMARY) != 0) return false;
        if (n.category != null && (Notification.CATEGORY_CALL.equals(n.category) || Notification.CATEGORY_NAVIGATION.equals(n.category) || Notification.CATEGORY_TRANSPORT.equals(n.category) || Notification.CATEGORY_SERVICE.equals(n.category))) return false;
        String p = pkg.toLowerCase();
        if (p.startsWith("com.transsion.") || p.equals("com.android.systemui") || p.equals("com.android.phone") || p.equals("com.android.server.telecom") || p.equals("com.google.android.dialer")) return false;
        return n.priority >= Notification.PRIORITY_DEFAULT || n.category != null;
    }

    private String appName(String pkg) {
        try { return getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg, 0)).toString(); }
        catch (Exception e) { return pkg; }
    }

    public static void showPreview(Context c, String title, String text) {
        MAIN.post(() -> show(c.getApplicationContext(), title, text, "preview", new PendingOpen(null)));
    }
    public static void hidePreview(Context c) { MAIN.post(BridgeNotificationListener::removePill); }

    private static void show(Context c, String title, String text, String key, PendingOpen open) {
        if (!Settings.canDrawOverlays(c)) return;
        try {
            if (windowManager == null) windowManager = (WindowManager)c.getSystemService(WINDOW_SERVICE);
            removePill();
            LinearLayout box = new LinearLayout(c); box.setOrientation(LinearLayout.VERTICAL);
            box.setGravity(Gravity.CENTER_VERTICAL); box.setPadding(dp(c, 20), dp(c, 11), dp(c, 20), dp(c, 11));
            box.setBackgroundColor(Color.rgb(18, 20, 27));
            box.setElevation(dp(c, 12));
            TextView t = new TextView(c); t.setText(title); t.setTextColor(Color.WHITE); t.setTextSize(13); t.setTypeface(null, Typeface.BOLD); t.setMaxLines(1);
            TextView m = new TextView(c); m.setText(text); m.setTextColor(Color.LTGRAY); m.setTextSize(12); m.setMaxLines(2);
            box.addView(t); box.addView(m);
            box.setOnClickListener(v -> { if (open.intent != null) try { open.intent.send(); } catch (Exception ignored) {} removePill(); });
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT);
            lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL; lp.y = dp(c, 8);
            lp.width = Math.min(c.getResources().getDisplayMetrics().widthPixels - dp(c, 32), dp(c, 360));
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            lp.setTitle("Dynamic Port Bridge");
            windowManager.addView(box, lp); pill = box; currentKey = key;
            dismiss = BridgeNotificationListener::removePill; MAIN.postDelayed(dismiss, 5500);
        } catch (Exception ignored) { removePill(); }
    }

    private static int dp(Context c, int v) { return (int)(v * c.getResources().getDisplayMetrics().density + 0.5f); }
    private static void removePill() {
        if (dismiss != null) MAIN.removeCallbacks(dismiss);
        if (pill != null && windowManager != null) try { windowManager.removeView(pill); } catch (Exception ignored) {}
        pill = null; currentKey = null; dismiss = null;
    }
    private static class PendingOpen { final android.app.PendingIntent intent; PendingOpen(android.app.PendingIntent i) { intent = i; } }
}
