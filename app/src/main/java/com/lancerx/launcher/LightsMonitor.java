package com.lancerx.launcher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import com.lancerx.launcher.gfx.CarRenderer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public final class LightsMonitor {
    private Boolean bcastState;
    private final Context ctx;
    private boolean lastAuto;
    private boolean lastResult;
    private Listener listener;
    private boolean night;
    private Boolean override;
    private boolean polling;
    private boolean started;
    private final Handler h = new Handler(Looper.getMainLooper());
    private int brightness = -1;
    private String keyValue = "";
    private String lastBroadcast = "—";
    private int sysVal = -1;
    private String sysPath = "";
    private String propValue = "";
    private final List<String> log = new ArrayList();
    private final SimpleDateFormat tf = new SimpleDateFormat("HH:mm:ss", Locale.US);
    private final ContentObserver obs = new ContentObserver(this.h) { // from class: com.lancerx.launcher.LightsMonitor.1
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            int i = LightsMonitor.this.brightness;
            LightsMonitor.this.readBrightness();
            if (i != LightsMonitor.this.brightness) {
                LightsMonitor.this.note("brillo " + i + " → " + LightsMonitor.this.brightness);
            }
            LightsMonitor.this.evaluate(false);
        }
    };
    private final ContentObserver keyObs = new ContentObserver(this.h) { // from class: com.lancerx.launcher.LightsMonitor.2
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            String str = LightsMonitor.this.keyValue;
            LightsMonitor.this.readKey();
            if (!str.equals(LightsMonitor.this.keyValue)) {
                LightsMonitor.this.note("clave '" + Prefs.gets(Prefs.KEY_NAME, "") + "': " + str + " → " + LightsMonitor.this.keyValue);
            }
            LightsMonitor.this.evaluate(false);
        }
    };
    private final BroadcastReceiver cfgRx = new BroadcastReceiver() { // from class: com.lancerx.launcher.LightsMonitor.3
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            boolean z = LightsMonitor.this.night;
            LightsMonitor.this.readNight();
            if (z != LightsMonitor.this.night) {
                LightsMonitor.this.note("modo nocturno del sistema → " + (LightsMonitor.this.night ? "SÍ" : "NO"));
            }
            LightsMonitor.this.evaluate(false);
        }
    };
    private final BroadcastReceiver bcastRx = new BroadcastReceiver() { // from class: com.lancerx.launcher.LightsMonitor.4
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action != null) {
                StringBuilder sb = new StringBuilder();
                Bundle extras = intent.getExtras();
                if (extras != null) {
                    for (String str : extras.keySet()) {
                        sb.append(' ').append(str).append('=').append(String.valueOf(extras.get(str)));
                    }
                }
                LightsMonitor.this.lastBroadcast = action + (sb.length() > 0 ? " {" + sb.toString().trim() + "}" : "");
                if (LightsMonitor.contains(Prefs.gets(Prefs.ACT_ON, ""), action)) {
                    LightsMonitor.this.bcastState = Boolean.TRUE;
                } else if (LightsMonitor.contains(Prefs.gets(Prefs.ACT_OFF, ""), action)) {
                    LightsMonitor.this.bcastState = Boolean.FALSE;
                }
                LightsMonitor.this.note("broadcast " + LightsMonitor.this.lastBroadcast);
                LightsMonitor.this.evaluate(false);
            }
        }
    };
    private final Runnable tick = new Runnable() { // from class: com.lancerx.launcher.LightsMonitor.5
        @Override // java.lang.Runnable
        public void run() {
            if (LightsMonitor.this.started) {
                LightsMonitor.this.readSys();
                LightsMonitor.this.readKeyFast();
                LightsMonitor.this.pollProp();
                LightsMonitor.this.evaluate(false);
                LightsMonitor.this.h.postDelayed(this, 2000L);
            }
        }
    };

    public interface Listener {
        void onLightsChanged(boolean z);
    }

    public LightsMonitor(Context context) {
        this.ctx = context.getApplicationContext();
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void start() {
        if (!this.started) {
            this.started = true;
            readNight();
            readBrightness();
            readSys();
            readKey();
            this.ctx.getContentResolver().registerContentObserver(Settings.System.getUriFor("screen_brightness"), false, this.obs);
            this.ctx.registerReceiver(this.cfgRx, new IntentFilter("android.intent.action.CONFIGURATION_CHANGED"));
            reloadSources();
            this.h.postDelayed(this.tick, 2000L);
            evaluate(true);
        }
    }

    public void stop() {
        if (this.started) {
            this.started = false;
            this.h.removeCallbacks(this.tick);
            try {
                this.ctx.getContentResolver().unregisterContentObserver(this.obs);
            } catch (Throwable th) {
            }
            try {
                this.ctx.getContentResolver().unregisterContentObserver(this.keyObs);
            } catch (Throwable th2) {
            }
            try {
                this.ctx.unregisterReceiver(this.cfgRx);
            } catch (Throwable th3) {
            }
            try {
                this.ctx.unregisterReceiver(this.bcastRx);
            } catch (Throwable th4) {
            }
        }
    }

    public void reloadSources() {
        int i;
        int i2 = 0;
        try {
            this.ctx.unregisterReceiver(this.bcastRx);
        } catch (Throwable th) {
        }
        try {
            this.ctx.getContentResolver().unregisterContentObserver(this.keyObs);
        } catch (Throwable th2) {
        }
        IntentFilter intentFilter = new IntentFilter();
        Iterator<String> it = split(Prefs.gets(Prefs.ACT_ON, "")).iterator();
        while (true) {
            i = i2;
            if (!it.hasNext()) {
                break;
            }
            intentFilter.addAction(it.next());
            i2 = i + 1;
        }
        Iterator<String> it2 = split(Prefs.gets(Prefs.ACT_OFF, "")).iterator();
        while (it2.hasNext()) {
            intentFilter.addAction(it2.next());
            i++;
        }
        if (i > 0) {
            try {
                this.ctx.registerReceiver(this.bcastRx, intentFilter);
            } catch (Throwable th3) {
            }
        }
        String trim = Prefs.gets(Prefs.KEY_NAME, "").trim();
        if (trim.length() > 0) {
            try {
                this.ctx.getContentResolver().registerContentObserver(Settings.System.getUriFor(trim), false, this.keyObs);
                this.ctx.getContentResolver().registerContentObserver(Settings.Global.getUriFor(trim), false, this.keyObs);
                this.ctx.getContentResolver().registerContentObserver(Settings.Secure.getUriFor(trim), false, this.keyObs);
            } catch (Throwable th4) {
            }
        }
        readKey();
        evaluate(true);
    }

    public void onConfigurationChanged(Configuration configuration) {
        boolean z = this.night;
        readNight();
        if (z != this.night) {
            note("modo nocturno del sistema → " + (this.night ? "SÍ" : "NO"));
        }
        evaluate(false);
    }

    public void readNight() {
        this.night = (this.ctx.getResources().getConfiguration().uiMode & 48) == 32;
    }

    public void readBrightness() {
        try {
            this.brightness = Settings.System.getInt(this.ctx.getContentResolver(), "screen_brightness");
        } catch (Throwable th) {
            this.brightness = -1;
        }
    }

    public void readKey() {
        String trim = Prefs.gets(Prefs.KEY_NAME, "").trim();
        this.keyValue = "";
        if (trim.length() != 0) {
            if (!trim.startsWith("prop:")) {
                if (trim.startsWith("sysfs:")) {
                    String readFile = SysProbe.readFile(trim.substring(6));
                    if (readFile == null) {
                        readFile = "";
                    }
                    this.keyValue = readFile;
                    return;
                }
                String str = null;
                try {
                    str = Settings.System.getString(this.ctx.getContentResolver(), trim);
                } catch (Throwable th) {
                }
                if (str == null) {
                    try {
                        str = Settings.Global.getString(this.ctx.getContentResolver(), trim);
                    } catch (Throwable th2) {
                    }
                }
                if (str == null) {
                    try {
                        str = Settings.Secure.getString(this.ctx.getContentResolver(), trim);
                    } catch (Throwable th3) {
                    }
                }
                if (str == null) {
                    str = "";
                }
                this.keyValue = str;
                return;
            }
            this.keyValue = this.propValue;
        }
    }

    public void readKeyFast() {
        String trim = Prefs.gets(Prefs.KEY_NAME, "").trim();
        if (trim.startsWith("sysfs:")) {
            String str = this.keyValue;
            readKey();
            if (!str.equals(this.keyValue)) {
                note("archivo '" + trim + "': " + str + " → " + this.keyValue);
            }
        }
    }

    public void pollProp() {
        final String trim = Prefs.gets(Prefs.KEY_NAME, "").trim();
        if (trim.startsWith("prop:") && !this.polling) {
            this.polling = true;
            new Thread(new Runnable() { // from class: com.lancerx.launcher.LightsMonitor.6
                @Override // java.lang.Runnable
                public void run() {
                    final String str = SysProbe.getprop(trim.substring(5));
                    LightsMonitor.this.h.post(new Runnable() { // from class: com.lancerx.launcher.LightsMonitor.6.1
                        @Override // java.lang.Runnable
                        public void run() {
                            LightsMonitor.this.polling = false;
                            if (!str.equals(LightsMonitor.this.propValue)) {
                                LightsMonitor.this.note("propiedad '" + trim + "': " + LightsMonitor.this.propValue + " → " + str);
                                LightsMonitor.this.propValue = str;
                                LightsMonitor.this.readKey();
                                LightsMonitor.this.evaluate(false);
                            }
                        }
                    });
                }
            }, "getprop").start();
        }
    }

    private static boolean closerToOn(int i, int i2, int i3) {
        return i >= 0 && i2 >= 0 && i3 >= 0 && Math.abs(i2 - i3) >= 2 && Math.abs(i - i2) < Math.abs(i - i3);
    }

    private boolean brightnessSays() {
        return closerToOn(this.brightness, Prefs.geti(Prefs.BR_ON, -1), Prefs.geti(Prefs.BR_OFF, -1)) || closerToOn(this.sysVal, Prefs.geti(Prefs.SYS_ON, -1), Prefs.geti(Prefs.SYS_OFF, -1));
    }

    public void calibrate(boolean z) {
        readBrightness();
        readSys();
        Prefs.put(z ? Prefs.BR_ON : Prefs.BR_OFF, this.brightness);
        Prefs.put(z ? Prefs.SYS_ON : Prefs.SYS_OFF, this.sysVal);
        reloadSources();
    }

    public void clearCalibration() {
        Prefs.put(Prefs.BR_ON, -1);
        Prefs.put(Prefs.BR_OFF, -1);
        Prefs.put(Prefs.SYS_ON, -1);
        Prefs.put(Prefs.SYS_OFF, -1);
        reloadSources();
    }

    public void readSys() {
        String[] strArr = new String[1];
        int readBacklight = SysProbe.readBacklight(strArr);
        if (readBacklight != this.sysVal && this.sysVal >= 0 && readBacklight >= 0) {
            note("backlight del sistema " + this.sysVal + " → " + readBacklight);
        }
        this.sysVal = readBacklight;
        if (strArr[0] != null) {
            this.sysPath = strArr[0];
        }
    }

    private boolean timeSays() {
        int iVar = Prefs.geti(Prefs.TIME_ON, 1140);
        int iVar2 = Prefs.geti(Prefs.TIME_OFF, CarRenderer.N);
        Calendar calendar = Calendar.getInstance();
        int i = calendar.get(12) + (calendar.get(11) * 60);
        return iVar <= iVar2 ? i >= iVar && i < iVar2 : i >= iVar || i < iVar2;
    }

    private boolean auto() {
        if (Prefs.getb(Prefs.LS_NIGHT, true) && this.night) {
            return true;
        }
        if (Prefs.getb(Prefs.LS_BRIGHT, true) && brightnessSays()) {
            return true;
        }
        if (Prefs.getb(Prefs.LS_BCAST, true) && this.bcastState != null && this.bcastState.booleanValue()) {
            return true;
        }
        if (Prefs.getb(Prefs.LS_KEY, true)) {
            String trim = Prefs.gets(Prefs.KEY_ON, "").trim();
            if (trim.length() > 0 && this.keyValue.trim().equals(trim)) {
                return true;
            }
        }
        return Prefs.getb(Prefs.LS_TIME, false) && timeSays();
    }

    public boolean isOn() {
        int iVar = Prefs.geti(Prefs.LIGHTS_MODE, 0);
        if (iVar == 1) {
            return true;
        }
        if (iVar == 2) {
            return false;
        }
        return this.override != null ? this.override.booleanValue() : auto();
    }

    public void toggleOverride() {
        if (Prefs.geti(Prefs.LIGHTS_MODE, 0) != 0) {
            Prefs.put(Prefs.LIGHTS_MODE, 0);
        }
        this.override = Boolean.valueOf(isOn() ? false : true);
        note("toque en el auto → luces " + (this.override.booleanValue() ? "ON" : "OFF"));
        evaluate(true);
    }

    public void evaluate(boolean z) {
        boolean auto = auto();
        if (auto != this.lastAuto) {
            this.lastAuto = auto;
            this.override = null;
        }
        boolean isOn = isOn();
        if (z || isOn != this.lastResult) {
            this.lastResult = isOn;
            if (this.listener != null) {
                this.listener.onLightsChanged(isOn);
            }
        }
    }

    public void note(String str) {
        synchronized (this.log) {
            this.log.add(0, this.tf.format(new Date()) + "  " + str);
            while (this.log.size() > 8) {
                this.log.remove(this.log.size() - 1);
            }
        }
    }

    public int currentBrightness() {
        readBrightness();
        return this.brightness;
    }

    public String diagnostics() {
        readNight();
        readBrightness();
        readSys();
        readKey();
        StringBuilder sb = new StringBuilder();
        sb.append("Resultado: luces ").append(isOn() ? "ENCENDIDAS" : "apagadas").append('\n');
        sb.append("• Modo nocturno del sistema: ").append(this.night ? "SÍ" : "no").append('\n');
        sb.append("• Brillo de pantalla: ").append(this.brightness).append("/255");
        int iVar = Prefs.geti(Prefs.BR_ON, -1);
        int iVar2 = Prefs.geti(Prefs.BR_OFF, -1);
        sb.append((iVar < 0 || iVar2 < 0) ? "  (sin calibrar)" : "  (calibrado: luces " + iVar + " / sin luces " + iVar2 + ")").append('\n');
        sb.append("• Backlight real del sistema: ").append(this.sysVal >= 0 ? this.sysVal + "  (" + this.sysPath + ")" : "no se puede leer en esta unidad");
        int iVar3 = Prefs.geti(Prefs.SYS_ON, -1);
        int iVar4 = Prefs.geti(Prefs.SYS_OFF, -1);
        if (this.sysVal >= 0) {
            sb.append((iVar3 < 0 || iVar4 < 0) ? "  (sin calibrar)" : "  (calibrado: " + iVar3 + " / " + iVar4 + ")");
        }
        sb.append('\n');
        sb.append("• Último broadcast: ").append(this.lastBroadcast).append('\n');
        String trim = Prefs.gets(Prefs.KEY_NAME, "").trim();
        if (trim.length() > 0) {
            sb.append("• Clave '").append(trim).append("': ").append(this.keyValue.length() == 0 ? "(vacía)" : this.keyValue).append('\n');
        }
        sb.append("\nÚltimos cambios detectados:\n");
        synchronized (this.log) {
            if (this.log.isEmpty()) {
                sb.append("(ninguno todavía — enciende/apaga las luces del auto)");
            }
            Iterator<String> it = this.log.iterator();
            while (it.hasNext()) {
                sb.append(it.next()).append('\n');
            }
        }
        return sb.toString();
    }

    private static List<String> split(String str) {
        ArrayList arrayList = new ArrayList();
        if (str != null) {
            for (String str2 : str.split("[,;\\s]+")) {
                if (str2.trim().length() > 0) {
                    arrayList.add(str2.trim());
                }
            }
        }
        return arrayList;
    }

    public static boolean contains(String str, String str2) {
        Iterator<String> it = split(str).iterator();
        while (it.hasNext()) {
            if (it.next().equals(str2)) {
                return true;
            }
        }
        return false;
    }
}
