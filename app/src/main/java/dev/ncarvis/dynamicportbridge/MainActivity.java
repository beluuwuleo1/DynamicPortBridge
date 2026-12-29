package dev.ncarvis.dynamicportbridge;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.google.android.material.color.DynamicColors;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.color.MaterialColors;

public class MainActivity extends Activity {
    private TextView notificationState;
    private TextView overlayState;
    private MaterialCardView heroCard;

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private int color(int attr) {
        return MaterialColors.getColor(this, attr, getColor(android.R.color.black));
    }

    @Override
    protected void onCreate(Bundle state) {
        DynamicColors.applyToActivityIfAvailable(this);
        super.onCreate(state);

        int surface = color(com.google.android.material.R.attr.colorSurface);
        int onSurface = color(com.google.android.material.R.attr.colorOnSurface);
        int onSurfaceVariant = color(com.google.android.material.R.attr.colorOnSurfaceVariant);
        int primary = color(com.google.android.material.R.attr.colorPrimary);
        int primaryContainer = color(com.google.android.material.R.attr.colorPrimaryContainer);
        int onPrimaryContainer = color(com.google.android.material.R.attr.colorOnPrimaryContainer);
        int secondaryContainer = color(com.google.android.material.R.attr.colorSecondaryContainer);
        int onSecondaryContainer = color(com.google.android.material.R.attr.colorOnSecondaryContainer);
        int surfaceVariant = color(com.google.android.material.R.attr.colorSurfaceVariant);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(surface);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(22), dp(22), dp(30));
        scroll.addView(root);

        LinearLayout brandRow = new LinearLayout(this);
        brandRow.setGravity(Gravity.CENTER_VERTICAL);
        brandRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView mark = new TextView(this);
        mark.setText("✦");
        mark.setTextSize(22);
        mark.setTextColor(primary);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(roundDrawable(primaryContainer, dp(16)));
        LinearLayout.LayoutParams markParams = new LinearLayout.LayoutParams(dp(48), dp(48));
        brandRow.addView(mark, markParams);

        TextView brand = text("DYNAMIC PORT BRIDGE", 12, onSurfaceVariant, true);
        brand.setLetterSpacing(0.12f);
        LinearLayout.LayoutParams brandParams = new LinearLayout.LayoutParams(-2, -2);
        brandParams.leftMargin = dp(12);
        brandRow.addView(brand, brandParams);
        root.addView(brandRow);

        TextView heading = text("Your notifications.\nA little more alive.", 32, onSurface, true);
        heading.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams headingParams = new LinearLayout.LayoutParams(-1, -2);
        headingParams.topMargin = dp(28);
        root.addView(heading, headingParams);

        TextView intro = text("A companion pill for the moments your TECNO Dynamic Port may not show.", 15, onSurfaceVariant, false);
        intro.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams introParams = new LinearLayout.LayoutParams(-1, -2);
        introParams.topMargin = dp(10);
        introParams.bottomMargin = dp(22);
        root.addView(intro, introParams);

        heroCard = card(primaryContainer, dp(28));
        LinearLayout hero = column(dp(20));
        heroCard.addView(hero);
        TextView heroEyebrow = text("YOUR BRIDGE", 11, onPrimaryContainer, true);
        heroEyebrow.setLetterSpacing(0.14f);
        hero.addView(heroEyebrow);
        TextView heroTitle = text("Ready when\nyou are.", 26, onPrimaryContainer, true);
        heroTitle.setLineSpacing(dp(1), 1f);
        LinearLayout.LayoutParams heroTitleParams = new LinearLayout.LayoutParams(-1, -2);
        heroTitleParams.topMargin = dp(8);
        hero.addView(heroTitle, heroTitleParams);
        TextView heroBody = text("Turn on both permissions to let the bridge listen and display its own floating pill.", 14, onPrimaryContainer, false);
        heroBody.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams heroBodyParams = new LinearLayout.LayoutParams(-1, -2);
        heroBodyParams.topMargin = dp(8);
        hero.addView(heroBody, heroBodyParams);
        root.addView(heroCard, matchWrap());

        TextView setupTitle = text("A couple of quick steps", 20, onSurface, true);
        LinearLayout.LayoutParams setupTitleParams = new LinearLayout.LayoutParams(-1, -2);
        setupTitleParams.topMargin = dp(28);
        setupTitleParams.bottomMargin = dp(12);
        root.addView(setupTitle, setupTitleParams);

        MaterialCardView notificationCard = card(surfaceVariant, dp(20));
        LinearLayout notificationContent = column(dp(12));
        notificationCard.addView(notificationContent);
        LinearLayout notificationTop = new LinearLayout(this);
        notificationTop.setGravity(Gravity.CENTER_VERTICAL);
        TextView numberOne = numberBadge("01", secondaryContainer, onSecondaryContainer);
        notificationTop.addView(numberOne, new LinearLayout.LayoutParams(dp(38), dp(38)));
        TextView notificationTitle = text("Notification access", 17, onSurface, true);
        LinearLayout.LayoutParams ntp = new LinearLayout.LayoutParams(0, -2, 1f);
        ntp.leftMargin = dp(12);
        notificationTop.addView(notificationTitle, ntp);
        notificationState = text("Checking permission…", 12, onSurfaceVariant, false);
        notificationContent.addView(notificationTop);
        notificationContent.addView(notificationState);
        MaterialButton nlsButton = button("Open notification settings", primary);
        nlsButton.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
        notificationContent.addView(nlsButton);
        root.addView(notificationCard, matchWrap());

        MaterialCardView overlayCard = card(surfaceVariant, dp(20));
        LinearLayout overlayContent = column(dp(12));
        overlayCard.addView(overlayContent);
        LinearLayout overlayTop = new LinearLayout(this);
        overlayTop.setGravity(Gravity.CENTER_VERTICAL);
        overlayTop.addView(numberBadge("02", secondaryContainer, onSecondaryContainer), new LinearLayout.LayoutParams(dp(38), dp(38)));
        TextView overlayTitle = text("Display over other apps", 17, onSurface, true);
        LinearLayout.LayoutParams otp = new LinearLayout.LayoutParams(0, -2, 1f);
        otp.leftMargin = dp(12);
        overlayTop.addView(overlayTitle, otp);
        overlayState = text("Checking permission…", 12, onSurfaceVariant, false);
        overlayContent.addView(overlayTop);
        overlayContent.addView(overlayState);
        MaterialButton overlayButton = button("Open overlay settings", primary);
        overlayButton.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        });
        overlayContent.addView(overlayButton);
        LinearLayout.LayoutParams overlayParams = matchWrap();
        overlayParams.topMargin = dp(12);
        root.addView(overlayCard, overlayParams);

        TextView tryTitle = text("Try it out", 20, onSurface, true);
        LinearLayout.LayoutParams tryTitleParams = new LinearLayout.LayoutParams(-1, -2);
        tryTitleParams.topMargin = dp(28);
        tryTitleParams.bottomMargin = dp(12);
        root.addView(tryTitle, tryTitleParams);

        MaterialButton testButton = button("✦   Show a test pill", primary);
        testButton.setTextSize(15);
        testButton.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
                return;
            }
            BridgeNotificationListener.showPreview(this, "Dynamic Port Bridge", "Your companion pill is working");
        });
        root.addView(testButton, matchWrap());

        MaterialButton hideButton = button("Hide pill", surface);
        hideButton.setTextColor(onSurface);
        hideButton.setStrokeColor(ColorStateList.valueOf(color(com.google.android.material.R.attr.colorOutline)));
        hideButton.setStrokeWidth(dp(1));
        hideButton.setBackgroundTintList(ColorStateList.valueOf(surface));
        hideButton.setOnClickListener(v -> BridgeNotificationListener.hidePreview(this));
        LinearLayout.LayoutParams hideParams = matchWrap();
        hideParams.topMargin = dp(8);
        root.addView(hideButton, hideParams);

        MaterialCardView privacyCard = card(surface, dp(18));
        privacyCard.setStrokeWidth(dp(1));
        privacyCard.setStrokeColor(color(com.google.android.material.R.attr.colorOutlineVariant));
        LinearLayout privacy = column(dp(8));
        privacyCard.addView(privacy);
        TextView privacyTitle = text("🔒  Private by design", 15, onSurface, true);
        privacy.addView(privacyTitle);
        TextView privacyText = text("Notification content stays on this device. Nothing is uploaded. Calls, media, ongoing system events, and TECNO system packages are filtered to reduce duplicate pills.", 13, onSurfaceVariant, false);
        privacyText.setLineSpacing(dp(3), 1f);
        privacy.addView(privacyText);
        LinearLayout.LayoutParams privacyParams = matchWrap();
        privacyParams.topMargin = dp(24);
        root.addView(privacyCard, privacyParams);

        TextView footer = text("A separate companion overlay — not a replacement for TECNO Dynamic Port.", 12, onSurfaceVariant, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(-1, -2);
        footerParams.topMargin = dp(18);
        root.addView(footer, footerParams);

        setContentView(scroll);
    }

    private LinearLayout column(int padding) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(padding, padding, padding, padding);
        return layout;
    }

    private MaterialCardView card(int background, int radius) {
        MaterialCardView card = new MaterialCardView(this);
        card.setCardBackgroundColor(background);
        card.setRadius(radius);
        card.setCardElevation(0);
        card.setUseCompatPadding(false);
        card.setClickable(false);
        return card;
    }

    private TextView text(String value, float size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        return view;
    }

    private TextView numberBadge(String value, int background, int foreground) {
        TextView view = text(value, 12, foreground, true);
        view.setGravity(Gravity.CENTER);
        view.setBackground(roundDrawable(background, dp(14)));
        return view;
    }

    private GradientDrawable roundDrawable(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private MaterialButton button(String label, int tint) {
        MaterialButton button = new MaterialButton(this);
        button.setText(label);
        button.setTextSize(14);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setAllCaps(false);
        button.setCornerRadius(dp(18));
        button.setInsetTop(0);
        button.setInsetBottom(0);
        button.setMinHeight(dp(52));
        button.setBackgroundTintList(ColorStateList.valueOf(tint));
        return button;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    private void updatePermissionStatus() {
        if (notificationState == null || overlayState == null) return;
        String enabled = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        boolean nls = enabled != null && enabled.contains(getPackageName());
        boolean overlay = Settings.canDrawOverlays(this);
        notificationState.setText(nls ? "✓  Access is allowed" : "Not enabled yet");
        overlayState.setText(overlay ? "✓  Display permission is allowed" : "Not enabled yet");
    }

    @Override
    protected void onResume() {
        super.onResume();
        updatePermissionStatus();
    }
}
