package com.lancerx.launcher;

import com.lancerx.launcher.ObdPids;
import java.util.ArrayList;
import java.util.List;

public final class ObdData {
    public static final int HN = 240;
    public static volatile long blankCount;
    public static volatile boolean busy;
    public static volatile boolean connected;
    public static volatile Dtcs dtcs;
    public static volatile long errCount;
    public static volatile int histN;
    public static volatile int histPos;
    public static volatile long lastDataAt;
    public static volatile long loopAt;
    public static volatile boolean milOn;
    public static volatile long okCount;
    public static volatile int pollsPerSec;
    public static volatile long reqCount;
    public static volatile boolean scanned;
    private static int traceN;
    private static int tracePos;
    public static final float[] v = new float[256];
    public static final float[] v2 = new float[256];
    public static final long[] at = new long[256];
    public static final boolean[] supported = new boolean[256];
    public static final String[] txt = new String[256];
    public static final float[][] hist = new float[256][];
    public static volatile String protocol = "";
    public static volatile String adapter = "";
    public static volatile float adapterV = Float.NaN;
    public static volatile String vin = "";
    private static final String[] TRACE = new String[14];
    public static volatile int dtcCount = -1;
    public static volatile boolean sparkIgnition = true;
    public static final List<Monitor> monitors = new ArrayList();
    public static volatile String freeze = "";
    public static volatile String dtcStatus = "";
    public static volatile String lastCleared = "";

    public static final class Dtcs {
        public long at;
        public final List<String> stored = new ArrayList();
        public final List<String> pending = new ArrayList();
        public final List<String> permanent = new ArrayList();
        public String error = "";
        public String raw3 = "";
        public String raw7 = "";
        public String rawA = "";
        public int milCount = -1;
    }

    private ObdData() {
    }

    static {
        for (int i = 0; i < 256; i++) {
            v[i] = Float.NaN;
            v2[i] = Float.NaN;
        }
    }

    public static synchronized void trace(String str) {
        synchronized (ObdData.class) {
            TRACE[tracePos] = str;
            tracePos = (tracePos + 1) % TRACE.length;
            if (traceN < TRACE.length) {
                traceN++;
            }
        }
    }

    public static synchronized List<String> traceLines() {
        ArrayList arrayList;
        synchronized (ObdData.class) {
            arrayList = new ArrayList();
            for (int i = 0; i < traceN; i++) {
                arrayList.add(TRACE[((((tracePos - traceN) + i) % TRACE.length) + TRACE.length) % TRACE.length]);
            }
        }
        return arrayList;
    }

    public static final class Monitor {
        public final boolean complete;
        public final String name;
        public final boolean supported;

        Monitor(String str, boolean z, boolean z2) {
            this.name = str;
            this.supported = z;
            this.complete = z2;
        }
    }

    public static synchronized void reset() {
        synchronized (ObdData.class) {
            for (int i = 0; i < 256; i++) {
                v[i] = Float.NaN;
                v2[i] = Float.NaN;
                at[i] = 0;
                supported[i] = false;
                txt[i] = null;
                hist[i] = null;
            }
            histN = 0;
            histPos = 0;
            scanned = false;
            connected = false;
            protocol = "";
            adapter = "";
            vin = "";
            reqCount = 0L;
            okCount = 0L;
            errCount = 0L;
            blankCount = 0L;
            milOn = false;
            dtcCount = -1;
            monitors.clear();
            pollsPerSec = 0;
            lastDataAt = 0L;
        }
    }

    public static boolean isSupported(int i) {
        return i >= 0 && i < 256 && supported[i];
    }

    public static int supportedNumericCount() {
        int i = 0;
        for (ObdPids.Def def : ObdPids.LIST) {
            if (supported[def.pid]) {
                i++;
            }
        }
        return i;
    }

    public static void put(int i, int[] iArr, long j) {
        if (i != 1) {
            if (ObdPids.isNumeric(i)) {
                float decode = ObdPids.decode(i, iArr);
                if (!Float.isNaN(decode)) {
                    v[i] = decode;
                    v2[i] = ObdPids.decode2(i, iArr);
                    at[i] = j;
                    lastDataAt = j;
                    return;
                }
                return;
            }
            txt[i] = ObdPids.text(i, iArr);
            at[i] = j;
            return;
        }
        parseMonitor(iArr);
    }

    public static synchronized void sample() {
        synchronized (ObdData.class) {
            for (ObdPids.Def def : ObdPids.LIST) {
                if (supported[def.pid]) {
                    float[] fArr = hist[def.pid];
                    if (fArr == null) {
                        fArr = new float[HN];
                        for (int i = 0; i < 240; i++) {
                            fArr[i] = Float.NaN;
                        }
                        hist[def.pid] = fArr;
                    }
                    fArr[histPos] = v[def.pid];
                }
            }
            histPos = (histPos + 1) % HN;
            if (histN < 240) {
                histN++;
            }
        }
    }

    public static synchronized float[] series(int i, int i2) {
        float[] fArr;
        synchronized (ObdData.class) {
            float[] fArr2 = hist[i];
            if (fArr2 == null) {
                fArr = null;
            } else {
                int min = Math.min(i2, HN);
                fArr = new float[min];
                for (int i3 = 0; i3 < min; i3++) {
                    int i4 = (min - 1) - i3;
                    fArr[i3] = i4 < histN ? fArr2[((((histPos - 1) - i4) % HN) + HN) % HN] : Float.NaN;
                }
            }
        }
        return fArr;
    }

    private static void parseMonitor(int[] iArr) {
        if (iArr != null && iArr.length >= 4) {
            milOn = (iArr[0] & 128) != 0;
            dtcCount = iArr[0] & 127;
            sparkIgnition = (iArr[1] & 8) == 0;
            ArrayList arrayList = new ArrayList();
            arrayList.add(new Monitor("Fallos de encendido", (iArr[1] & 1) != 0, (iArr[1] & 16) == 0));
            arrayList.add(new Monitor("Sistema de combustible", (iArr[1] & 2) != 0, (iArr[1] & 32) == 0));
            arrayList.add(new Monitor("Componentes", (iArr[1] & 4) != 0, (iArr[1] & 64) == 0));
            if (sparkIgnition) {
                String[] strArr = {"Catalizador", "Catalizador calefactado", "Sistema EVAP", "Aire secundario", "Refrigerante A/C", "Sensores de O2", "Calefactor de O2", "EGR / VVT"};
                for (int i = 0; i < 8; i++) {
                    arrayList.add(new Monitor(strArr[i], (iArr[2] & (1 << i)) != 0, (iArr[3] & (1 << i)) == 0));
                }
            } else {
                String[] strArr2 = {"Catalizador NMHC", "Postratamiento NOx", "", "Presión de sobrealimentación", "", "Sensor de gases de escape", "Filtro de partículas", "EGR / VVT"};
                for (int i2 = 0; i2 < 8; i2++) {
                    if (strArr2[i2].length() > 0) {
                        arrayList.add(new Monitor(strArr2[i2], (iArr[2] & (1 << i2)) != 0, (iArr[3] & (1 << i2)) == 0));
                    }
                }
            }
            synchronized (monitors) {
                monitors.clear();
                monitors.addAll(arrayList);
            }
        }
    }
}
