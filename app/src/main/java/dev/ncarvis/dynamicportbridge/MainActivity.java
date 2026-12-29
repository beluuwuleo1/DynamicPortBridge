package dev.ncarvis.dynamicportbridge;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(28), dp(24), dp(24));
        root.setBackgroundColor(Color.rgb(12, 15, 22));

        TextView title = new TextView(this);
        title.setText("Dynamic Port Bridge"); title.setTextSize(26); title.setTextColor(Color.WHITE);
        root.addView(title);
        TextView sub = new TextView(this);
        sub.setText("A companion pill for notifications your TECNO Dynamic Port may not show.");
        sub.setTextSize(14); sub.setTextColor(Color.LTGRAY); sub.setPadding(0, dp(8), 0, dp(20));
        root.addView(sub);

        Button nls = button("1 · Grant notification access");
        nls.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
        root.addView(nls);
        Button overlay = button("2 · Allow display over other apps");
        overlay.setOnClickListener(v -> {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
            startActivity(i);
        });
        root.addView(overlay);
        Button test = button("Show test pill");
        test.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
                return;
            }
            BridgeNotificationListener.showPreview(this, "Dynamic Port Bridge", "Your companion pill is working");
        });
        root.addView(test);
        Button hide = button("Hide pill");
        hide.setOnClickListener(v -> BridgeNotificationListener.hidePreview(this));
        root.addView(hide);

        status = new TextView(this); status.setTextColor(Color.rgb(180, 210, 255)); status.setTextSize(13);
        status.setPadding(0, dp(20), 0, 0); root.addView(status);
        TextView note = new TextView(this);
        note.setText("Privacy: notification text is processed on this device only. The app does not send notifications to a server. Calls, media, ongoing system events, and TECNO system packages are filtered to reduce duplicates. This is a separate overlay, not an extension of TECNO's original Dynamic Port.");
        note.setTextColor(Color.LTGRAY); note.setTextSize(12); note.setPadding(0, dp(16), 0, 0); root.addView(note);
        setContentView(root);
    }

    private Button button(String text) {
        Button b = new Button(this); b.setText(text); b.setAllCaps(false);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.bottomMargin = dp(10); b.setLayoutParams(p); return b;
    }

    @Override protected void onResume() {
        super.onResume();
        if (status != null) {
            boolean nls = false;
            String enabled = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
            if (enabled != null) nls = enabled.contains(getPackageName());
            status.setText("Notification access: " + (nls ? "Allowed" : "Not enabled") + "\nOverlay access: " + (Settings.canDrawOverlays(this) ? "Allowed" : "Not enabled"));
        }
    }
}
