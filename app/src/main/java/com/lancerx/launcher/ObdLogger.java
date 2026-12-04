package com.lancerx.launcher;

import android.content.Context;
import com.lancerx.launcher.ObdPids;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

final class ObdLogger {
    static volatile boolean on;
    static volatile String path = "";
    private static int[] pids;
    static volatile int rows;
    private static FileWriter w;

    private ObdLogger() {
    }

    static File dir(Context context) {
        File externalFilesDir = context.getExternalFilesDir(null);
        if (externalFilesDir == null) {
            externalFilesDir = context.getFilesDir();
        }
        File file = new File(externalFilesDir, "obd_logs");
        file.mkdirs();
        return file;
    }

    static synchronized boolean start(Context context) {
        boolean z;
        synchronized (ObdLogger.class) {
            if (on) {
                z = true;
            } else {
                try {
                    ArrayList arrayList = new ArrayList();
                    for (ObdPids.Def def : ObdPids.LIST) {
                        if (ObdData.supported[def.pid]) {
                            arrayList.add(Integer.valueOf(def.pid));
                        }
                    }
                    if (arrayList.isEmpty()) {
                        z = false;
                    } else {
                        pids = new int[arrayList.size()];
                        for (int i = 0; i < pids.length; i++) {
                            pids[i] = ((Integer) arrayList.get(i)).intValue();
                        }
                        File file = new File(dir(context), "obd_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".csv");
                        w = new FileWriter(file);
                        StringBuilder sb = new StringBuilder("hora");
                        for (int i2 : pids) {
                            ObdPids.Def def2 = ObdPids.get(i2);
                            sb.append(',').append('\"').append(def2.name).append(" [").append(def2.unit).append("]\"");
                        }
                        w.write(sb.append('\n').toString());
                        path = file.getAbsolutePath();
                        rows = 0;
                        on = true;
                        z = true;
                    }
                } catch (IOException e) {
                    on = false;
                    z = false;
                }
            }
        }
        return z;
    }

    static synchronized void stop() {
        synchronized (ObdLogger.class) {
            on = false;
            try {
                if (w != null) {
                    w.close();
                }
            } catch (IOException e) {
            }
            w = null;
        }
    }

    static synchronized void row() {
        synchronized (ObdLogger.class) {
            if (on && w != null) {
                try {
                    StringBuilder sb = new StringBuilder(new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date()));
                    for (int i : pids) {
                        float f = ObdData.v[i];
                        sb.append(',').append(Float.isNaN(f) ? "" : String.format(Locale.US, "%.2f", Float.valueOf(f)));
                    }
                    w.write(sb.append('\n').toString());
                    int i2 = rows + 1;
                    rows = i2;
                    if (i2 % 5 == 0) {
                        w.flush();
                    }
                } catch (IOException e) {
                    stop();
                }
            }
        }
    }

    static List<File> files(Context context) {
        File[] listFiles = dir(context).listFiles();
        ArrayList arrayList = new ArrayList();
        if (listFiles != null) {
            Arrays.sort(listFiles, new Comparator<File>() { // from class: com.lancerx.launcher.ObdLogger.1
                @Override // java.util.Comparator
                public int compare(File file, File file2) {
                    return Long.valueOf(file2.lastModified()).compareTo(Long.valueOf(file.lastModified()));
                }
            });
            for (File file : listFiles) {
                if (file.getName().endsWith(".csv")) {
                    arrayList.add(file);
                }
            }
        }
        return arrayList;
    }
}
