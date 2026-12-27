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
import android.widget.GridLayout;
import android.widget.ImageView;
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
    private GridLayout appGrid;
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
        root.setPadding(22, 20, 22, 14);
        root.setBackgroundColor(bg);

        TextView brand = label("MY DESKTOP", 13, accent, true);
        brand.setLetterSpacing(.16f);
        root.addView(brand);

        TextView title = label("Desktop", 28, Color.WHITE, true);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = 5;
        root.addView(title, tp);

        search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(0xff8794a8);
        search.setHint("Search apps");
        search.setTextSize(15);
        search.setPadding(16, 4, 16, 4);
        search.setBackground(shape(panel, 16));
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-1, 48);
        ep.topMargin = 14;
        ep.bottomMargin = 14;
        root.addView(search, ep);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        appGrid = new GridLayout(this);
        appGrid.setColumnCount(4);
        appGrid.setAlignmentMode(GridLayout.ALIGN_BOUNDS);
        appGrid.setUseDefaultMargins(false);
        scroll.addView(appGrid, new ScrollView.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        TextView footer = label("My Desktop  •  Apps", 11, 0xff68768a, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, -2);
        fp.topMargin = 8;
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

    // Android/MIUI may open eligible apps in a floating window when supported by the device.
    private void openAppInDesktopWindow(ResolveInfo info) {
        Intent launch = getPackageManager().getLaunchIntentForPackage(info.activityInfo.packageName);
        if (launch == null) return;
        try {
            android.util.DisplayMetrics dm = new android.util.DisplayMetrics();
            getWindowManager().getDefaultDisplay().getRealMetrics(dm);
            Rect bounds = new Rect((int)(dm.widthPixels * .08f), (int)(dm.heightPixels * .06f),
                    (int)(dm.widthPixels * .88f), (int)(dm.heightPixels * .90f));
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
            ActivityOptions options = ActivityOptions.makeBasic();
            options.setLaunchBounds(bounds);
            startActivity(launch, options.toBundle());
        } catch (Exception unsupported) {
            try { launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(launch); }
            catch (Exception ignored) { }
        }
    }

    private void renderApps(String filter) {
        if (appGrid == null) return;
        appGrid.removeAllViews();
        String q = filter.toLowerCase(Locale.ROOT).trim();
        int count = 0;
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int sidePadding = (int)(44 * getResources().getDisplayMetrics().density);
        int cellWidth = Math.max((int)(88 * getResources().getDisplayMetrics().density),
                (screenWidth - sidePadding) / 4);
        for (final ResolveInfo info : apps) {
            final String name = info.loadLabel(getPackageManager()).toString();
            if (!name.toLowerCase(Locale.ROOT).contains(q)) continue;

            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER);
            tile.setPadding(6, 10, 6, 8);
            tile.setBackground(shape(0xff19202c, 16));

            ImageView appIcon = new ImageView(this);
            appIcon.setImageDrawable(info.loadIcon(getPackageManager()));
            appIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(52, 52);
            ip.bottomMargin = 8;
            tile.addView(appIcon, ip);

            TextView appName = label(name, 12, Color.WHITE, true);
            appName.setGravity(Gravity.CENTER);
            appName.setMaxLines(2);
            appName.setEllipsize(android.text.TextUtils.TruncateAt.END);
            tile.addView(appName, new LinearLayout.LayoutParams(-1, -2));

            GridLayout.LayoutParams gp = new GridLayout.LayoutParams();
            gp.width = cellWidth;
            gp.height = (int)(104 * getResources().getDisplayMetrics().density);
            gp.setMargins(4, 4, 4, 4);
            appGrid.addView(tile, gp);
            tile.setOnClickListener(v -> openAppInDesktopWindow(info));
            count++;
        }
        if (count == 0) {
            TextView empty = label("No matching apps found.", 14, 0xff9aa8bc, false);
            empty.setPadding(12, 20, 12, 20);
            appGrid.addView(empty);
        }
    }
}
