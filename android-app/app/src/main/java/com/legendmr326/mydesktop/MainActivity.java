package com.legendmr326.mydesktop;

import android.app.Activity;
import android.app.ActivityOptions;
import android.graphics.Rect;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(13, 17, 25);
    private final int panel = Color.rgb(25, 32, 44);
    private final int accent = Color.rgb(87, 155, 255);
    private LinearLayout appList;
    private EditText search;
    private final List<ResolveInfo> apps = new ArrayList<>();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildUi();
        loadApps();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 26, 20, 16);
        root.setBackgroundColor(bg);

        TextView brand = label("MY DESKTOP", 13, accent, true);
        brand.setLetterSpacing(.16f);
        root.addView(brand);

        TextView title = label("Your workspace", 29, Color.WHITE, true);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = 8;
        root.addView(title, tp);
        TextView subtitle = label("A simple desktop-style home for your apps", 13, 0xff9aa8bc, false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = 5;
        root.addView(subtitle, sp);

        search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(0xff8794a8);
        search.setHint("Search apps");
        search.setTextSize(15);
        search.setPadding(16, 4, 16, 4);
        search.setBackground(shape(panel, 18));
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-1, 52);
        ep.topMargin = 24;
        root.addView(search, ep);

        TextView heading = label("INSTALLED APPS", 12, 0xff9aa8bc, true);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = 24;
        hp.bottomMargin = 10;
        root.addView(heading, hp);

        ScrollView scroll = new ScrollView(this);
        appList = new LinearLayout(this);
        appList.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(appList);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        TextView footer = label("My Desktop  •  Version 1.0", 11, 0xff68768a, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, -2);
        fp.topMargin = 12;
        root.addView(footer, fp);
        setContentView(root);

        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) { renderApps(s.toString()); }
            public void afterTextChanged(android.text.Editable e) {}
        });
    }

    private void loadApps() {
        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        PackageManager pm = getPackageManager();
        apps.clear();
        apps.addAll(pm.queryIntentActivities(intent, 0));
        Collections.sort(apps, new Comparator<ResolveInfo>() {
            public int compare(ResolveInfo a, ResolveInfo b) {
                return a.loadLabel(getPackageManager()).toString().compareToIgnoreCase(b.loadLabel(getPackageManager()).toString());
            }
        });
        renderApps("");
    }


    // Ask Android/MIUI to open the selected app as a freeform desktop window.
    // If the device does not support freeform, Android may fall back to its normal app view.
    private void openAppInDesktopWindow(ResolveInfo info) {
        Intent launch = getPackageManager().getLaunchIntentForPackage(info.activityInfo.packageName);
        if (launch == null) return;
        try {
            android.util.DisplayMetrics dm = new android.util.DisplayMetrics();
            getWindowManager().getDefaultDisplay().getRealMetrics(dm);
            int width = dm.widthPixels;
            int height = dm.heightPixels;
            int left = Math.max(0, (int)(width * 0.08f));
            int top = Math.max(0, (int)(height * 0.06f));
            int right = Math.min(width, (int)(width * 0.88f));
            int bottom = Math.min(height, (int)(height * 0.90f));
            Rect bounds = new Rect(left, top, right, bottom);
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
            ActivityOptions options = ActivityOptions.makeBasic();
            options.setLaunchBounds(bounds);
            startActivity(launch, options.toBundle());
        } catch (Exception unsupported) {
            try {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(launch);
            } catch (Exception ignored) { }
        }
    }

    private void renderApps(String filter) {
        if (appList == null) return;
        appList.removeAllViews();
        String q = filter.toLowerCase(Locale.ROOT).trim();
        int count = 0;
        for (final ResolveInfo info : apps) {
            final String name = info.loadLabel(getPackageManager()).toString();
            if (!name.toLowerCase(Locale.ROOT).contains(q)) continue;
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(14, 10, 14, 10);
            row.setBackground(shape(panel, 16));
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, 68);
            rp.bottomMargin = 9;
            appList.addView(row, rp);

            TextView icon = new TextView(this);
            icon.setGravity(Gravity.CENTER);
            icon.setText("▣");
            icon.setTextSize(22);
            icon.setTextColor(accent);
            row.addView(icon, new LinearLayout.LayoutParams(42, 42));
            try { icon.setCompoundDrawables(null, null, null, null); icon.setBackground(shape(0xff303d52, 12)); }
            catch (Exception ignored) {}

            TextView appName = label(name, 15, Color.WHITE, true);
            LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(0, -2, 1);
            np.leftMargin = 14;
            row.addView(appName, np);
            TextView arrow = label("›", 26, 0xff8ea0b8, false);
            row.addView(arrow);
            row.setOnClickListener(v -> openAppInDesktopWindow(info));
            count++;
        }
        if (count == 0) {
            TextView empty = label("No matching apps found.", 14, 0xff9aa8bc, false);
            empty.setPadding(8, 20, 8, 20);
            appList.addView(empty);
        }
    }
}
