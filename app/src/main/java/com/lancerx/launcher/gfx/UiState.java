package com.lancerx.launcher.gfx;

import android.graphics.Bitmap;
import com.lancerx.launcher.ObdData;

public final class UiState {
    public int accent;
    public boolean bt;
    public Bitmap mArt;
    public boolean mPlaying;
    public Bitmap mSrcIcon;
    public int mSrcKind;
    public boolean mobile;
    public boolean navActive;
    public Bitmap navIcon;
    public float speed;
    /** RPM del motor (OBD); NaN si no hay dato reciente. */
    public float rpm = Float.NaN;
    /** Datos OBD para el tema "Tacómetro rojo" (NaN = sin dato). */
    public boolean obdLive;
    public float fuel = Float.NaN;
    public float coolant = Float.NaN;
    public float intake = Float.NaN;
    public float volts = Float.NaN;
    public float throttle = Float.NaN;
    public int wIcon;
    public boolean wifi;
    public String time = "--:--";
    public String outTemp = "--°C";
    public int battery = 100;
    public int speedMax = ObdData.HN;
    public String speedUnit = "km/h";
    public String gear = "D";
    public String mode = "SPORT";
    public boolean showMode = true;
    public String wTemp = "--°C";
    public String wCity = "";
    public String wDesc = "";
    public String mTitle = "";
    public String mArtist = "";
    public String[] statVal = {"--", "--", "--", "--"};
    public String[] statUnit = {"km/l", "km", "°C", "V"};
    public final Item[] dock = new Item[7];
    public int pressed = -1;
    public String date = "";
    public String navTitle = "";
    public String navText = "";
    public String navSub = "";
    public String navApp = "";
    public int pages = 3;
    public int page = 0;

    public static final class Item {
        public Bitmap icon;
        public int kind;
        public String label = "";
    }

    public UiState() {
        for (int i = 0; i < this.dock.length; i++) {
            this.dock[i] = new Item();
        }
    }
}
