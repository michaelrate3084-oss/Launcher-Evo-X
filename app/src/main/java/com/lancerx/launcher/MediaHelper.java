package com.lancerx.launcher;

import android.annotation.TargetApi;
import android.app.Notification;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.view.KeyEvent;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public final class MediaHelper {
    private static Context app;
    public static volatile Bitmap appIcon;
    public static volatile Bitmap art;
    private static final Src bc;
    public static volatile boolean hasAccess;
    public static volatile boolean hasSession;
    private static Object impl;
    private static final Src notif;
    private static Runnable onChange;
    public static volatile boolean playing;
    private static boolean rxOn;
    private static final Src sess;
    public static volatile String title = "";
    public static volatile String artist = "";
    public static volatile String pkg = "";
    public static volatile String source = "ninguna";
    private static volatile String lastBroadcast = "—";
    private static final Handler h = new Handler(Looper.getMainLooper());
    private static String iconPkg = "";
    private static final String[] LEGACY = {"com.android.music.metachanged", "com.android.music.playstatechanged", "com.android.music.playbackcomplete", "com.google.android.music.metachanged", "com.google.android.music.playstatechanged", "com.google.android.music.playbackcomplete", "com.spotify.music.metadatachanged", "com.spotify.music.playbackstatechanged", "com.htc.music.metachanged", "com.htc.music.playstatechanged", "com.sec.android.app.music.metachanged", "com.sec.android.app.music.playstatechanged", "com.miui.player.metachanged", "com.miui.player.playstatechanged", "com.amazon.mp3.metachanged", "com.amazon.mp3.playstatechanged", "fm.last.android.metachanged", "fm.last.android.playbackcomplete", "com.real.IMP.metachanged", "com.rdio.android.metachanged", "com.android.mediacenter.metachanged", "com.android.mediacenter.playstatechanged", "com.microntek.music.metachanged"};
    private static final Runnable recomputeRun = new Runnable() { // from class: com.lancerx.launcher.MediaHelper.1
        @Override // java.lang.Runnable
        public void run() {
            MediaHelper.recompute();
        }
    };
    private static final BroadcastReceiver rx = new BroadcastReceiver() { // from class: com.lancerx.launcher.MediaHelper.2
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            MediaHelper.handleBroadcast(intent);
        }
    };

    private MediaHelper() {
    }

    static {
        sess = new Src();
        notif = new Src();
        bc = new Src();
    }

    private static final class Src {
        volatile Bitmap art;
        volatile String artist;
        volatile String pkg;
        volatile boolean playing;
        volatile String title;
        volatile boolean valid;

        private Src() {
            this.title = "";
            this.artist = "";
            this.pkg = "";
        }
    }

    public static void start(Context context, Runnable runnable) {
        app = context.getApplicationContext();
        onChange = runnable;
        if (!rxOn) {
            registerBroadcasts();
        }
        if (Build.VERSION.SDK_INT >= 21 && impl == null) {
            impl = new Impl();
            ((Impl) impl).connect();
        }
    }

    public static void retry() {
        if (app != null) {
            if (!hasAccess) {
                tryEnableListener(app);
            }
            if (Build.VERSION.SDK_INT < 21 || impl == null) {
                return;
            }
            ((Impl) impl).connect();
        }
    }

    public static void stop() {
        if (Build.VERSION.SDK_INT >= 21 && impl != null) {
            ((Impl) impl).disconnect();
        }
        impl = null;
        if (rxOn && app != null) {
            try {
                app.unregisterReceiver(rx);
            } catch (Throwable th) {
            }
            rxOn = false;
        }
    }

    public static void reloadActions() {
        if (app != null) {
            registerBroadcasts();
        }
    }

    public static boolean tryEnableListener(Context context) {
        boolean z = false;
        try {
            if (context.checkCallingOrSelfPermission("android.permission.WRITE_SECURE_SETTINGS") != 0) {
                return false;
            }
            String flattenToString = new ComponentName(context, (Class<?>) MediaListenerService.class).flattenToString();
            String string = Settings.Secure.getString(context.getContentResolver(), "enabled_notification_listeners");
            if (string != null && string.contains(flattenToString)) {
                return true;
            }
            if (string != null && string.length() != 0) {
                flattenToString = string + ":" + flattenToString;
            }
            z = Settings.Secure.putString(context.getContentResolver(), "enabled_notification_listeners", flattenToString);
            return z;
        } catch (Throwable th) {
            return z;
        }
    }

    public static void playPause() {
        if (Build.VERSION.SDK_INT < 21 || impl == null || !((Impl) impl).transport(0)) {
            key(85);
        }
    }

    public static void next() {
        if (Build.VERSION.SDK_INT < 21 || impl == null || !((Impl) impl).transport(1)) {
            key(87);
        }
    }

    public static void prev() {
        if (Build.VERSION.SDK_INT < 21 || impl == null || !((Impl) impl).transport(2)) {
            key(88);
        }
    }

    private static void key(int i) {
        try {
            AudioManager audioManager = (AudioManager) app.getSystemService("audio");
            audioManager.dispatchMediaKeyEvent(new KeyEvent(0, i));
            audioManager.dispatchMediaKeyEvent(new KeyEvent(1, i));
        } catch (Throwable th) {
        }
    }

    public static void post() {
        h.post(recomputeRun);
    }

    public static void recompute() {
        Src src;
        String str;
        if (sess.valid) {
            src = sess;
        } else {
            src = notif.valid ? notif : bc.valid ? bc : null;
        }
        if (src == null) {
            hasSession = false;
            title = "";
            artist = "";
            art = null;
            appIcon = null;
            pkg = "";
            playing = false;
            source = "ninguna";
            iconPkg = "";
        } else {
            title = src.title;
            artist = src.artist;
            pkg = src.pkg;
            playing = src.playing;
            hasSession = true;
            if (src == sess) {
                str = "sesión de medios";
            } else {
                str = src == notif ? "notificación" : "broadcast (sin portada)";
            }
            source = str;
            Bitmap bitmap = src.art;
            if (bitmap == null && src != notif && notif.valid && notif.art != null && notif.pkg.equals(src.pkg)) {
                bitmap = notif.art;
            }
            art = bitmap;
            if (!pkg.equals(iconPkg)) {
                iconPkg = pkg;
                appIcon = loadIcon(pkg);
            }
        }
        if (onChange != null) {
            onChange.run();
        }
    }

    private static Bitmap loadIcon(String str) {
        if (str == null) {
            return null;
        }
        try {
            if (str.length() == 0) {
                return null;
            }
            return AppIcons.rounded(app.getPackageManager().getApplicationIcon(str), 48);
        } catch (Throwable th) {
            return null;
        }
    }

    private static void registerBroadcasts() {
        if (app != null) {
            try {
                app.unregisterReceiver(rx);
            } catch (Throwable th) {
            }
            IntentFilter intentFilter = new IntentFilter();
            for (String str : LEGACY) {
                intentFilter.addAction(str);
            }
            for (String str2 : Prefs.gets(Prefs.MUSIC_ACTIONS, "").split("[,;\\s]+")) {
                if (str2.trim().length() > 0) {
                    intentFilter.addAction(str2.trim());
                }
            }
            try {
                app.registerReceiver(rx, intentFilter);
                rxOn = true;
            } catch (Throwable th2) {
                rxOn = false;
            }
        }
    }

    public static void handleBroadcast(Intent intent) {
        Boolean bool;
        String str;
        String str2;
        Boolean bool2;
        String action = intent.getAction();
        if (action != null) {
            Bundle extras = intent.getExtras();
            StringBuilder sb = new StringBuilder();
            if (extras != null) {
                bool = null;
                str = null;
                str2 = null;
                for (String str3 : extras.keySet()) {
                    Object obj = extras.get(str3);
                    sb.append(' ').append(str3);
                    String lowerCase = str3.toLowerCase(Locale.US);
                    if (obj instanceof String) {
                        String str4 = (String) obj;
                        if (lowerCase.contains("artist")) {
                            str = str4;
                        } else if (lowerCase.equals("track") || lowerCase.contains("title") || lowerCase.contains("song") || lowerCase.equals("trackname")) {
                            str2 = str4;
                        }
                        bool2 = bool;
                    } else {
                        bool2 = ((obj instanceof Boolean) && (lowerCase.equals("playing") || lowerCase.contains("isplaying"))) ? (Boolean) obj : bool;
                    }
                    bool = bool2;
                    str = str;
                }
            } else {
                bool = null;
                str = null;
                str2 = null;
            }
            lastBroadcast = action + (sb.length() > 0 ? " {" + sb.toString().trim() + "}" : "");
            String lowerCase2 = action.toLowerCase(Locale.US);
            Boolean bool3 = (lowerCase2.contains("playbackcomplete") || lowerCase2.contains("playbackstop")) ? Boolean.FALSE : bool;
            if (str2 != null && str2.length() > 0) {
                bc.title = str2;
                Src src = bc;
                if (str == null) {
                    str = "";
                }
                src.artist = str;
                bc.art = null;
                bc.valid = true;
                if (bool3 == null) {
                    bool3 = Boolean.TRUE;
                }
            }
            if (bool3 != null) {
                bc.playing = bool3.booleanValue();
            }
            bc.pkg = guessPkg(action);
            post();
        }
    }

    private static String guessPkg(String str) {
        if (str.startsWith("com.spotify.music")) {
            return "com.spotify.music";
        }
        int lastIndexOf = str.lastIndexOf(46);
        return lastIndexOf > 0 ? str.substring(0, lastIndexOf) : str;
    }

    static void onNotification(Context context, StatusBarNotification statusBarNotification, boolean z) {
        Bitmap load;
        boolean z2 = false;
        if (app == null) {
            app = context.getApplicationContext();
        }
        try {
            if (z) {
                if (!notif.valid || !statusBarNotification.getPackageName().equals(notif.pkg)) {
                    return;
                }
                notif.valid = false;
                post();
                return;
            }
            Notification notification = statusBarNotification.getNotification();
            Bundle bundle = notification == null ? null : notification.extras;
            if (bundle != null) {
                if (bundle.containsKey("android.mediaSession") || (Build.VERSION.SDK_INT >= 21 && "transport".equals(notification.category))) {
                    z2 = true;
                }
                if (z2) {
                    CharSequence charSequence = bundle.getCharSequence("android.title");
                    CharSequence charSequence2 = bundle.getCharSequence("android.text");
                    if (charSequence != null && charSequence.length() != 0) {
                        Parcelable parcelable = bundle.getParcelable("android.largeIcon");
                        if (parcelable instanceof Bitmap) {
                            load = (Bitmap) parcelable;
                        } else {
                            load = (Build.VERSION.SDK_INT < 23 || notification == null) ? null : LargeIcon.load(app, notification);
                        }
                        notif.title = charSequence.toString();
                        notif.artist = charSequence2 == null ? "" : charSequence2.toString();
                        notif.pkg = statusBarNotification.getPackageName();
                        notif.art = load == null ? null : AppIcons.roundedBitmap(load, HomeView.HIT_SWIPE_LEFT, 0.07f);
                        notif.playing = statusBarNotification.isOngoing();
                        notif.valid = true;
                        post();
                    }
                }
            }
        } catch (Throwable th) {
        }
    }

    static void onListenerConnected(Context context) {
        if (app == null) {
            app = context.getApplicationContext();
        }
        retry();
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
                return AppIcons.plain(loadDrawable, HomeView.HIT_SWIPE_LEFT);
            } catch (Throwable th) {
                return null;
            }
        }
    }

    public static String diagnostics() {
        String str;
        StringBuilder append = new StringBuilder().append("Acceso a notificaciones: ").append(hasAccess ? "SÍ" : "NO").append("\nFuente activa: ").append(source).append("\nApp: ").append(pkg.length() == 0 ? "—" : pkg).append("\nCanción: ");
        if (title.length() == 0) {
            str = "—";
        } else {
            str = title + (artist.length() > 0 ? " · " + artist : "");
        }
        return append.append(str).append("\nPortada: ").append(art != null ? "sí" : "no").append("\nÚltimo broadcast de música: ").append(lastBroadcast).toString();
    }

    @TargetApi(21)
    private static final class Impl extends MediaController.Callback implements MediaSessionManager.OnActiveSessionsChangedListener {
        private ComponentName cn;
        private MediaController cur;
        private boolean listening;
        private MediaSessionManager msm;

        private Impl() {
        }

        void connect() {
            try {
                if (this.msm == null) {
                    this.msm = (MediaSessionManager) MediaHelper.app.getSystemService("media_session");
                }
                this.cn = new ComponentName(MediaHelper.app, (Class<?>) MediaListenerService.class);
                if (!this.listening) {
                    this.msm.addOnActiveSessionsChangedListener(this, this.cn);
                    this.listening = true;
                }
                MediaHelper.hasAccess = true;
                pick(this.msm.getActiveSessions(this.cn));
            } catch (SecurityException e) {
                MediaHelper.hasAccess = false;
                this.listening = false;
                MediaHelper.sess.valid = false;
                MediaHelper.post();
            } catch (Throwable th) {
                MediaHelper.hasAccess = false;
            }
        }

        void disconnect() {
            try {
                if (this.msm != null && this.listening) {
                    this.msm.removeOnActiveSessionsChangedListener(this);
                }
            } catch (Throwable th) {
            }
            this.listening = false;
            if (this.cur != null) {
                try {
                    this.cur.unregisterCallback(this);
                } catch (Throwable th2) {
                }
                this.cur = null;
            }
        }

        boolean transport(int i) {
            if (this.cur == null) {
                return false;
            }
            try {
                MediaController.TransportControls transportControls = this.cur.getTransportControls();
                if (i == 0) {
                    if (MediaHelper.sess.playing) {
                        transportControls.pause();
                    } else {
                        transportControls.play();
                    }
                } else if (i == 1) {
                    transportControls.skipToNext();
                } else {
                    transportControls.skipToPrevious();
                }
                return true;
            } catch (Throwable th) {
                return false;
            }
        }

        @Override // android.media.session.MediaSessionManager.OnActiveSessionsChangedListener
        public void onActiveSessionsChanged(List<MediaController> list) {
            pick(list);
        }

        private void pick(List<MediaController> list) {
            MediaController mediaController;
            if (list != null) {
                Iterator<MediaController> it = list.iterator();
                MediaController mediaController2 = null;
                while (true) {
                    if (!it.hasNext()) {
                        mediaController = mediaController2;
                        break;
                    }
                    mediaController = it.next();
                    PlaybackState playbackState = mediaController.getPlaybackState();
                    if (playbackState != null && playbackState.getState() == 3) {
                        break;
                    }
                    if (mediaController2 != null) {
                        mediaController = mediaController2;
                    }
                    mediaController2 = mediaController;
                }
            } else {
                mediaController = null;
            }
            if (this.cur != null && (mediaController == null || !mediaController.getSessionToken().equals(this.cur.getSessionToken()))) {
                try {
                    this.cur.unregisterCallback(this);
                } catch (Throwable th) {
                }
                this.cur = null;
            }
            if (mediaController == null) {
                MediaHelper.sess.valid = false;
                MediaHelper.post();
                return;
            }
            if (this.cur == null) {
                this.cur = mediaController;
                this.cur.registerCallback(this);
            }
            MediaHelper.sess.pkg = this.cur.getPackageName();
            readMeta(this.cur.getMetadata());
            onPlaybackStateChanged(this.cur.getPlaybackState());
        }

        private void readMeta(MediaMetadata mediaMetadata) {
            if (mediaMetadata != null) {
                String string = mediaMetadata.getString("android.media.metadata.TITLE");
                if (string == null) {
                    string = mediaMetadata.getString("android.media.metadata.DISPLAY_TITLE");
                }
                String string2 = mediaMetadata.getString("android.media.metadata.ARTIST");
                if (string2 == null) {
                    string2 = mediaMetadata.getString("android.media.metadata.ALBUM_ARTIST");
                }
                if (string2 == null) {
                    string2 = mediaMetadata.getString("android.media.metadata.DISPLAY_SUBTITLE");
                }
                if (string2 == null) {
                    string2 = mediaMetadata.getString("android.media.metadata.ALBUM");
                }
                Bitmap bitmap = mediaMetadata.getBitmap("android.media.metadata.ALBUM_ART");
                if (bitmap == null) {
                    bitmap = mediaMetadata.getBitmap("android.media.metadata.ART");
                }
                if (bitmap == null) {
                    bitmap = mediaMetadata.getBitmap("android.media.metadata.DISPLAY_ICON");
                }
                Src src = MediaHelper.sess;
                if (string == null) {
                    string = "";
                }
                src.title = string;
                Src src2 = MediaHelper.sess;
                if (string2 == null) {
                    string2 = "";
                }
                src2.artist = string2;
                MediaHelper.sess.art = bitmap == null ? null : AppIcons.roundedBitmap(bitmap, HomeView.HIT_SWIPE_LEFT, 0.07f);
                MediaHelper.sess.valid = MediaHelper.sess.title.length() > 0 || MediaHelper.sess.art != null;
                MediaHelper.post();
            }
        }

        @Override // android.media.session.MediaController.Callback
        public void onMetadataChanged(MediaMetadata mediaMetadata) {
            readMeta(mediaMetadata);
        }

        @Override // android.media.session.MediaController.Callback
        public void onPlaybackStateChanged(PlaybackState playbackState) {
            MediaHelper.sess.playing = playbackState != null && playbackState.getState() == 3;
            MediaHelper.post();
        }

        @Override // android.media.session.MediaController.Callback
        public void onSessionDestroyed() {
            if (this.msm != null) {
                try {
                    pick(this.msm.getActiveSessions(this.cn));
                } catch (Throwable th) {
                    MediaHelper.sess.valid = false;
                    MediaHelper.post();
                }
            }
        }
    }
}
