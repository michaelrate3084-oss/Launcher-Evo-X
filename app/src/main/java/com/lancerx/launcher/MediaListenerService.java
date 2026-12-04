package com.lancerx.launcher;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

public class MediaListenerService extends NotificationListenerService {
    @Override // android.service.notification.NotificationListenerService
    public void onListenerConnected() {
        MediaHelper.onListenerConnected(this);
        try {
            StatusBarNotification[] activeNotifications = getActiveNotifications();
            if (activeNotifications != null) {
                for (StatusBarNotification statusBarNotification : activeNotifications) {
                    MediaHelper.onNotification(this, statusBarNotification, false);
                    NavInfo.onNotification(this, statusBarNotification, false);
                }
            }
        } catch (Throwable th) {
        }
    }

    @Override // android.service.notification.NotificationListenerService
    public void onNotificationPosted(StatusBarNotification statusBarNotification) {
        MediaHelper.onNotification(this, statusBarNotification, false);
        NavInfo.onNotification(this, statusBarNotification, false);
    }

    @Override // android.service.notification.NotificationListenerService
    public void onNotificationRemoved(StatusBarNotification statusBarNotification) {
        MediaHelper.onNotification(this, statusBarNotification, true);
        NavInfo.onNotification(this, statusBarNotification, true);
    }
}
