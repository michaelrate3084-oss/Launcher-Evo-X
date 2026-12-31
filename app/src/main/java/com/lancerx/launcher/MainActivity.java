package com.lancerx.launcher;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiManager;
import android.graphics.RectF;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.format.DateFormat;
import android.widget.FrameLayout;
import android.widget.Toast;
import com.lancerx.launcher.AppDrawerView;
import com.lancerx.launcher.CarView;
import com.lancerx.launcher.HomeView;
import com.lancerx.launcher.LightsMonitor;
import com.lancerx.launcher.ObdView;
import com.lancerx.launcher.gfx.Designs;
import com.lancerx.launcher.gfx.HomeRenderer;
import com.lancerx.launcher.gfx.ObdUi;
import com.lancerx.launcher.gfx.UiState;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity implements HomeView.Listener, CarView.Listener, AppDrawerView.Callback, LightsMonitor.Listener {
    private static final int REQ_PERM = 11;
    private CarView car;
    private AppDrawerView drawer;
    private boolean driveOn;
    private HomeView home;
    private long lastWeatherTry;
    private LightsMonitor lights;
    private ObdView obd;
    private DashLayout root;
    private static final String[] DEF_LABEL = {"Maps", "Spotify", "YouTube", "Teléfono", "Cámara", "Configuración", "Waze"};
    private static final String[] DEF_PKG = {NavInfo.MAPS, "com.spotify.music", "com.google.android.youtube", null, null, null, NavInfo.WAZE};
    private static final int[] SLOT_KIND = {0, 1, 2, 3, 5, 6, 7};
    private static final String[] MODES = {"SPORT", "NORMAL", "ECO"};
    private final HomeRenderer rend = new HomeRenderer();
    private final UiState st = new UiState();
    private android.widget.FrameLayout introBox;
    /** El video solo sale una vez por arranque de la app (no al volver de otras apps). */
    private static boolean introShown;
    private boolean resumed;
    private final Handler h = new Handler(Looper.getMainLooper());
    private int pickSlot = -1;
    private int batteryPct = 100;
    private final Runnable tick = new Runnable() { // from class: com.lancerx.launcher.MainActivity.2
        @Override // java.lang.Runnable
        public void run() {
            MainActivity.this.refresh();
            MainActivity.this.h.postDelayed(this, 500L);
        }
    };
    private final Runnable mediaChanged = new Runnable() { // from class: com.lancerx.launcher.MainActivity.3
        @Override // java.lang.Runnable
        public void run() {
            MainActivity.this.refresh();
        }
    };
    private final BroadcastReceiver batteryRx = new BroadcastReceiver() { // from class: com.lancerx.launcher.MainActivity.4
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            int intExtra = intent.getIntExtra("level", 100);
            int intExtra2 = intent.getIntExtra("scale", 100);
            MainActivity.this.batteryPct = intExtra2 > 0 ? (intExtra * 100) / intExtra2 : 100;
        }
    };

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Prefs.init(this);
        requestWindowFeature(1);
        getWindow().addFlags(128);
        getWindow().setBackgroundDrawableResource(R.color.window_bg);
        this.root = new DashLayout(this, this.rend);
        this.home = new HomeView(this, this.rend, this.st);
        this.home.setListener(this);
        this.car = new CarView(this);
        this.car.setListener(this);
        this.drawer = new AppDrawerView(this, this);
        this.obd = new ObdView(this);
        this.obd.setVisibility(8);
        this.obd.setHost(new ObdView.Host() { // from class: com.lancerx.launcher.MainActivity.1
            @Override // com.lancerx.launcher.ObdView.Host
            public void onObdHome() {
                MainActivity.this.hideObd();
            }

            @Override // com.lancerx.launcher.ObdView.Host
            public void onObdSettings() {
                MainActivity.this.openLauncherSettings();
            }
        });
        this.root.obd = this.obd;
        this.root.home = this.home;
        this.root.car = this.car;
        this.root.drawer = this.drawer;
        this.root.addView(this.home, new FrameLayout.LayoutParams(-1, -1));
        this.root.addView(this.car, new FrameLayout.LayoutParams(10, 10));
        this.root.addView(this.obd, new FrameLayout.LayoutParams(-1, -1));
        this.root.addView(this.drawer, new FrameLayout.LayoutParams(-1, -1));
        MapTiles.get(this);
        MapRoute.init(this);
        if (Designs.bg == null) {
            try {
                android.graphics.BitmapFactory.Options o = new android.graphics.BitmapFactory.Options();
                o.inPreferredConfig = android.graphics.Bitmap.Config.RGB_565;
                java.io.InputStream in = getAssets().open("bg_jdm.webp");
                Designs.bg = android.graphics.BitmapFactory.decodeStream(in, null, o);
                in.close();
            } catch (Throwable ignored) {
            }
        }
        MapTiles.onUpdate = new Runnable() {
            @Override
            public void run() {
                MainActivity.this.home.postInvalidate();
            }
        };
        setContentView(this.root);
        this.lights = new LightsMonitor(this);
        this.lights.setListener(this);
        registerReceiver(this.batteryRx, new IntentFilter("android.intent.action.BATTERY_CHANGED"));
        askPermissionsOnce();
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        this.resumed = true;
        Telemetry.start(this);
        MediaHelper.start(this, this.mediaChanged);
        MediaHelper.retry();
        loadDock();
        applyDesign();
        this.car.applyColor();
        this.car.setAnimating(true);
        if (!introShown) {
            introShown = true;
            if (Prefs.getb(Prefs.INTRO, true)) {
                playIntroVideo();
            }
        }
        this.lights.start();
        this.lights.reloadSources();
        applySystemUi();
        this.h.removeCallbacks(this.tick);
        this.tick.run();
        if (this.obd.getVisibility() == 0) {
            this.obd.setActive(true);
        }
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        this.resumed = false;
        endIntroVideo(false);
        this.h.removeCallbacks(this.tick);
        this.car.setAnimating(false);
        this.obd.setActive(false);
        this.lights.stop();
        Telemetry.save();
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(this.batteryRx);
        } catch (Throwable th) {
        }
        MediaHelper.stop();
    }

    @Override // android.app.Activity
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (this.drawer.isOpen()) {
            this.drawer.close();
        }
        if (this.obd.getVisibility() == 0) {
            hideObd();
        }
        if (this.driveOn) {
            hideDrive();
        }
    }

    /** Video de inicio a pantalla completa; un toque lo salta. */
    private void playIntroVideo() {
        try {
            final android.widget.FrameLayout box = new android.widget.FrameLayout(this);
            box.setBackgroundColor(-16777216);
            final android.widget.VideoView v = new android.widget.VideoView(this);
            box.addView(v, new android.widget.FrameLayout.LayoutParams(-1, -1, android.view.Gravity.CENTER));
            this.root.addView(box, new FrameLayout.LayoutParams(-1, -1));
            this.introBox = box;
            v.setVideoURI(android.net.Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.intro_video));
            v.setOnCompletionListener(new android.media.MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(android.media.MediaPlayer mp) {
                    endIntroVideo(true);
                }
            });
            v.setOnErrorListener(new android.media.MediaPlayer.OnErrorListener() {
                @Override
                public boolean onError(android.media.MediaPlayer mp, int what, int extra) {
                    endIntroVideo(false);
                    return true;
                }
            });
            box.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View view) {
                    endIntroVideo(true);
                }
            });
            v.start();
        } catch (Throwable t) {
            endIntroVideo(false);
        }
    }

    private void endIntroVideo(boolean fade) {
        final android.widget.FrameLayout box = this.introBox;
        if (box == null) {
            return;
        }
        this.introBox = null;
        try {
            ((android.widget.VideoView) box.getChildAt(0)).stopPlayback();
        } catch (Throwable ignored) {
        }
        if (fade) {
            box.animate().alpha(0f).setDuration(450L).withEndAction(new Runnable() {
                @Override
                public void run() {
                    MainActivity.this.root.removeView(box);
                }
            }).start();
        } else {
            this.root.removeView(box);
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (!this.drawer.isOpen()) {
            if (this.obd.getVisibility() != 0) {
                if (this.driveOn) {
                    hideDrive();
                    return;
                }
                return;
            }
            hideObd();
            return;
        }
        this.drawer.close();
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        this.lights.onConfigurationChanged(configuration);
        this.root.requestLayout();
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean z) {
        super.onWindowFocusChanged(z);
        if (z) {
            applySystemUi();
        }
    }

    private void applySystemUi() {
        if (Prefs.getb(Prefs.HIDE_BARS, true)) {
            getWindow().getDecorView().setSystemUiVisibility(Build.VERSION.SDK_INT >= 19 ? 5894 : 1798);
        }
    }

    private void askPermissionsOnce() {
        if (Build.VERSION.SDK_INT >= 23 && !Telemetry.hasLocationPermissionFor(this) && !Prefs.getb("asked_loc", false)) {
            Prefs.put("asked_loc", true);
            try {
                requestPermissions(new String[]{"android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"}, REQ_PERM);
            } catch (Throwable th) {
            }
        }
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        Telemetry.startGps();
        this.lastWeatherTry = 0L;
    }

    /** Último valor OBD del PID si llegó hace menos de 5 s; si no, NaN. */
    private static float obdFresh(int pid) {
        long at = ObdData.at[pid];
        return (at > 0 && android.os.SystemClock.elapsedRealtime() - at < 5000) ? ObdData.v[pid] : Float.NaN;
    }

    private static String f1(float f) {
        return String.format(Locale.US, "%.1f", Float.valueOf(f));
    }

    public void refresh() {
        UiState uiState = this.st;
        boolean bVar = Prefs.getb(Prefs.DEMO, false);
        boolean bVar2 = Prefs.getb(Prefs.UNIT_MPH, false);
        uiState.time = new SimpleDateFormat(DateFormat.is24HourFormat(this) ? "HH:mm" : "h:mm", Locale.getDefault()).format(new Date());
        float speedKmh = bVar ? 85.0f : Telemetry.speedKmh();
        int iVar = Prefs.geti(Prefs.SPEED_MAX, ObdData.HN);
        if (bVar2) {
            speedKmh *= 0.621371f;
        }
        uiState.speed = speedKmh;
        // RPM para el tacómetro: demo, o el último dato OBD si es reciente (menos de 3 s).
        long rpmAge = android.os.SystemClock.elapsedRealtime() - ObdData.at[12];
        uiState.rpm = bVar ? 3400.0f : ((ObdData.at[12] > 0 && rpmAge < 3000) ? ObdData.v[12] : Float.NaN);
        uiState.obdLive = bVar || ObdData.connected;
        uiState.fuel = bVar ? 62.0f : obdFresh(47);
        uiState.coolant = bVar ? 88.0f : obdFresh(5);
        uiState.intake = bVar ? 31.0f : obdFresh(15);
        uiState.volts = bVar ? 14.1f : obdFresh(66);
        uiState.throttle = bVar ? 18.0f : obdFresh(17);
        uiState.speedUnit = bVar2 ? "mph" : "km/h";
        uiState.speedMax = bVar2 ? Math.round((iVar * 0.621371f) / 10.0f) * 10 : iVar;
        uiState.gear = "D";
        uiState.mode = MODES[Math.abs(Prefs.geti(Prefs.MODE_IDX, 0)) % MODES.length];
        uiState.showMode = Prefs.getb(Prefs.SHOW_MODE, true);
        if (bVar) {
            uiState.navActive = true;
            uiState.navTitle = "350 m · Gira a la derecha";
            uiState.navText = "Av. Vallarta";
            uiState.navSub = "23 min · 8.4 km";
            uiState.navApp = "Google Maps";
            uiState.navIcon = null;
        } else {
            uiState.navActive = NavInfo.active;
            uiState.navTitle = NavInfo.title;
            uiState.navText = NavInfo.text;
            uiState.navSub = NavInfo.sub;
            uiState.navApp = NavInfo.appName();
            uiState.navIcon = NavInfo.icon;
        }
        uiState.accent = (Prefs.has(Prefs.NEON_COLOR) && Prefs.getb(Prefs.NEON_ON, true)) ? Prefs.geti(Prefs.NEON_COLOR, 0) & 16777215 : 0;
        String format = new SimpleDateFormat("EEEE d 'de' MMMM", Locale.getDefault()).format(new Date());
        if (format.length() > 0) {
            format = Character.toLowerCase(format.charAt(0)) + format.substring(1);
        }
        uiState.date = format;
        uiState.bt = btOn();
        uiState.wifi = wifiOn();
        uiState.mobile = mobileOn();
        uiState.battery = this.batteryPct;
        if (bVar) {
            uiState.wTemp = "22°C";
            uiState.wCity = "Guadalajara";
            uiState.wDesc = "Soleado";
            uiState.wIcon = 0;
        } else if (!Float.isNaN(Weather.tempC)) {
            uiState.wTemp = Math.round(Weather.tempC) + "°C";
            uiState.wCity = Weather.city.length() > 0 ? Weather.city : Prefs.gets(Prefs.W_CITY, "Guadalajara");
            uiState.wDesc = Weather.describe(Weather.code, Weather.isDay);
            uiState.wIcon = Weather.icon(Weather.code, Weather.isDay);
        } else {
            uiState.wTemp = "--°C";
            uiState.wCity = Prefs.gets(Prefs.W_CITY, "Guadalajara");
            uiState.wDesc = Weather.shortErr.length() > 0 ? Weather.shortErr : "Sin datos";
            uiState.wIcon = 2;
        }
        uiState.outTemp = uiState.wTemp;
        long currentTimeMillis = System.currentTimeMillis();
        long j = currentTimeMillis - Weather.updatedAt;
        if (!bVar) {
            if (currentTimeMillis - this.lastWeatherTry > (Float.isNaN(Weather.tempC) ? 60000L : 1200000L) && j > 600000) {
                this.lastWeatherTry = currentTimeMillis;
                Weather.refresh(this, null);
            }
        }
        if (bVar) {
            uiState.mTitle = "Higher";
            uiState.mArtist = "The Weeknd";
            uiState.mSrcKind = 1;
            uiState.mPlaying = true;
            uiState.mArt = null;
            uiState.mSrcIcon = null;
        } else if (MediaHelper.hasSession) {
            uiState.mTitle = MediaHelper.title;
            uiState.mArtist = MediaHelper.artist;
            uiState.mArt = MediaHelper.art;
            uiState.mPlaying = MediaHelper.playing;
            uiState.mSrcKind = MediaHelper.pkg.startsWith("com.spotify") ? 1 : 2;
            uiState.mSrcIcon = uiState.mSrcKind == 2 ? MediaHelper.appIcon : null;
        } else {
            uiState.mTitle = MediaHelper.hasAccess ? "Sin reproducción" : "Toca para activar";
            uiState.mArtist = MediaHelper.hasAccess ? "Abre tu app de música" : "música en el launcher";
            uiState.mArt = null;
            uiState.mSrcKind = 0;
            uiState.mSrcIcon = null;
            uiState.mPlaying = false;
        }
        if (bVar) {
            uiState.statVal = new String[]{"12.4", "328", "92", "13.8"};
            uiState.statUnit = new String[]{"km/l", "km", "°C", "V"};
        } else {
            float avgKmpl = Telemetry.avgKmpl();
            float f = Telemetry.tripKm * (bVar2 ? 0.621371f : 1.0f);
            String[] strArr = new String[4];
            strArr[0] = Float.isNaN(avgKmpl) ? "--" : f1(avgKmpl);
            strArr[1] = f >= 100.0f ? Integer.toString(Math.round(f)) : f1(f);
            strArr[2] = Float.isNaN(Telemetry.coolantC) ? "--" : Integer.toString(Math.round(Telemetry.coolantC));
            strArr[3] = Float.isNaN(Telemetry.batteryV) ? "--" : f1(Telemetry.batteryV);
            uiState.statVal = strArr;
            String[] strArr2 = new String[4];
            strArr2[0] = "km/l";
            strArr2[1] = bVar2 ? "mi" : "km";
            strArr2[2] = "°C";
            strArr2[3] = "V";
            uiState.statUnit = strArr2;
        }
        uiState.page = (this.drawer == null || !this.drawer.isOpen()) ? 0 : 1;
        this.home.invalidate();
    }

    private boolean btOn() {
        try {
            BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
            if (defaultAdapter != null) {
                return defaultAdapter.isEnabled();
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    private boolean wifiOn() {
        try {
            WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService("wifi");
            if (wifiManager != null) {
                if (wifiManager.isWifiEnabled()) {
                    return true;
                }
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    private boolean mobileOn() {
        try {
            NetworkInfo networkInfo = ((ConnectivityManager) getSystemService("connectivity")).getNetworkInfo(0);
            if (networkInfo != null) {
                if (networkInfo.isConnected()) {
                    return true;
                }
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    private void loadDock() {
        PackageManager packageManager = getPackageManager();
        boolean bVar = Prefs.getb(Prefs.REAL_ICONS, true);
        for (int i = 0; i < 7; i++) {
            UiState.Item item = this.st.dock[i];
            item.kind = SLOT_KIND[i];
            item.label = DEF_LABEL[i];
            item.icon = null;
            String sVar = Prefs.gets(Prefs.DOCK + i, "");
            if (sVar.length() > 0) {
                try {
                    item.label = packageManager.getApplicationLabel(packageManager.getApplicationInfo(sVar, 0)).toString();
                    item.icon = AppIcons.rounded(packageManager.getApplicationIcon(sVar), 128);
                    item.kind = -1;
                } catch (Throwable th) {
                    Prefs.put(Prefs.DOCK + i, "");
                }
            }
            if (bVar && DEF_PKG[i] != null) {
                try {
                    item.icon = AppIcons.rounded(packageManager.getApplicationIcon(DEF_PKG[i]), 128);
                } catch (Throwable th2) {
                }
            }
        }
    }

    private void launchSlot(int i) {
        String sVar = Prefs.gets(Prefs.DOCK + i, "");
        if (sVar.length() <= 0) {
            switch (i) {
                case ObdUi.TAB_CHARTS /* 3 */:
                    startSafe(new Intent("android.intent.action.DIAL"), "Teléfono");
                    break;
                case ObdUi.TAB_LOG /* 4 */:
                    startSafe(new Intent("android.media.action.STILL_IMAGE_CAMERA"), "Cámara — mantén pulsado para elegir tu app");
                    break;
                case ObdUi.TAB_CONFIG /* 5 */:
                    startSafe(new Intent("android.settings.SETTINGS"), "Configuración");
                    break;
                default:
                    launchPackage(DEF_PKG[i], DEF_LABEL[i]);
                    break;
            }
        }
        launchPackage(sVar, DEF_LABEL[i]);
    }

    private void launchPackage(String str, String str2) {
        Intent launchIntentForPackage = getPackageManager().getLaunchIntentForPackage(str);
        if (launchIntentForPackage != null) {
            launchIntentForPackage.addFlags(270532608);
            try {
                startActivity(launchIntentForPackage);
                return;
            } catch (Throwable th) {
                toast("No se pudo abrir " + str2);
                return;
            }
        }
        toast(str2 + " no está instalado");
    }

    public void startSafe(Intent intent, String str) {
        intent.addFlags(268435456);
        try {
            startActivity(intent);
        } catch (Throwable th) {
            toast("No hay app para: " + str);
        }
    }

    private void toast(String str) {
        Toast.makeText(this, str, 0).show();
    }

    private void openDrawer(boolean z, int i) {
        this.pickSlot = i;
        this.drawer.open(z, z ? "Elige la app para \"" + DEF_LABEL[i] + "\"" : "Aplicaciones");
        this.st.page = 2;
        this.home.invalidate();
    }

    private void applyDesign() {
        // Tema único EvoX: 1 = Multimedia, 2 = Navegación
        int max = Prefs.geti(Prefs.DESIGN, 1) == 2 ? 2 : 1;
        if (this.driveOn) {
            hideDrive();
        }
        if (this.rend.design != max) {
            this.rend.design = max;
            this.root.requestLayout();
            this.home.invalidate();
        }
    }

    private void showDrive() {
        if (this.drawer.isOpen()) {
            this.drawer.close();
        }
        this.driveOn = true;
        this.rend.drive = true;
        this.st.page = 1;
        this.root.requestLayout();
        this.home.invalidate();
        refresh();
    }

    private void hideDrive() {
        this.driveOn = false;
        this.rend.drive = false;
        this.st.page = 0;
        this.root.requestLayout();
        this.home.invalidate();
        refresh();
    }

    private boolean inMultiWindow() {
        try {
            return ((Boolean) Activity.class.getMethod("isInMultiWindowMode", new Class[0]).invoke(this, new Object[0])).booleanValue();
        } catch (Throwable th) {
            return false;
        }
    }

    private void startSplit() {
        String preferred = NavInfo.preferred(this);
        final Intent launchIntentForPackage = getPackageManager().getLaunchIntentForPackage(preferred);
        if (launchIntentForPackage != null) {
            launchIntentForPackage.addFlags(268439552);
            if (!inMultiWindow()) {
                if (Build.VERSION.SDK_INT >= 24) {
                    if (!SplitService.isRunning()) {
                        if (!SplitService.enable(this)) {
                            toast("Activa la ayuda de pantalla dividida en Ajustes del launcher → Mapa.");
                            openLauncherSettings();
                            return;
                        } else {
                            toast("Ayuda de pantalla dividida activada. Toca otra vez en unos segundos.");
                            return;
                        }
                    }
                    if (SplitService.toggleSplit()) {
                        this.h.postDelayed(new Runnable() { // from class: com.lancerx.launcher.MainActivity.5
                            @Override // java.lang.Runnable
                            public void run() {
                                MainActivity.this.startSafe(launchIntentForPackage, "el mapa");
                            }
                        }, 1100L);
                        return;
                    } else {
                        toast("Este sistema no permitió dividir la pantalla. Abro el mapa completo.");
                        launchPackage(preferred, "el mapa");
                        return;
                    }
                }
                toast("Esta pantalla no tiene pantalla dividida (requiere Android 7). Abro el mapa completo.");
                launchPackage(preferred, "el mapa");
                return;
            }
            startSafe(launchIntentForPackage, "el mapa");
            return;
        }
        toast("No está instalada la app de mapas");
    }

    private void showObd() {
        if (this.drawer.isOpen()) {
            this.drawer.close();
        }
        this.home.setVisibility(8);
        this.car.setVisibility(8);
        this.obd.setVisibility(0);
        this.obd.setActive(true);
    }

    public void hideObd() {
        this.obd.setActive(false);
        this.obd.setVisibility(8);
        this.home.setVisibility(0);
        this.car.setVisibility(0);
        this.car.setAnimating(true);
        refresh();
    }

    public void openLauncherSettings() {
        startActivity(new Intent(this, (Class<?>) SettingsActivity.class));
    }

    @Override // com.lancerx.launcher.HomeView.Listener
    public void onHit(int i, boolean z) {
        if (i >= 0 && i < 7) {
            if (!z) {
                launchSlot(i);
                return;
            } else {
                openDrawer(true, i);
                return;
            }
        }
        switch (i) {
            case 100:
                if (!z) {
                    this.drawer.close();
                    if (this.driveOn) {
                        hideDrive();
                        break;
                    }
                } else {
                    openLauncherSettings();
                    break;
                }
                break;
            case HomeRenderer.HIT_CLOCK /* 101 */:
            case HomeRenderer.HIT_TITLE /* 124 */:
                if (z) {
                    openLauncherSettings();
                    break;
                }
                break;
            case 110:
                if (!z) {
                    MediaHelper.prev();
                    break;
                }
                break;
            case 111:
                if (!z) {
                    MediaHelper.playPause();
                    break;
                }
                break;
            case 112:
                if (!z) {
                    MediaHelper.next();
                    break;
                }
                break;
            case 113:
                if (!z) {
                    if (!MediaHelper.hasAccess && !MediaHelper.hasSession && !Prefs.getb(Prefs.DEMO, false)) {
                        Intent intent = new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
                        if (getPackageManager().resolveActivity(intent, 0) == null) {
                            openLauncherSettings();
                            break;
                        } else {
                            startSafe(intent, "Acceso a notificaciones");
                            break;
                        }
                    } else if (MediaHelper.pkg.length() > 0 && getPackageManager().getLaunchIntentForPackage(MediaHelper.pkg) != null) {
                        launchPackage(MediaHelper.pkg, "la app de música");
                        break;
                    } else {
                        launchPackage("com.spotify.music", "Spotify");
                        break;
                    }
                }
                break;
            case 120:
                if (!z) {
                    this.lastWeatherTry = 0L;
                    Weather.updatedAt = 0L;
                    toast("Actualizando clima…");
                    break;
                } else {
                    openLauncherSettings();
                    break;
                }
            case 121:
                if (!z) {
                    showObd();
                    break;
                } else {
                    Telemetry.resetTrip();
                    toast("Viaje reiniciado");
                    break;
                }
            case 122:
                if (!z) {
                    Prefs.put(Prefs.UNIT_MPH, Prefs.getb(Prefs.UNIT_MPH, false) ? false : true);
                    break;
                } else {
                    openLauncherSettings();
                    break;
                }
            case HomeRenderer.HIT_MODE /* 123 */:
                if (!z) {
                    Prefs.put(Prefs.MODE_IDX, (Prefs.geti(Prefs.MODE_IDX, 0) + 1) % MODES.length);
                    break;
                }
                break;
            case HomeRenderer.HIT_STATUS /* 125 */:
                if (!z) {
                    startSafe(new Intent("android.settings.SETTINGS"), "Configuración");
                    break;
                } else {
                    openLauncherSettings();
                    break;
                }
            case HomeRenderer.HIT_APPS /* 130 */:
                if (!z) {
                    openDrawer(false, -1);
                    break;
                } else {
                    openLauncherSettings();
                    break;
                }
            case 150:
                if (!z) {
                    startActivity(new Intent(this, MapSearchActivity.class));
                } else {
                    launchPackage(NavInfo.preferred(this), "el mapa");
                }
                break;
            case 160:
            case 161:
                Prefs.put(Prefs.DESIGN, i == 161 ? 2 : 1);
                applyDesign();
                break;
            case 153:
                if (!z) {
                    startActivity(new Intent(this, MapActivity.class));
                } else {
                    launchPackage(NavInfo.preferred(this), "el mapa");
                }
                break;
            case 151:
                MapRoute.clear();
                this.home.invalidate();
                break;
            case 152:
                Prefs.put(Prefs.NAV_VOICE, !Prefs.getb(Prefs.NAV_VOICE, true));
                this.home.invalidate();
                break;
            case HomeRenderer.HIT_NAV_OPEN /* 140 */:
                if (!z) {
                    launchPackage(NavInfo.preferred(this), "el mapa");
                    break;
                }
                break;
            case HomeRenderer.HIT_NAV_SPLIT /* 141 */:
                if (!z) {
                    startSplit();
                    break;
                }
                break;
            case HomeView.HIT_SWIPE_LEFT /* 200 */:
                if (!this.drawer.isOpen()) {
                    showObd();
                    break;
                }
                break;
            case HomeView.HIT_SWIPE_RIGHT /* 201 */:
                if (!this.drawer.isOpen() && this.driveOn) {
                    hideDrive();
                    break;
                }
                break;
        }
        refresh();
    }

    @Override // com.lancerx.launcher.CarView.Listener
    public void onCarTap() {
        this.lights.toggleOverride();
    }

    @Override // com.lancerx.launcher.CarView.Listener
    public void onCarLongPress() {
        openLauncherSettings();
    }

    @Override // com.lancerx.launcher.LightsMonitor.Listener
    public void onLightsChanged(boolean z) {
        this.car.setLights(z);
    }

    @Override // com.lancerx.launcher.AppDrawerView.Callback
    public void onAppChosen(AppDrawerView.App app, boolean z) {
        if (z && this.pickSlot >= 0) {
            Prefs.put(Prefs.DOCK + this.pickSlot, app.pkg);
            loadDock();
            refresh();
            return;
        }
        Intent intent = new Intent("android.intent.action.MAIN");
        intent.addCategory("android.intent.category.LAUNCHER");
        intent.setComponent(new ComponentName(app.pkg, app.cls));
        intent.addFlags(270532608);
        try {
            startActivity(intent);
        } catch (Throwable th) {
            toast("No se pudo abrir " + app.label);
        }
    }

    @Override // com.lancerx.launcher.AppDrawerView.Callback
    public void onReset() {
        if (this.pickSlot >= 0) {
            Prefs.put(Prefs.DOCK + this.pickSlot, "");
            loadDock();
            refresh();
        }
    }

    @Override // com.lancerx.launcher.AppDrawerView.Callback
    public void onClosed() {
        this.st.page = this.driveOn ? 1 : 0;
        this.home.invalidate();
    }
}
