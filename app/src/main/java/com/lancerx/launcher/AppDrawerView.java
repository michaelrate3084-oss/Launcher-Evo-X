package com.lancerx.launcher;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class AppDrawerView extends LinearLayout {
    private final Adapter adapter;
    private final List<App> apps;
    private final Callback cb;
    private int cols;
    private final GridView grid;
    private int iconPx;
    private int labelPx;
    private volatile boolean loading;
    private boolean pick;
    private final TextView reset;
    private int rowH;
    private final TextView title;
    private final Handler ui;

    public static final class App {
        public String cls;
        public Drawable icon;
        public String label;
        public String pkg;
    }

    public interface Callback {
        void onAppChosen(App app, boolean z);

        void onClosed();

        void onReset();
    }

    public AppDrawerView(Context context, Callback callback) {
        super(context);
        this.ui = new Handler(Looper.getMainLooper());
        this.apps = new ArrayList();
        this.adapter = new Adapter();
        this.cols = 4;
        this.cb = callback;
        setOrientation(1);
        setBackgroundColor(-167442416);
        setClickable(true);
        setVisibility(8);
        int dp = dp(14);
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(22), dp(8), dp(14), dp(8));
        linearLayout.setBackgroundColor(-16249839);
        this.title = new TextView(context);
        this.title.setTextColor(-854535);
        this.title.setTextSize(2, 22.0f);
        this.title.setTypeface(Typeface.DEFAULT_BOLD);
        linearLayout.addView(this.title, new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.reset = button(context, "Restablecer", -15065047, -854535);
        this.reset.setOnClickListener(new View.OnClickListener() { // from class: com.lancerx.launcher.AppDrawerView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                AppDrawerView.this.cb.onReset();
                AppDrawerView.this.close();
            }
        });
        linearLayout.addView(this.reset);
        TextView button = button(context, "✕  Cerrar", -5041121, -1);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.lancerx.launcher.AppDrawerView.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                AppDrawerView.this.close();
            }
        });
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = dp(10);
        linearLayout.addView(button, layoutParams);
        addView(linearLayout, new LinearLayout.LayoutParams(-1, -2));
        this.grid = new GridView(context);
        this.grid.setStretchMode(2);
        this.grid.setNumColumns(4);
        this.grid.setGravity(1);
        this.grid.setPadding(dp, dp, dp, dp);
        this.grid.setClipToPadding(false);
        this.grid.setSelector(new GradientDrawable());
        this.grid.setAdapter((ListAdapter) this.adapter);
        this.grid.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.lancerx.launcher.AppDrawerView.3
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
                App app = (App) AppDrawerView.this.apps.get(i);
                boolean z = AppDrawerView.this.pick;
                AppDrawerView.this.close();
                AppDrawerView.this.cb.onAppChosen(app, z);
            }
        });
        addView(this.grid, new LinearLayout.LayoutParams(-1, 0, 1.0f));
    }

    private TextView button(Context context, String str, int i, int i2) {
        TextView textView = new TextView(context);
        textView.setText(str);
        textView.setTextColor(i2);
        textView.setTextSize(2, 16.0f);
        textView.setGravity(17);
        textView.setPadding(dp(18), dp(10), dp(18), dp(10));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(14));
        textView.setBackgroundDrawable(gradientDrawable);
        return textView;
    }

    public int dp(int i) {
        return Math.round(i * getResources().getDisplayMetrics().density);
    }

    public boolean isOpen() {
        return getVisibility() == 0;
    }

    public void open(boolean z, String str) {
        this.pick = z;
        this.title.setText(str);
        this.reset.setVisibility(z ? 0 : 8);
        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        int i = displayMetrics.widthPixels;
        this.cols = i > displayMetrics.heightPixels ? 7 : 4;
        int dp = dp(10);
        int i2 = (i - (dp * 2)) / this.cols;
        this.iconPx = Math.round(i2 * 0.52f);
        this.labelPx = Math.max(dp(11), Math.round(i2 * 0.115f));
        this.rowH = Math.round(this.iconPx * 1.9f);
        this.grid.setNumColumns(this.cols);
        this.grid.setPadding(dp, dp, dp, dp);
        this.grid.setHorizontalSpacing(0);
        this.grid.setVerticalSpacing(dp(4));
        this.grid.setAdapter((ListAdapter) this.adapter);
        setVisibility(0);
        bringToFront();
        load();
    }

    public void close() {
        if (isOpen()) {
            setVisibility(8);
            this.cb.onClosed();
        }
    }

    private void load() {
        if (!this.loading) {
            this.loading = true;
            final Context context = getContext();
            new Thread(new Runnable() { // from class: com.lancerx.launcher.AppDrawerView.4
                @Override // java.lang.Runnable
                public void run() {
                    final ArrayList arrayList = new ArrayList();
                    try {
                        PackageManager packageManager = context.getPackageManager();
                        Intent intent = new Intent("android.intent.action.MAIN", (Uri) null);
                        intent.addCategory("android.intent.category.LAUNCHER");
                        for (ResolveInfo resolveInfo : packageManager.queryIntentActivities(intent, 0)) {
                            App app = new App();
                            app.pkg = resolveInfo.activityInfo.packageName;
                            app.cls = resolveInfo.activityInfo.name;
                            CharSequence loadLabel = resolveInfo.loadLabel(packageManager);
                            app.label = loadLabel == null ? app.pkg : loadLabel.toString();
                            app.icon = resolveInfo.loadIcon(packageManager);
                            arrayList.add(app);
                        }
                        Collections.sort(arrayList, new Comparator<App>() { // from class: com.lancerx.launcher.AppDrawerView.4.1
                            @Override // java.util.Comparator
                            public int compare(App app2, App app3) {
                                return app2.label.compareToIgnoreCase(app3.label);
                            }
                        });
                    } catch (Throwable th) {
                    }
                    AppDrawerView.this.ui.post(new Runnable() { // from class: com.lancerx.launcher.AppDrawerView.4.2
                        @Override // java.lang.Runnable
                        public void run() {
                            AppDrawerView.this.apps.clear();
                            AppDrawerView.this.apps.addAll(arrayList);
                            AppDrawerView.this.adapter.notifyDataSetChanged();
                            AppDrawerView.this.loading = false;
                        }
                    });
                }
            }, "apps").start();
        }
    }

    private final class Adapter extends BaseAdapter {
        private Adapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return AppDrawerView.this.apps.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int i) {
            return AppDrawerView.this.apps.get(i);
        }

        @Override // android.widget.Adapter
        public long getItemId(int i) {
            return i;
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            LinearLayout linearLayout;
            if (view == null) {
                Context context = viewGroup.getContext();
                linearLayout = new LinearLayout(context);
                linearLayout.setOrientation(1);
                linearLayout.setGravity(1);
                linearLayout.setPadding(AppDrawerView.this.dp(2), AppDrawerView.this.dp(8), AppDrawerView.this.dp(2), AppDrawerView.this.dp(4));
                ImageView imageView = new ImageView(context);
                imageView.setId(1);
                linearLayout.addView(imageView, new LinearLayout.LayoutParams(AppDrawerView.this.iconPx, AppDrawerView.this.iconPx));
                TextView textView = new TextView(context);
                textView.setId(2);
                textView.setTextColor(-2498584);
                textView.setTextSize(0, AppDrawerView.this.labelPx);
                textView.setSingleLine(true);
                textView.setEllipsize(TextUtils.TruncateAt.END);
                textView.setGravity(17);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                layoutParams.topMargin = AppDrawerView.this.dp(6);
                linearLayout.addView(textView, layoutParams);
                linearLayout.setLayoutParams(new AbsListView.LayoutParams(-1, AppDrawerView.this.rowH));
            } else {
                linearLayout = (LinearLayout) view;
            }
            ImageView imageView2 = (ImageView) linearLayout.findViewById(1);
            TextView textView2 = (TextView) linearLayout.findViewById(2);
            App app = (App) AppDrawerView.this.apps.get(i);
            imageView2.setImageDrawable(app.icon);
            textView2.setText(app.label);
            return linearLayout;
        }
    }
}
