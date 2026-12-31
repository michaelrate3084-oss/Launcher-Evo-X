package com.lancerx.launcher;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

public final class Prefs {
    public static final String INTRO = "intro";
    public static final String INTRO_SOUND = "intro_sound";
    public static final String NAV_VOICE = "nav_voice";
    public static final String ECO = "eco";
    public static final String ACT_OFF = "act_off";
    public static final String ACT_ON = "act_on";
    public static final String AUTO_TIER = "auto_tier";
    public static final String BR_OFF = "br_off";
    public static final String BR_ON = "br_on";
    public static final String CAR_COLOR = "car_color";
    public static final String CAR_H = "car_h";
    public static final String CAR_S = "car_s";
    public static final String CAR_V = "car_v";
    public static final String DEMO = "demo";
    public static final String DESIGN = "design";
    public static final String DOCK = "dock2_";
    public static final String HIDE_BARS = "hide_bars";
    public static final String KEY_NAME = "key_name";
    public static final String KEY_ON = "key_on";
    public static final String LIGHTS_MODE = "lights_mode";
    public static final String LS_BCAST = "ls_bcast";
    public static final String LS_BRIGHT = "ls_bright";
    public static final String LS_KEY = "ls_key";
    public static final String LS_NIGHT = "ls_night";
    public static final String LS_TIME = "ls_time";
    public static final String MODE_IDX = "mode_idx";
    public static final String MUSIC_ACTIONS = "music_actions";
    public static final String NAV_APP = "nav_app";
    public static final String NEON_COLOR = "neon_color";
    public static final String NEON_LEVEL = "neon_level";
    public static final String NEON_MODE = "neon_mode";
    public static final String NEON_ON = "neon_on";
    public static final String NEON_SPEED = "neon_speed";
    public static final String OBD_MAC = "obd_mac";
    public static final String OBD_ON = "obd_on";
    public static final String QUALITY = "car_quality";
    public static final String REAL_ICONS = "real_icons";
    public static final String ROT_MODE = "rot_mode";
    public static final String ROT_STEP = "rot_step";
    public static final String SHOW_MODE = "show_mode";
    public static final String SPEED_MAX = "speed_max";
    public static final String SPIN_PERIOD = "spin_period";
    public static final String SWAY_AMP = "sway_amp";
    public static final String SWAY_PERIOD = "sway_period";
    public static final String SYS_OFF = "sys_off";
    public static final String SYS_ON = "sys_on";
    public static final String TIME_OFF = "time_off";
    public static final String TIME_ON = "time_on";
    public static final String TRIP_KM = "trip_km";
    public static final String TRIP_L = "trip_l";
    public static final String UNIT_MPH = "unit_mph";
    public static final String W_CITY = "w_city";
    public static final String W_LAT = "w_lat";
    public static final String W_LON = "w_lon";
    public static final String W_MANUAL = "w_manual";
    private static SharedPreferences sp;
    public static final String[] COLOR_NAMES = {"Original", "Rojo", "Naranja", "Amarillo", "Verde", "Azul", "Celeste", "Morado", "Rosa", "Blanco", "Grafito", "Negro"};
    public static final int[] COLOR_RGB = {0, 13371405, 15885837, 15908621, 1743155, 868569, 2796262, 8005311, 15089804, 15592946, 4474960, 986898};
    public static final String[] NEON_NAMES = {"Azul", "Celeste", "Verde", "Rojo", "Rosa", "Morado", "Naranja", "Amarillo", "Blanco", "Cian"};
    public static final int[] NEON_RGB = {1986815, 3978495, 2162522, 16719405, 16727240, 10501375, 16742420, 16770580, 16777215, 1376230};

    private Prefs() {
    }

    public static void init(Context context) {
        if (sp == null) {
            sp = context.getApplicationContext().getSharedPreferences("cfg", 0);
        }
    }

    public static SharedPreferences sp() {
        return sp;
    }

    public static boolean has(String str) {
        return sp.contains(str);
    }

    public static int geti(String str, int i) {
        return sp.getInt(str, i);
    }

    public static float getf(String str, float f) {
        return sp.getFloat(str, f);
    }

    public static boolean getb(String str, boolean z) {
        return sp.getBoolean(str, z);
    }

    public static String gets(String str, String str2) {
        return sp.getString(str, str2);
    }

    public static void put(String str, int i) {
        sp.edit().putInt(str, i).apply();
    }

    public static void put(String str, float f) {
        sp.edit().putFloat(str, f).apply();
    }

    public static void put(String str, boolean z) {
        sp.edit().putBoolean(str, z).apply();
    }

    public static void put(String str, String str2) {
        sp.edit().putString(str, str2).apply();
    }

    public static int carColor() {
        return geti(CAR_COLOR, 0);
    }

    public static int hsvToRgb(float f, float f2, float f3) {
        return Color.HSVToColor(new float[]{f, f2, f3}) & 16777215;
    }
}
