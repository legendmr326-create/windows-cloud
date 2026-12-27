package com.legendmr326.mydesktop;

import android.app.Activity;
import android.app.ActivityOptions;
import android.graphics.Rect;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.view.MotionEvent;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int bg = 0xff101827;
    private final int accent = 0xff66b7ff;
    private final int white = Color.WHITE;
    private GridLayout desktopGrid;
    private LinearLayout startPanel;
    private EditText search;
    private FrameLayout windowLayer;
    private ImageView wallpaperView;
    private static final int PICK_WALLPAPER = 7301;
    private FrameLayout activeWindow;
    private TextView minimizedButton;
    private boolean windowMaximized = false;
    private final List<ResolveInfo> apps = new ArrayList<>();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xff101827);
        getWindow().setNavigationBarColor(0xff101827);
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildDesktop();
        applySavedWallpaper();
        loadApps();
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private GradientDrawable wallpaper() {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xff020914, 0xff061b34, 0xff09294c, 0xff03101f});
        d.setGradientType(GradientDrawable.LINEAR_GRADIENT);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + .5f);
    }

    private void buildDesktop() {
        FrameLayout host = new FrameLayout(this);
        wallpaperView = new ImageView(this);
        wallpaperView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        wallpaperView.setBackground(wallpaper());
        host.addView(wallpaperView, new FrameLayout.LayoutParams(-1, -1));

        // Desktop workspace: clean geometric blue surface and compact system widgets.
        LinearLayout workspace = new LinearLayout(this);
        workspace.setOrientation(LinearLayout.VERTICAL);
        workspace.setPadding(dp(16), dp(12), dp(16), dp(58));
        FrameLayout.LayoutParams workLp = new FrameLayout.LayoutParams(-1, -1);
        host.addView(workspace, workLp);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = text("My Desktop", 15, 0xffe8f4ff, true);
        header.addView(brand, new LinearLayout.LayoutParams(0, dp(38), 1));
        TextView change = text("Wallpaper  ⋮", 11, 0xffeaf5ff, true);
        change.setGravity(Gravity.CENTER);
        change.setPadding(dp(12), dp(8), dp(12), dp(8));
        change.setBackground(rounded(0x553b5877, dp(18)));
        change.setOnClickListener(v -> chooseWallpaper());
        header.addView(change);
        workspace.addView(header);

        FrameLayout weather = new FrameLayout(this);
        weather.setBackground(rounded(0x9933425b, dp(15)));
        TextView weatherText = text("☀   Clear skies\\n      23°", 13, white, true);
        weatherText.setPadding(dp(14), dp(10), dp(14), dp(10));
        weather.addView(weatherText);
        FrameLayout.LayoutParams weatherLp = new FrameLayout.LayoutParams(-2, -2, Gravity.RIGHT | Gravity.TOP);
        weatherLp.topMargin = dp(52);
        weatherLp.rightMargin = dp(2);
        host.addView(weather, weatherLp);

        desktopGrid = new GridLayout(this);
        desktopGrid.setColumnCount(5);
        desktopGrid.setUseDefaultMargins(false);
        desktopGrid.setPadding(dp(8), dp(8), dp(8), dp(8));
        ScrollView appScroll = new ScrollView(this);
        appScroll.setFillViewport(false);
        appScroll.setBackground(rounded(0xc9273c55, dp(18)));
        appScroll.addView(desktopGrid, new ScrollView.LayoutParams(-1, -2));
        FrameLayout.LayoutParams drawerLp = new FrameLayout.LayoutParams(
                Math.min(getResources().getDisplayMetrics().widthPixels - dp(30), dp(390)),
                Math.min(getResources().getDisplayMetrics().heightPixels - dp(105), dp(330)),
                Gravity.LEFT | Gravity.BOTTOM);
        drawerLp.leftMargin = dp(8);
        drawerLp.bottomMargin = dp(58);
        host.addView(appScroll, drawerLp);

        LinearLayout taskbar = new LinearLayout(this);
        taskbar.setGravity(Gravity.CENTER_VERTICAL);
        taskbar.setPadding(dp(8), dp(5), dp(10), dp(5));
        taskbar.setBackground(rounded(0xe51a2a3e, dp(14)));
        TextView start = text("◉", 22, 0xffd9efff, true);
        start.setGravity(Gravity.CENTER);
        taskbar.addView(start, new LinearLayout.LayoutParams(dp(40), dp(38)));
        start.setOnClickListener(v -> {
            appScroll.setVisibility(appScroll.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
        });
        TextView google = text("G", 17, 0xffdceeff, true);
        google.setGravity(Gravity.CENTER);
        taskbar.addView(google, new LinearLayout.LayoutParams(dp(34), dp(38)));
        TextView quick = text("▣   ◉   ▶   ▣", 15, 0xffdceeff, true);
        quick.setGravity(Gravity.CENTER);
        taskbar.addView(quick, new LinearLayout.LayoutParams(0, dp(38), 1));
        TextView tray = text("▲  ◉  ▴  Wi-Fi   "+new SimpleDateFormat("h:mm", Locale.getDefault()).format(new Date()), 10, white, true);
        tray.setGravity(Gravity.CENTER);
        taskbar.addView(tray, new LinearLayout.LayoutParams(-2, dp(38)));
        FrameLayout.LayoutParams taskLp = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        taskLp.setMargins(dp(5), 0, dp(5), dp(4));
        host.addView(taskbar, taskLp);

        startPanel = new LinearLayout(this);
        startPanel.setVisibility(View.GONE);
        search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(white);
        search.setHintTextColor(0xffaabbd0);
        search.setHint("Search apps");
        search.setBackground(rounded(0xff17263b, dp(12)));
        startPanel.addView(search, new LinearLayout.LayoutParams(-1, dp(42)));
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            public void onTextChanged(CharSequence s, int st, int before, int count) { renderApps(s.toString()); }
            public void afterTextChanged(android.text.Editable e) {}
        });
        host.addView(startPanel, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));

        windowLayer = new FrameLayout(this);
        host.addView(windowLayer, new FrameLayout.LayoutParams(-1, -1));
        setContentView(host);
    }

    private void chooseWallpaper() {
        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        pick.addCategory(Intent.CATEGORY_OPENABLE);
        pick.setType("image/*");
        pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try { startActivityForResult(pick, PICK_WALLPAPER); }
        catch (Exception e) { 
            Intent fallback = new Intent(Intent.ACTION_GET_CONTENT);
            fallback.setType("image/*");
            startActivityForResult(Intent.createChooser(fallback, "Choose wallpaper"), PICK_WALLPAPER);
        }
    }

    private void applySavedWallpaper() {
        String saved = getSharedPreferences("my_desktop_settings", MODE_PRIVATE).getString("wallpaper_uri", null);
        if (saved == null || wallpaperView == null) return;
        try { wallpaperView.setImageURI(Uri.parse(saved)); }
        catch (Exception ignored) { }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_WALLPAPER || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri selected = data.getData();
        try {
            final int flags = data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION;
            getContentResolver().takePersistableUriPermission(selected, flags);
        } catch (Exception ignored) { }
        getSharedPreferences("my_desktop_settings", MODE_PRIVATE).edit().putString("wallpaper_uri", selected.toString()).apply();
        if (wallpaperView != null) wallpaperView.setImageURI(selected);
    }

    private void toggleStartPanel() {
        if (startPanel == null) return;
        boolean show = startPanel.getVisibility() != View.VISIBLE;
        startPanel.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show && search != null) search.requestFocus();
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


    private TextView windowControl(String label) {
        TextView control = text(label, 18, white, true);
        control.setGravity(Gravity.CENTER);
        control.setBackground(rounded(0xff344c69, dp(9)));
        return control;
    }

    private void showAppWindow(ResolveInfo info) {
        if (windowLayer == null) return;
        if (activeWindow != null) windowLayer.removeView(activeWindow);
        if (minimizedButton != null) windowLayer.removeView(minimizedButton);
        windowMaximized = false;
        final String appName = info.loadLabel(getPackageManager()).toString();

        activeWindow = new FrameLayout(this);
        activeWindow.setBackground(rounded(0xff1b2a40, dp(16)));
        activeWindow.setElevation(dp(18));
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(1), dp(1), dp(1), dp(1));
        activeWindow.addView(panel, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout titleBar = new LinearLayout(this);
        titleBar.setGravity(Gravity.CENTER_VERTICAL);
        titleBar.setPadding(dp(10), 0, dp(5), 0);
        titleBar.setBackground(rounded(0xff263d5b, dp(14)));
        ImageView appIcon = new ImageView(this);
        appIcon.setImageDrawable(info.loadIcon(getPackageManager()));
        titleBar.addView(appIcon, new LinearLayout.LayoutParams(dp(24), dp(24)));
        TextView title = text(appName, 13, white, true);
        title.setPadding(dp(8), 0, 0, 0);
        titleBar.addView(title, new LinearLayout.LayoutParams(0, -1, 1));
        TextView minimize = windowControl("—");
        TextView maximize = windowControl("□");
        TextView close = windowControl("×");
        titleBar.addView(minimize, new LinearLayout.LayoutParams(dp(38), dp(38)));
        titleBar.addView(maximize, new LinearLayout.LayoutParams(dp(38), dp(38)));
        close.setBackground(rounded(0xffb83d50, dp(9)));
        titleBar.addView(close, new LinearLayout.LayoutParams(dp(38), dp(38)));
        panel.addView(titleBar, new LinearLayout.LayoutParams(-1, dp(46)));

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER);
        body.setPadding(dp(18), dp(16), dp(18), dp(16));
        TextView note = text(appName + " is ready to open", 16, white, true);
        note.setGravity(Gravity.CENTER);
        body.addView(note, new LinearLayout.LayoutParams(-1, -2));
        TextView detail = text("Android does not allow every installed app to run inside My Desktop. Use the button below to open it normally.", 12, 0xffc2d0e2, false);
        detail.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(-1, -2);
        detailParams.topMargin = dp(12);
        body.addView(detail, detailParams);
        TextView launch = text("Open " + appName, 14, white, true);
        launch.setGravity(Gravity.CENTER);
        launch.setBackground(rounded(0xff2878bd, dp(12)));
        LinearLayout.LayoutParams launchParams = new LinearLayout.LayoutParams(-1, dp(44));
        launchParams.topMargin = dp(18);
        body.addView(launch, launchParams);
        panel.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                Math.min(getResources().getDisplayMetrics().widthPixels - dp(36), dp(420)),
                Math.min(getResources().getDisplayMetrics().heightPixels - dp(90), dp(310)), Gravity.CENTER);
        windowLayer.addView(activeWindow, params);

        final float[] down = new float[2];
        final int[] start = new int[2];
        titleBar.setOnTouchListener((v, event) -> {
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) activeWindow.getLayoutParams();
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                down[0] = event.getRawX(); down[1] = event.getRawY();
                int[] loc = new int[2]; activeWindow.getLocationOnScreen(loc);
                start[0] = loc[0]; start[1] = loc[1];
                lp.gravity = Gravity.TOP | Gravity.LEFT;
                lp.leftMargin = start[0]; lp.topMargin = start[1];
                activeWindow.setLayoutParams(lp);
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_MOVE && !windowMaximized) {
                lp.leftMargin = start[0] + (int)(event.getRawX() - down[0]);
                lp.topMargin = start[1] + (int)(event.getRawY() - down[1]);
                activeWindow.setLayoutParams(lp);
                return true;
            }
            return event.getAction() == MotionEvent.ACTION_UP;
        });

        close.setOnClickListener(v -> {
            windowLayer.removeView(activeWindow);
            activeWindow = null;
            if (minimizedButton != null) { windowLayer.removeView(minimizedButton); minimizedButton = null; }
        });
        minimize.setOnClickListener(v -> {
            activeWindow.setVisibility(View.GONE);
            if (minimizedButton == null) {
                minimizedButton = text(appName + "  ▢", 12, white, true);
                minimizedButton.setGravity(Gravity.CENTER);
                minimizedButton.setPadding(dp(14), dp(8), dp(14), dp(8));
                minimizedButton.setBackground(rounded(0xff2878bd, dp(12)));
                FrameLayout.LayoutParams mp = new FrameLayout.LayoutParams(-2, dp(42), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
                mp.bottomMargin = dp(8);
                windowLayer.addView(minimizedButton, mp);
                minimizedButton.setOnClickListener(x -> {
                    if (activeWindow != null) activeWindow.setVisibility(View.VISIBLE);
                    windowLayer.removeView(minimizedButton); minimizedButton = null;
                });
            }
        });
        maximize.setOnClickListener(v -> {
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) activeWindow.getLayoutParams();
            if (!windowMaximized) {
                lp.width = -1; lp.height = -1; lp.leftMargin = 0; lp.topMargin = 0;
                lp.gravity = Gravity.TOP | Gravity.LEFT;
            } else {
                lp.width = Math.min(getResources().getDisplayMetrics().widthPixels - dp(36), dp(420));
                lp.height = Math.min(getResources().getDisplayMetrics().heightPixels - dp(90), dp(310));
                lp.gravity = Gravity.CENTER; lp.leftMargin = 0; lp.topMargin = 0;
            }
            windowMaximized = !windowMaximized;
            activeWindow.setLayoutParams(lp);
        });
        launch.setOnClickListener(v -> openApp(info));
    }

    private void openApp(ResolveInfo info) {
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
        } catch (Exception e) {
            try { launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(launch); }
            catch (Exception ignored) {}
        }
    }

    private void renderApps(String filter) {
        if (desktopGrid == null) return;
        desktopGrid.removeAllViews();
        String q = filter == null ? "" : filter.toLowerCase(Locale.ROOT).trim();
        int count = 0;
        int cellWidth = Math.max(dp(72), (getResources().getDisplayMetrics().widthPixels - dp(36)) / 5);
        for (final ResolveInfo info : apps) {
            final String name = info.loadLabel(getPackageManager()).toString();
            if (!name.toLowerCase(Locale.ROOT).contains(q)) continue;

            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setPadding(dp(3), dp(7), dp(3), dp(7));
            item.setBackground(rounded(0x00203040, dp(12)));

            ImageView icon = new ImageView(this);
            icon.setImageDrawable(info.loadIcon(getPackageManager()));
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            item.addView(icon, new LinearLayout.LayoutParams(dp(46), dp(46)));

            TextView title = text(name, 10, white, false);
            title.setGravity(Gravity.CENTER);
            title.setMaxLines(2);
            title.setEllipsize(android.text.TextUtils.TruncateAt.END);
            title.setShadowLayer(3f, 1f, 1f, 0xff07111f);
            LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(-1, dp(30));
            titleParams.topMargin = dp(4);
            item.addView(title, titleParams);

            GridLayout.LayoutParams gp = new GridLayout.LayoutParams();
            gp.width = cellWidth;
            gp.height = dp(92);
            gp.setMargins(dp(1), dp(2), dp(1), dp(2));
            desktopGrid.addView(item, gp);
            item.setOnClickListener(v -> showAppWindow(info));
            count++;
        }
        if (count == 0) {
            TextView empty = text("No apps found", 14, 0xffc4d1e2, false);
            empty.setPadding(dp(10), dp(20), dp(10), dp(20));
            desktopGrid.addView(empty);
        }
    }
}
