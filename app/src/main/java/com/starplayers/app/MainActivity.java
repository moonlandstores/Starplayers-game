package com.starplayers.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.browser.customtabs.CustomTabColorSchemeParams;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public final class MainActivity extends Activity {
    private static final Uri WEBSITE = Uri.parse("https://starplayers.onrender.com/");
    private static final int GREEN = Color.rgb(8, 60, 46);
    private static final int GOLD = Color.rgb(244, 201, 95);
    private boolean launched;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        launched = state != null && state.getBoolean("launched");
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(24), dp(24), dp(24), dp(24));
        root.setBackgroundColor(GREEN);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(dp(24) + insets.getSystemWindowInsetLeft(),
                dp(24) + insets.getSystemWindowInsetTop(),
                dp(24) + insets.getSystemWindowInsetRight(),
                dp(24) + insets.getSystemWindowInsetBottom());
            return insets;
        });
        TextView title = new TextView(this);
        title.setText("☆ StarPlayers");
        title.setTextColor(GOLD);
        title.setTextSize(32);
        title.setTypeface(Typeface.SERIF, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));
        TextView desc = new TextView(this);
        desc.setText("Website shortcut\nInternet and an Android browser required");
        desc.setGravity(Gravity.CENTER);
        desc.setTextColor(Color.WHITE);
        desc.setPadding(0, dp(12), 0, dp(22));
        root.addView(desc, new LinearLayout.LayoutParams(-1, -2));
        addButton(root, "Open StarPlayers", true, v -> openWebsite());
        addButton(root, "Share APK file", false, v -> shareApk());
        setContentView(root);
        if (!launched) {
            launched = true;
            root.post(this::openWebsite);
        }
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putBoolean("launched", launched);
        super.onSaveInstanceState(state);
    }

    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    private void addButton(LinearLayout root, String text, boolean primary, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(17);
        button.setTextColor(primary ? GREEN : GOLD);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(12));
        bg.setColor(primary ? GOLD : GREEN);
        bg.setStroke(dp(1), GOLD);
        button.setBackground(bg);
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(52));
        lp.topMargin = dp(10);
        root.addView(button, lp);
    }

    private void openWebsite() {
        CustomTabColorSchemeParams colors = new CustomTabColorSchemeParams.Builder()
            .setToolbarColor(GREEN).setNavigationBarColor(GREEN).build();
        CustomTabsIntent tab = new CustomTabsIntent.Builder()
            .setDefaultColorSchemeParams(colors).setShowTitle(true).build();
        try {
            tab.launchUrl(this, WEBSITE);
        } catch (ActivityNotFoundException e) {
            try { startActivity(new Intent(Intent.ACTION_VIEW, WEBSITE)); }
            catch (ActivityNotFoundException ignored) {
                Toast.makeText(this, "Please install a web browser.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void shareApk() {
        // A single universal APK is produced by this project. Split APK installs
        // are not exportable as a standalone base APK.
        if (getApplicationInfo().splitSourceDirs != null && getApplicationInfo().splitSourceDirs.length > 0) {
            Toast.makeText(this, "Share the original installer file for this split installation.", Toast.LENGTH_LONG).show();
            return;
        }
        new Thread(() -> {
            try {
                File directory = new File(getCacheDir(), "shared-apk");
                if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("Cache unavailable");
                File apk = new File(directory, "StarPlayers.apk");
                try (FileInputStream in = new FileInputStream(getApplicationInfo().sourceDir);
                     FileOutputStream out = new FileOutputStream(apk)) {
                    byte[] buf = new byte[65536];
                    int count;
                    while ((count = in.read(buf)) != -1) out.write(buf, 0, count);
                }
                Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".files", apk);
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("application/vnd.android.package-archive");
                send.putExtra(Intent.EXTRA_STREAM, uri);
                send.setClipData(ClipData.newRawUri("StarPlayers APK", uri));
                send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                runOnUiThread(() -> {
                    if (!isFinishing()) {
                        try { startActivity(Intent.createChooser(send, "Share StarPlayers APK")); }
                        catch (ActivityNotFoundException e) { Toast.makeText(this, "No file sharing app available.", Toast.LENGTH_LONG).show(); }
                    }
                });
            } catch (IOException | IllegalArgumentException e) {
                runOnUiThread(() -> Toast.makeText(this, "Could not prepare APK file.", Toast.LENGTH_LONG).show());
            }
        }).start();
    }
}
