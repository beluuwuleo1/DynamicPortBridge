package dev.ncarvis.dynamicportbridge;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

public class BridgeNotificationListener extends NotificationListenerService {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static WindowManager windowManager;
    private static View pill;
    private static Runnable collapseTask;
    private static Runnable dismissTask;
    private static String currentKey;
    private static boolean expanded;
    private static Context appContext;
    private static PendingIntent currentIntent;
    private static String currentTitle;
    private static String currentText;
    private static Drawable currentIcon;

    private static final int COMPACT_WIDTH = 188;
    private static final int COMPACT_HEIGHT = 42;
    private static final int EXPANDED_WIDTH = 336;
    private static final int EXPANDED_HEIGHT = 66;

    @Override public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null || sbn.getNotification() == null || !shouldBridge(sbn)) return;
        Notification n = sbn.getNotification();
        CharSequence title = n.extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence text = n.extras.getCharSequence(Notification.EXTRA_BIG_TEXT);
        if (text == null) text = n.extras.getCharSequence(Notification.EXTRA_TEXT);
        final String app = appName(sbn.getPackageName());
        final String a = title == null ? app : title.toString();
        final String b = text == null ? "New notification" : text.toString();
        final String key = sbn.getKey();
        final PendingIntent open = n.contentIntent;
        Drawable icon = null;
        try { icon = getPackageManager().getApplicationIcon(sbn.getPackageName()); } catch (Exception ignored) {}
        final Drawable appIcon = icon;
        MAIN.post(() -> show(getApplicationContext(), a, b, key, open, appIcon));
    }

    @Override public void onNotificationRemoved(StatusBarNotification sbn) {
        if (sbn != null) MAIN.post(() -> {
            if (sbn.getKey().equals(currentKey)) scheduleDismiss(900);
        });
    }

    private boolean shouldBridge(StatusBarNotification s) {
        Notification n = s.getNotification();
        String pkg = s.getPackageName();
        if (pkg == null || pkg.equals(getPackageName())) return false;
        if (s.isOngoing() || (n.flags & Notification.FLAG_GROUP_SUMMARY) != 0) return false;
        if (n.category != null && (Notification.CATEGORY_CALL.equals(n.category)
                || Notification.CATEGORY_NAVIGATION.equals(n.category)
                || Notification.CATEGORY_TRANSPORT.equals(n.category)
                || Notification.CATEGORY_SERVICE.equals(n.category))) return false;
        String p = pkg.toLowerCase();
        if (p.startsWith("com.transsion.") || p.equals("com.android.systemui")
                || p.equals("com.android.phone") || p.equals("com.android.server.telecom")
                || p.equals("com.google.android.dialer")) return false;
        return n.priority >= Notification.PRIORITY_DEFAULT || n.category != null;
    }

    private String appName(String pkg) {
        try { return getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg, 0)).toString(); }
        catch (Exception e) { return pkg; }
    }

    public static void showPreview(Context c, String title, String text) {
        MAIN.post(() -> show(c.getApplicationContext(), title, text, "preview", null, null));
    }

    public static void hidePreview(Context c) {
        MAIN.post(BridgeNotificationListener::removePill);
    }

    private static int dp(Context c, float value) {
        return (int) (value * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    private static void show(Context c, String title, String text, String key, PendingIntent intent, Drawable icon) {
        if (!Settings.canDrawOverlays(c)) return;
        try {
            appContext = c;
            if (windowManager == null) windowManager = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);
            removePill();

            currentKey = key;
            currentIntent = intent;
            currentTitle = clean(title);
            currentText = clean(text);
            currentIcon = icon;

            LinearLayout capsule = new LinearLayout(c);
            capsule.setOrientation(LinearLayout.HORIZONTAL);
            capsule.setGravity(Gravity.CENTER_VERTICAL);
            capsule.setPadding(dp(c, 12), 0, dp(c, 12), 0);
            capsule.setBackground(pillBackground(c));
            capsule.setElevation(dp(c, 12));
            capsule.setClipToOutline(true);

            ImageView app = new ImageView(c);
            if (icon != null) app.setImageDrawable(icon);
            else app.setImageResource(android.R.drawable.ic_dialog_info);
            app.setScaleType(ImageView.ScaleType.FIT_CENTER);
            capsule.addView(app, new LinearLayout.LayoutParams(dp(c, 22), dp(c, 22)));

            LinearLayout left = new LinearLayout(c);
            left.setOrientation(LinearLayout.VERTICAL);
            left.setGravity(Gravity.CENTER_VERTICAL);
            TextView titleView = label(c, currentTitle, 12, Color.WHITE, true);
            titleView.setMaxLines(1);
            titleView.setSingleLine(true);
            left.addView(titleView);
            LinearLayout.LayoutParams leftParams = new LinearLayout.LayoutParams(0, -1, 1f);
            leftParams.leftMargin = dp(c, 8);
            capsule.addView(left, leftParams);

            View cameraGap = new View(c);
            capsule.addView(cameraGap, new LinearLayout.LayoutParams(dp(c, 42), 1));

            LinearLayout right = new LinearLayout(c);
            right.setOrientation(LinearLayout.VERTICAL);
            right.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
            TextView messageView = label(c, currentText, 11, Color.rgb(205, 210, 220), false);
            messageView.setGravity(Gravity.END);
            messageView.setMaxLines(2);
            right.addView(messageView);
            capsule.addView(right, new LinearLayout.LayoutParams(0, -1, 1f));

            capsule.setOnClickListener(v -> {
                if (!expanded) expandPill();
                else {
                    if (currentIntent != null) try { currentIntent.send(); } catch (Exception ignored) {}
                    removePill();
                }
            });

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                    dp(c, COMPACT_WIDTH), dp(c, COMPACT_HEIGHT),
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT);
            lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            lp.x = 0;
            lp.y = 0;
            lp.setTitle("Dynamic Port Bridge");
            if (Build.VERSION.SDK_INT >= 28) {
                lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            }

            windowManager.addView(capsule, lp);
            pill = capsule;
            expanded = false;
            capsule.setScaleX(0.82f);
            capsule.setScaleY(0.82f);
            capsule.setAlpha(0f);
            capsule.animate().alpha(1f).scaleX(1f).scaleY(1f)
                    .setDuration(260).setInterpolator(new OvershootInterpolator(0.7f)).start();

            MAIN.postDelayed(BridgeNotificationListener::expandPill, 220);
            scheduleCollapse(3400);
            scheduleDismiss(8200);
        } catch (Exception ignored) {
            removePill();
        }
    }

    private static Drawable pillBackground(Context c) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(Color.rgb(3, 4, 7));
        d.setCornerRadius(dp(c, 50));
        d.setStroke(dp(c, 1), Color.rgb(36, 39, 47));
        return d;
    }

    private static TextView label(Context c, String value, float size, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        t.setIncludeFontPadding(false);
        return t;
    }

    private static String clean(String value) {
        if (value == null || value.trim().isEmpty()) return "Notification";
        return value.replace('\n', ' ').trim();
    }

    private static void scheduleCollapse(long delay) {
        if (collapseTask != null) MAIN.removeCallbacks(collapseTask);
        collapseTask = BridgeNotificationListener::collapsePill;
        MAIN.postDelayed(collapseTask, delay);
    }

    private static void scheduleDismiss(long delay) {
        if (dismissTask != null) MAIN.removeCallbacks(dismissTask);
        dismissTask = BridgeNotificationListener::removePill;
        MAIN.postDelayed(dismissTask, delay);
    }

    private static void expandPill() {
        if (pill == null || expanded || appContext == null) return;
        expanded = true;
        animateSize(EXPANDED_WIDTH, EXPANDED_HEIGHT, true);
        scheduleDismiss(8500);
    }

    private static void collapsePill() {
        if (pill == null || !expanded) return;
        expanded = false;
        animateSize(COMPACT_WIDTH, COMPACT_HEIGHT, false);
    }

    private static void animateSize(int widthDp, int heightDp, boolean spring) {
        if (pill == null || appContext == null || windowManager == null) return;
        final View target = pill;
        final WindowManager.LayoutParams lp = (WindowManager.LayoutParams) target.getLayoutParams();
        final int startW = lp.width;
        final int startH = lp.height;
        final int endW = dp(appContext, widthDp);
        final int endH = dp(appContext, heightDp);
        android.animation.ValueAnimator animator = android.animation.ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(spring ? 420 : 300);
        animator.setInterpolator(spring ? new OvershootInterpolator(0.65f) : new DecelerateInterpolator());
        animator.addUpdateListener(a -> {
            if (pill != target) return;
            float f = (float) a.getAnimatedValue();
            lp.width = startW + Math.round((endW - startW) * f);
            lp.height = startH + Math.round((endH - startH) * f);
            try { windowManager.updateViewLayout(target, lp); } catch (Exception ignored) {}
        });
        animator.start();
        SpringAnimation scale = new SpringAnimation(target, DynamicAnimation.SCALE_X, 1f);
        scale.setSpring(new SpringForce(1f).setDampingRatio(0.78f).setStiffness(520f));
        scale.start();
    }

    private static void removePill() {
        if (collapseTask != null) MAIN.removeCallbacks(collapseTask);
        if (dismissTask != null) MAIN.removeCallbacks(dismissTask);
        collapseTask = null;
        dismissTask = null;
        if (pill != null && windowManager != null) {
            View old = pill;
            pill = null;
            old.animate().alpha(0f).scaleX(0.86f).scaleY(0.86f).setDuration(150)
                    .withEndAction(() -> {
                        try { if (windowManager != null) windowManager.removeView(old); } catch (Exception ignored) {}
                    }).start();
        }
        currentKey = null;
        currentIntent = null;
        expanded = false;
    }
}
