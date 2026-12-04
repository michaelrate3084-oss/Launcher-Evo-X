package com.lancerx.launcher;

import android.annotation.TargetApi;
import android.app.Notification;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.service.notification.StatusBarNotification;

public final class NavInfo {
    public static final String MAPS = "com.google.android.apps.maps";
    public static final String WAZE = "com.waze";
    public static volatile boolean active;
    public static volatile long at;
    public static volatile Bitmap icon;
    public static volatile String pkg = "";
    public static volatile String title = "";
    public static volatile String text = "";
    public static volatile String sub = "";
    public static volatile String lastPkg = "";

    private NavInfo() {
    }

    static void onNotification(Context context, StatusBarNotification statusBarNotification, boolean z) {
        try {
            String packageName = statusBarNotification.getPackageName();
            Notification notification = statusBarNotification.getNotification();
            boolean z2 = MAPS.equals(packageName) || WAZE.equals(packageName);
            boolean z3 = Build.VERSION.SDK_INT >= 21 && "navigation".equals(notification.category);
            if (z2 || z3) {
                if (z) {
                    if (packageName.equals(pkg)) {
                        active = false;
                        icon = null;
                        return;
                    }
                    return;
                }
                Bundle bundle = notification.extras;
                String cs = cs(bundle, "android.title");
                String cs2 = cs(bundle, "android.text");
                String cs3 = cs(bundle, "android.subText");
                String cs4 = cs(bundle, "android.bigText");
                if (cs2.length() != 0 || cs4.length() <= 0) {
                    cs4 = cs2;
                }
                if (cs.length() != 0 || cs4.length() != 0) {
                    pkg = packageName;
                    lastPkg = packageName;
                    title = cs;
                    text = cs4;
                    sub = cs3;
                    Bitmap load = Build.VERSION.SDK_INT >= 23 ? LargeIcon.load(context, notification) : null;
                    if (load == null) {
                        load = notification.largeIcon;
                    }
                    icon = load;
                    at = System.currentTimeMillis();
                    active = true;
                }
            }
        } catch (Throwable th) {
        }
    }

    private static String cs(Bundle bundle, String str) {
        CharSequence charSequence = bundle == null ? null : bundle.getCharSequence(str);
        return charSequence == null ? "" : charSequence.toString().trim();
    }

    @TargetApi(23)
    private static final class LargeIcon {
        private LargeIcon() {
        }

        static Bitmap load(Context context, Notification notification) {
            Drawable loadDrawable;
            try {
                Icon largeIcon = notification.getLargeIcon();
                if (largeIcon == null || (loadDrawable = largeIcon.loadDrawable(context)) == null) {
                    return null;
                }
                return AppIcons.plain(loadDrawable, 160);
            } catch (Throwable th) {
                return null;
            }
        }
    }

    public static String appName() {
        return MAPS.equals(pkg) ? "Google Maps" : WAZE.equals(pkg) ? "Waze" : "Navegación";
    }

    public static String preferred(Context context) {
        int iVar = Prefs.geti(Prefs.NAV_APP, 0);
        if (iVar == 1) {
            return MAPS;
        }
        if (iVar == 2) {
            return WAZE;
        }
        if (lastPkg.length() > 0) {
            return lastPkg;
        }
        try {
            context.getPackageManager().getPackageInfo(MAPS, 0);
            return MAPS;
        } catch (Throwable th) {
            return WAZE;
        }
    }

    public static String diagnostics() {
        return "Navegación: " + (active ? appName() + " · «" + title + "» · «" + text + "» · «" + sub + "»" : "sin notificación de navegación");
    }
}
