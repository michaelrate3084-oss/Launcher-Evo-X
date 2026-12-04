package com.lancerx.launcher;

import android.accessibilityservice.AccessibilityService;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.view.accessibility.AccessibilityEvent;

public class SplitService extends AccessibilityService {
    private static final int ACTION_TOGGLE_SPLIT_SCREEN = 7;
    static volatile SplitService inst;

    @Override // android.accessibilityservice.AccessibilityService
    protected void onServiceConnected() {
        inst = this;
    }

    @Override // android.app.Service
    public boolean onUnbind(Intent intent) {
        inst = null;
        return super.onUnbind(intent);
    }

    @Override // android.accessibilityservice.AccessibilityService
    public void onAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
    }

    @Override // android.accessibilityservice.AccessibilityService
    public void onInterrupt() {
    }

    public static boolean isRunning() {
        return inst != null;
    }

    public static boolean toggleSplit() {
        SplitService splitService = inst;
        return splitService != null && splitService.performGlobalAction(7);
    }

    public static boolean enable(Context context) {
        try {
            if (context.checkCallingOrSelfPermission("android.permission.WRITE_SECURE_SETTINGS") != 0) {
                return false;
            }
            String flattenToString = new ComponentName(context, (Class<?>) SplitService.class).flattenToString();
            String string = Settings.Secure.getString(context.getContentResolver(), "enabled_accessibility_services");
            if (string == null) {
                string = "";
            }
            if (string.contains(flattenToString)) {
                flattenToString = string;
            } else if (string.length() != 0) {
                flattenToString = string + ":" + flattenToString;
            }
            Settings.Secure.putString(context.getContentResolver(), "enabled_accessibility_services", flattenToString);
            Settings.Secure.putString(context.getContentResolver(), "accessibility_enabled", "1");
            return true;
        } catch (Throwable th) {
            return false;
        }
    }
}
