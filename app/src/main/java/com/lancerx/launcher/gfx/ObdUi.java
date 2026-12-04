package com.lancerx.launcher.gfx;

import java.util.ArrayList;
import java.util.List;

public final class ObdUi {
    public static final int TAB_CHARTS = 3;
    public static final int TAB_CONFIG = 5;
    public static final int TAB_FAULTS = 2;
    public static final int TAB_LOG = 4;
    public static final int TAB_PANEL = 0;
    public static final int TAB_SENSORS = 1;
    public int chartPage;
    public boolean logOn;
    public int logRows;
    public long nowMs;
    public int tab;
    public final float[] scroll = new float[6];
    public int pressed = -1;
    public String time = "--:--";
    public String outTemp = "";
    public String statusText = "";
    public float speedFallback = Float.NaN;
    public float avgL100 = Float.NaN;
    public String mac = "";
    public int[] chartPids = {12, 13, 5, 17};
    public int chartWindow = 120;
    public String logPath = "";
    public List<String> logFiles = new ArrayList();
}
