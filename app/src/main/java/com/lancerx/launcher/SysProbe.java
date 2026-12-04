package com.lancerx.launcher;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.Settings;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public final class SysProbe {
    private static final Pattern NOISE = Pattern.compile("(?i).*(time|date|uptime|elapsed|clock|random|serial|count|wifi|rssi|signal|battery|volume|audio|ril\\.|gsm\\.|net\\.|dhcp|init\\.svc|timezone|dalvik|debug|cpu|temp|memory|mem|usage|stats|last|heartbeat|ntp|location|bluetooth|bt\\.|sys\\.boot|storage|vold|wlan|rmnet|ssid|ip).*");

    private SysProbe() {
    }

    public static List<File> backlightFiles() {
        ArrayList arrayList = new ArrayList();
        try {
            File[] listFiles = new File("/sys/class/backlight").listFiles();
            if (listFiles != null) {
                for (File file : listFiles) {
                    arrayList.add(new File(file, "brightness"));
                    arrayList.add(new File(file, "actual_brightness"));
                }
            }
        } catch (Throwable th) {
        }
        arrayList.add(new File("/sys/class/leds/lcd-backlight/brightness"));
        arrayList.add(new File("/sys/class/leds/lcd-backlight/max_brightness"));
        return arrayList;
    }

    public static String readFile(String str) {
        try {
            BufferedReader bufferedReader = new BufferedReader(new FileReader(str));
            try {
                String readLine = bufferedReader.readLine();
                return readLine == null ? "" : readLine.trim();
            } finally {
                bufferedReader.close();
            }
        } catch (Throwable th) {
            return null;
        }
    }

    public static int readBacklight(String[] strArr) {
        String readFile;
        for (File file : backlightFiles()) {
            if (!file.getName().startsWith("max") && (readFile = readFile(file.getPath())) != null) {
                try {
                    int parseInt = Integer.parseInt(readFile.trim());
                    if (strArr != null) {
                        strArr[0] = file.getPath();
                    }
                    return parseInt;
                } catch (NumberFormatException e) {
                }
            }
        }
        return -1;
    }

    public static String getprop(String str) {
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(Runtime.getRuntime().exec(new String[]{"getprop", str}).getInputStream()));
            String readLine = bufferedReader.readLine();
            bufferedReader.close();
            return readLine == null ? "" : readLine.trim();
        } catch (Throwable th) {
            return "";
        }
    }

    private static void addSettings(Context context, Uri uri, String str, Map<String, String> map) {
        Throwable th;
        Cursor cursor;
        Cursor cursor2 = null;
        try {
            cursor = context.getContentResolver().query(uri, new String[]{"name", "value"}, null, null, null);
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    try {
                        map.put(str + ":" + cursor.getString(0), String.valueOf(cursor.getString(1)));
                    } catch (Throwable th2) {
                        if (cursor != null) {
                            cursor.close();
                            return;
                        }
                        return;
                    }
                }
                if (cursor != null) {
                    cursor.close();
                    return;
                }
                return;
            }
            if (cursor != null) {
                cursor.close();
            }
        } catch (Throwable th3) {
            th = th3;
        }
    }

    public static Map<String, String> snapshot(Context context) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        addSettings(context, Settings.System.CONTENT_URI, "System", linkedHashMap);
        addSettings(context, Settings.Global.CONTENT_URI, "Global", linkedHashMap);
        addSettings(context, Settings.Secure.CONTENT_URI, "Secure", linkedHashMap);
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(Runtime.getRuntime().exec(new String[]{"getprop"}).getInputStream()));
            while (true) {
                String readLine = bufferedReader.readLine();
                if (readLine == null) {
                    break;
                }
                int indexOf = readLine.indexOf("]: [");
                int lastIndexOf = readLine.lastIndexOf(93);
                if (readLine.startsWith("[") && indexOf > 0 && lastIndexOf > indexOf) {
                    linkedHashMap.put("prop:" + readLine.substring(1, indexOf), readLine.substring(indexOf + 4, lastIndexOf));
                }
            }
            bufferedReader.close();
        } catch (Throwable th) {
        }
        for (File file : backlightFiles()) {
            String readFile = readFile(file.getPath());
            if (readFile != null) {
                linkedHashMap.put("sysfs:" + file.getPath(), readFile);
            }
        }
        return linkedHashMap;
    }

    public static final class Change {
        public final String from;
        public final String key;
        public final String to;

        Change(String str, String str2, String str3) {
            this.key = str;
            this.from = str2;
            this.to = str3;
        }

        public String monitorKey() {
            int indexOf = this.key.indexOf(58);
            String substring = this.key.substring(0, indexOf);
            String substring2 = this.key.substring(indexOf + 1);
            return (substring.equals("prop") || substring.equals("sysfs")) ? substring + ":" + substring2 : substring2;
        }

        public String toString() {
            return this.key + "   " + (this.from.length() > 28 ? this.from.substring(0, 28) + "…" : this.from) + " → " + (this.to.length() > 28 ? this.to.substring(0, 28) + "…" : this.to);
        }
    }

    public static List<Change> diff(Map<String, String> map, Map<String, String> map2) {
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (Map.Entry<String, String> entry : map2.entrySet()) {
            String key = entry.getKey();
            String str = map.get(key);
            String value = entry.getValue();
            if (str != null && !str.equals(value)) {
                String lowerCase = key.toLowerCase();
                boolean z = lowerCase.contains("bright") || lowerCase.contains("backlight") || lowerCase.contains("ill") || lowerCase.contains("light") || lowerCase.contains("night") || lowerCase.contains("lamp") || lowerCase.contains("headlight") || lowerCase.contains("mcu") || lowerCase.contains("acc") || lowerCase.contains("sysfs:");
                if (z || !NOISE.matcher(key).matches()) {
                    (z ? arrayList : arrayList2).add(new Change(key, str, value));
                }
            }
        }
        arrayList.addAll(arrayList2);
        return arrayList.size() > 40 ? arrayList.subList(0, 40) : arrayList;
    }
}
