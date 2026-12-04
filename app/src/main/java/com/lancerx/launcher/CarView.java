package com.lancerx.launcher;

import android.app.ActivityManager;
import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import com.lancerx.launcher.gfx.CarRenderer;
import com.lancerx.launcher.gfx.ObdUi;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.Locale;

public final class CarView extends View {
    private static final float LREF = 0.36f;
    private static final int N = 360;
    private static final long ECO_FRAME_NS = 50000000L;
    /** Se lee de Prefs.ECO en applyQuality(). */
    volatile boolean eco = true;
    private volatile int ahead;
    private float angle;
    /** Mientras es true el auto no gira (la intro lo deja de frente hasta entregarlo). */
    private volatile boolean hold;
    private int appliedColor;
    private final AssetManager assets;
    private volatile int behind;
    private final CarRenderer car;
    private volatile int center;
    private volatile int dir;
    private boolean down;
    private float downX;
    private float downY;
    private boolean dragging;
    private int drawBase;
    public boolean forcePlatform;
    private int frameCount;
    private final int[] frameGen;
    private volatile int gen;
    private final Handler h;
    private boolean hdAvailable;
    private boolean hdChecked;
    private long lastDegrade;
    private long lastDrawNs;
    private int lastIdx;
    private long lastMoveT;
    private long lastNs;
    private float lastShown;
    private float lastX;
    private float light;
    private boolean lightsOn;
    private Listener listener;
    private final boolean[] loading;
    private final Object lock;
    private boolean longFired;
    private final Runnable longPress;
    private volatile int maxKeep;
    private long minFrameNs;
    private int missBase;
    private volatile boolean needLamps;
    private int neonBase;
    private float neonMax;
    private int neonMode;
    private boolean neonOn;
    private long neonRead;
    private float neonSpeed;
    private float neonT;
    private float ox;
    private float oy;
    private volatile String pack;
    private float phase;
    private final ArrayDeque<Bitmap> pool;
    private long releasedAt;
    private volatile int rgbNow;
    private boolean running;
    private final int slop;
    private int slowCount;
    private volatile int stride;
    private float swayW;
    private boolean tierFade;
    private int tierNow;
    private float unit;
    private float vel;
    private final Choreographer.FrameCallback vsync;
    private int warm;
    private boolean workersStarted;
    private static final boolean[] T_HD = {true, true, false, false, false};
    private static final int[] T_STRIDE = {1, 1, 2, 4, 6};
    private static final boolean[] T_60 = {true, false, false, false, false};
    private static final boolean[] T_FADE = {false, false, true, true, true};
    private static final String[] T_NAME = {"Ultra", "Alta", "Media", "Baja", "Mínima"};
    public static volatile String qualityInfo = "";

    public interface Listener {
        void onCarLongPress();

        void onCarTap();
    }

    public CarView(Context context) {
        super(context);
        this.ahead = 24;
        this.behind = 6;
        this.maxKeep = 56;
        this.car = new CarRenderer();
        this.h = new Handler(Looper.getMainLooper());
        this.lock = new Object();
        this.frameGen = new int[360];
        this.loading = new boolean[360];
        this.pool = new ArrayDeque<>();
        this.dir = 1;
        this.stride = 1;
        this.appliedColor = -1;
        this.unit = 1.0f;
        this.lastIdx = -1;
        this.pack = "car3d";
        this.tierNow = -1;
        this.tierFade = true;
        this.hdAvailable = true;
        this.minFrameNs = 28000000L;
        this.neonOn = true;
        this.neonBase = 1986815;
        this.neonSpeed = 3.5f;
        this.neonMax = 1.0f;
        this.vsync = new Choreographer.FrameCallback() { // from class: com.lancerx.launcher.CarView.3
            @Override // android.view.Choreographer.FrameCallback
            public void doFrame(long j) {
                if (CarView.this.running) {
                    long need = CarView.this.minFrameNs;
                    // Modo ahorro: ~20 fps cuando nadie está tocando el auto.
                    if (CarView.this.eco && !CarView.this.down && need < ECO_FRAME_NS) {
                        need = ECO_FRAME_NS;
                    }
                    if (j - CarView.this.lastDrawNs >= need) {
                        CarView.this.lastDrawNs = j;
                        CarView.this.invalidate();
                    }
                    Choreographer.getInstance().postFrameCallback(this);
                }
            }
        };
        this.longPress = new Runnable() { // from class: com.lancerx.launcher.CarView.4
            @Override // java.lang.Runnable
            public void run() {
                if (CarView.this.down && !CarView.this.dragging) {
                    CarView.this.longFired = true;
                    if (CarView.this.listener != null) {
                        CarView.this.listener.onCarLongPress();
                    }
                }
            }
        };
        this.assets = context.getAssets();
        this.slop = ViewConfiguration.get(context).getScaledTouchSlop();
        applyColor();
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setGeometry(float f, float f2, float f3) {
        this.unit = f;
        this.ox = f2;
        this.oy = f3;
        invalidate();
    }

    /** Fija el ángulo (cuadro) y detiene el giro hasta releaseAngle(). */
    public void holdAngle(float degrees) {
        this.angle = degrees;
        this.vel = CarRenderer.EXT_T;
        this.hold = true;
        invalidate();
    }

    public void releaseAngle() {
        this.hold = false;
    }

    /** Rectángulo (en coordenadas del padre) donde se dibuja el cuadro del auto. false si aún no hay layout. */
    public boolean getCarRect(android.graphics.RectF out) {
        if (this.unit <= 0f || getWidth() <= 0) {
            return false;
        }
        float l = getLeft() + this.ox;
        float t = getTop() + this.oy;
        out.set(l, t, l + 760.0f * this.unit, t + 360.0f * this.unit);
        return true;
    }

    public void setLights(boolean z) {
        this.lightsOn = z;
        if (z) {
            this.needLamps = true;
            wake();
        }
        kick();
    }

    public void applyColor() {
        int carColor = Prefs.carColor();
        applyQuality();
        if (carColor != this.appliedColor) {
            this.appliedColor = carColor;
            this.rgbNow = carColor;
            this.gen++;
            startWorkers();
            wake();
        }
    }

    private boolean hasHd() {
        if (!this.hdChecked) {
            this.hdChecked = true;
            try {
                String[] list = this.assets.list("car3d_hd");
                this.hdAvailable = list != null && list.length > 100;
            } catch (Throwable th) {
                this.hdAvailable = false;
            }
        }
        return this.hdAvailable;
    }

    private int guessTier() {
        int i;
        int iVar = Prefs.geti(Prefs.AUTO_TIER, -1);
        if (iVar >= 0) {
            return Math.min(4, iVar);
        }
        int availableProcessors = Runtime.getRuntime().availableProcessors();
        try {
            ActivityManager activityManager = (ActivityManager) getContext().getSystemService("activity");
            i = Build.VERSION.SDK_INT >= 11 ? activityManager.getLargeMemoryClass() : activityManager.getMemoryClass();
        } catch (Throwable th) {
            i = 128;
        }
        if (i >= 384 && availableProcessors >= 6) {
            return 0;
        }
        if (i < 256 || availableProcessors < 4) {
            return i >= 192 ? 2 : 3;
        }
        return 1;
    }

    private int wantedTier() {
        int iVar = Prefs.geti(Prefs.QUALITY, 0);
        int guessTier = iVar == 0 ? guessTier() : Math.min(4, iVar - 1);
        if (hasHd() || !T_HD[guessTier]) {
            return guessTier;
        }
        return 2;
    }

    public void applyQuality() {
        this.eco = Prefs.getb(Prefs.ECO, true);
        int wantedTier = wantedTier();
        if (wantedTier != this.tierNow) {
            this.tierNow = wantedTier;
            String str = T_HD[wantedTier] ? "car3d_hd" : "car3d";
            if (!str.equals(this.pack)) {
                this.pack = str;
                this.gen++;
                synchronized (this.lock) {
                    this.pool.clear();
                }
            }
            this.stride = T_STRIDE[wantedTier];
            this.car.stride = this.stride;
            this.tierFade = T_FADE[wantedTier];
            this.maxKeep = 40;
            this.ahead = Math.max(6, 24 / this.stride);
            this.behind = Math.max(2, 6 / this.stride);
            this.minFrameNs = T_60[wantedTier] ? 0L : 28000000L;
            this.warm = 45;
            this.slowCount = 0;
            this.frameCount = 0;
            this.missBase = this.car.missed;
            this.drawBase = this.car.draws;
            qualityInfo = T_NAME[wantedTier] + (Prefs.geti(Prefs.QUALITY, 0) == 0 ? " (automática)" : "");
            wake();
        }
    }

    private void checkHealth(float f) {
        // En ahorro los cuadros son lentos a propósito: no degradar la calidad por eso.
        if (this.eco && !this.down) {
            return;
        }
        if (Prefs.geti(Prefs.QUALITY, 0) == 0 && !this.down) {
            if (this.warm <= 0) {
                float f2 = this.minFrameNs == 0 ? 0.0167f : 0.0333f;
                this.frameCount++;
                if (f > f2 * 1.9f) {
                    this.slowCount++;
                }
                if (this.frameCount >= 120) {
                    boolean z = (this.slowCount * 100) / this.frameCount >= 30 || ((this.car.missed - this.missBase) * 100) / Math.max(1, this.car.draws - this.drawBase) >= 25;
                    this.frameCount = 0;
                    this.slowCount = 0;
                    this.missBase = this.car.missed;
                    this.drawBase = this.car.draws;
                    long uptimeMillis = SystemClock.uptimeMillis();
                    if (z && this.tierNow < 4 && uptimeMillis - this.lastDegrade > 6000) {
                        this.lastDegrade = uptimeMillis;
                        Prefs.put(Prefs.AUTO_TIER, this.tierNow + 1);
                        applyQuality();
                        return;
                    }
                    return;
                }
                return;
            }
            this.warm--;
        }
    }

    private void startWorkers() {
        synchronized (this.lock) {
            if (!this.workersStarted) {
                this.workersStarted = true;
                int i = Runtime.getRuntime().availableProcessors() < 2 ? 1 : 2;
                for (int i2 = 0; i2 < i; i2++) {
                    Thread thread = new Thread(new Runnable() { // from class: com.lancerx.launcher.CarView.1
                        @Override // java.lang.Runnable
                        public void run() {
                            CarView.this.loaderLoop();
                        }
                    }, "car-frames-" + i2);
                    thread.setDaemon(true);
                    thread.start();
                }
            }
        }
    }

    private void wake() {
        synchronized (this.lock) {
            this.lock.notifyAll();
        }
    }

    private static int wrap(int i) {
        int i2 = i % 360;
        return i2 < 0 ? i2 + 360 : i2;
    }

    private int offsetAt(int i) {
        return i <= this.ahead ? i : -(i - this.ahead);
    }

    private void evictLocked(int i, int i2, int i3) {
        int min;
        int i4 = 0;
        for (int i5 = 0; i5 < 360; i5++) {
            if (this.car.frames[i5] != null) {
                i4++;
            }
        }
        while (i4 > this.maxKeep) {
            int i6 = -1;
            int i7 = -1;
            for (int i8 = 0; i8 < 360; i8++) {
                if (this.car.frames[i8] != null && !this.loading[i8]) {
                    int wrap = wrap((i8 - i) * i2);
                    int i9 = this.ahead * i3;
                    int i10 = 360 - (this.behind * i3);
                    if (wrap > i9 && wrap < i10 && (min = Math.min(wrap - i9, i10 - wrap)) > i6) {
                        i6 = min;
                        i7 = i8;
                    }
                }
            }
            if (i7 >= 0) {
                Bitmap bitmap = this.car.frames[i7];
                this.car.frames[i7] = null;
                this.car.head[i7] = null;
                this.car.tail[i7] = null;
                if (this.pool.size() < 6) {
                    this.pool.add(bitmap);
                }
                i4--;
            } else {
                return;
            }
        }
    }

    public void loaderLoop() {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inMutable = true;
        opts.inScaled = false;
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        while (true) {
            String pk = this.pack;
            int idx = -1;
            boolean lampsOnly = false;
            int g;
            int rgb;
            Bitmap reuse = null;
            // 1) Elegir (bajo lock) el siguiente cuadro que falta, cerca del ángulo actual.
            synchronized (this.lock) {
                int c = this.center;
                int d = this.dir;
                int st = this.stride;
                g = this.gen;
                rgb = this.rgbNow;
                evictLocked(c, d, st);
                for (int k = 0; k <= this.ahead + this.behind; k++) {
                    int f = wrap((d * st * offsetAt(k)) + c);
                    if (this.loading[f]) continue;
                    boolean needFrame = this.car.frames[f] == null || this.frameGen[f] != g;
                    boolean needLamp = this.needLamps && this.car.frames[f] != null && this.car.head[f] == null;
                    if (needFrame || needLamp) {
                        idx = f;
                        lampsOnly = !needFrame;
                        break;
                    }
                }
                if (idx < 0) {
                    try {
                        this.lock.wait(150L);
                    } catch (InterruptedException e) {
                        return;
                    }
                    continue;
                }
                this.loading[idx] = true;
                if (!lampsOnly) reuse = this.pool.poll();
            }
            // 2) Decodificar fuera del lock.
            final int i = idx;
            try {
                if (lampsOnly) {
                    Bitmap hd = readLamp(pk, "h", i);
                    Bitmap tl = readLamp(pk, "t", i);
                    synchronized (this.lock) {
                        if (this.car.frames[i] != null) {
                            this.car.head[i] = hd;
                            this.car.tail[i] = tl;
                        }
                    }
                } else {
                    byte[] mask = rgb == 0 ? null : readMask(pk, i);
                    Bitmap bmp = decodeFrame(pk, i, opts, reuse);
                    if (bmp != null) {
                        if (mask != null) {
                            CarRenderer.tintInPlace(bmp, mask, rgb, LREF);
                        }
                        Bitmap hd = this.needLamps ? readLamp(pk, "h", i) : null;
                        Bitmap tl = this.needLamps ? readLamp(pk, "t", i) : null;
                        synchronized (this.lock) {
                            Bitmap old = this.car.frames[i];
                            this.car.frames[i] = bmp;
                            this.car.head[i] = hd;
                            this.car.tail[i] = tl;
                            this.frameGen[i] = g;
                            if (old != null && old != bmp && this.pool.size() < 6) {
                                this.pool.add(old);
                            }
                        }
                    }
                }
                postInvalidate();
            } catch (OutOfMemoryError oom) {
                // Sin memoria: vaciar el pool y bajar la calidad automáticamente.
                synchronized (this.lock) {
                    this.pool.clear();
                }
                this.h.post(new Runnable() {
                    @Override
                    public void run() {
                        if (Prefs.geti(Prefs.QUALITY, 0) != 0 || CarView.this.tierNow >= 4) {
                            return;
                        }
                        Prefs.put(Prefs.AUTO_TIER, CarView.this.tierNow + 1);
                        CarView.this.applyQuality();
                    }
                });
                SystemClock.sleep(300L);
            } catch (Throwable th) {
                // Cuadro ilegible: marcarlo como hecho para no reintentar en bucle.
                SystemClock.sleep(50L);
                synchronized (this.lock) {
                    this.frameGen[i] = g;
                }
            } finally {
                synchronized (this.lock) {
                    this.loading[i] = false;
                }
            }
        }
    }

    private static int fileIdx(String str, int i) {
        return str.equals("car3d_hd") ? i : i / 2;
    }

    private Bitmap decodeFrame(String str, int i, BitmapFactory.Options options, Bitmap bitmap) throws Exception {
        Bitmap decodeStream;
        InputStream open = this.assets.open(String.format(Locale.US, "%s/c_%03d.webp", str, Integer.valueOf(fileIdx(str, i))));
        try {
            options.inBitmap = bitmap;
            try {
                decodeStream = BitmapFactory.decodeStream(open, null, options);
                options.inBitmap = null;
                try {
                    open.close();
                } catch (Throwable th) {
                }
            } catch (IllegalArgumentException e) {
                open.close();
                options.inBitmap = null;
                InputStream open2 = this.assets.open(String.format(Locale.US, "%s/c_%03d.webp", str, Integer.valueOf(fileIdx(str, i))));
                decodeStream = BitmapFactory.decodeStream(open2, null, options);
                options.inBitmap = null;
                try {
                    open2.close();
                } catch (Throwable th2) {
                }
            }
            return decodeStream;
        } catch (Throwable th3) {
            options.inBitmap = null;
            try {
                open.close();
            } catch (Throwable th4) {
            }
            throw th3;
        }
    }

    private byte[] readMask(String str, int i) throws Exception {
        InputStream open = this.assets.open(String.format(Locale.US, "%s/m_%03d.png", str, Integer.valueOf(fileIdx(str, i))));
        Bitmap decodeStream = BitmapFactory.decodeStream(open);
        open.close();
        int width = decodeStream.getWidth();
        int height = decodeStream.getHeight();
        int[] iArr = new int[width * height];
        decodeStream.getPixels(iArr, 0, width, 0, 0, width, height);
        decodeStream.recycle();
        byte[] bArr = new byte[width * height];
        for (int i2 = 0; i2 < iArr.length; i2++) {
            bArr[i2] = (byte) (iArr[i2] & 255);
        }
        return bArr;
    }

    private Bitmap readLamp(String str, String str2, int i) {
        try {
            InputStream open = this.assets.open(String.format(Locale.US, "%s/%s_%03d.png", str, str2, Integer.valueOf(fileIdx(str, i))));
            Bitmap decodeStream = BitmapFactory.decodeStream(open);
            open.close();
            Bitmap extractAlpha = decodeStream.extractAlpha();
            decodeStream.recycle();
            return extractAlpha;
        } catch (Throwable th) {
            return null;
        }
    }

    public void setAnimating(boolean z) {
        if (!z) {
            stopLoop();
        } else {
            kick();
        }
    }

    private void stopLoop() {
        this.running = false;
        Choreographer.getInstance().removeFrameCallback(this.vsync);
    }

    private void updateNeon(float f) {
        float f2;
        long currentTimeMillis = System.currentTimeMillis();
        if (currentTimeMillis - this.neonRead > 400) {
            this.neonRead = currentTimeMillis;
            this.neonOn = Prefs.getb(Prefs.NEON_ON, true);
            this.car.platform = this.forcePlatform || Prefs.geti(Prefs.DESIGN, 0) == 0;
            this.neonMode = Prefs.geti(Prefs.NEON_MODE, 0);
            this.neonBase = Prefs.geti(Prefs.NEON_COLOR, 1986815);
            this.neonSpeed = Math.max(1.0f, Prefs.getf(Prefs.NEON_SPEED, 3.5f));
            this.neonMax = Math.max(0.2f, Math.min(1.0f, Prefs.getf(Prefs.NEON_LEVEL, 100.0f) / 100.0f));
        }
        if (this.neonOn) {
            this.neonT += f;
            int i = this.neonBase;
            if (this.neonMode == 0) {
                f2 = ((0.5f - (((float) Math.cos((float) ((this.neonT / this.neonSpeed) * 6.2831853d))) * 0.5f)) * 0.82f) + 0.18f;
            } else if (this.neonMode == 2) {
                i = Prefs.hsvToRgb(((this.neonT / (this.neonSpeed * 2.0f)) * 360.0f) % 360.0f, 1.0f, 1.0f);
                f2 = 1.0f;
            } else {
                f2 = 1.0f;
            }
            this.car.neonRgb = i;
            this.car.neonLevel = f2 * this.neonMax;
            return;
        }
        this.car.neonLevel = CarRenderer.EXT_T;
    }

    private void kick() {
        if (!this.running && isShown()) {
            this.running = true;
            this.lastNs = System.nanoTime();
            Choreographer.getInstance().postFrameCallback(this.vsync);
            return;
        }
        invalidate();
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        kick();
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopLoop();
    }

    @Override // android.view.View
    protected void onVisibilityChanged(View view, int i) {
        super.onVisibilityChanged(view, i);
        if (i == 0) {
            kick();
        } else {
            stopLoop();
        }
    }

    private static float wrap180(float f) {
        float f2 = f % 360.0f;
        if (f2 > 180.0f) {
            f2 -= 360.0f;
        }
        return f2 < -180.0f ? f2 + 360.0f : f2;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        long uptimeMillis = SystemClock.uptimeMillis();
        long nanoTime = System.nanoTime();
        float min = Math.min(0.1f, (nanoTime - this.lastNs) / 1.0E9f);
        this.lastNs = nanoTime;
        int iVar = Prefs.geti(Prefs.ROT_MODE, 0);
        float f = this.lightsOn ? 1.0f : 0.0f;
        this.light += (f - this.light) * Math.min(1.0f, 7.0f * min);
        if (Math.abs(f - this.light) < 0.01f) {
            this.light = f;
        }
        int i = this.stride;
        int wrap = wrap(((int) Math.floor((this.angle / 1.0f) / i)) * i);
        float f2 = (this.car.frames[wrap] == null || this.car.frames[wrap(wrap + i)] == null) ? 0.35f : 1.0f;
        if (!this.down && !this.hold) {
            if (iVar == 0) {
                this.vel = (((360.0f / Math.max(6.0f, Prefs.getf(Prefs.SPIN_PERIOD, 20.0f))) - this.vel) * Math.min(1.0f, 0.7f * min)) + this.vel;
                this.angle = (f2 * this.vel * min) + this.angle;
            } else if (iVar == 2) {
                this.vel *= (float) Math.pow(0.03d, min);
                if (Math.abs(this.vel) < 1.0f) {
                    this.vel = CarRenderer.EXT_T;
                }
                this.angle += this.vel * min;
            } else {
                this.vel = CarRenderer.EXT_T;
                if (iVar == 1 && this.angle != CarRenderer.EXT_T && uptimeMillis - this.releasedAt > 1200) {
                    float wrap180 = wrap180(this.angle) * ((float) Math.pow(0.04d, min));
                    if (Math.abs(wrap180) < 0.2f) {
                        wrap180 = CarRenderer.EXT_T;
                    }
                    this.angle = wrap180;
                }
            }
        }
        this.angle %= 360.0f;
        if (this.angle < CarRenderer.EXT_T) {
            this.angle += 360.0f;
        }
        boolean z = iVar == 1 && !this.down && this.angle == CarRenderer.EXT_T;
        this.swayW = (Math.min(1.0f, (z ? 1.2f : 8.0f) * min) * ((z ? 1.0f : CarRenderer.EXT_T) - this.swayW)) + this.swayW;
        if (Math.abs((z ? 1.0f : CarRenderer.EXT_T) - this.swayW) < 0.002f) {
            this.swayW = z ? 1.0f : CarRenderer.EXT_T;
        }
        this.phase = ((min / Math.max(3.0f, Prefs.getf(Prefs.SWAY_PERIOD, 10.0f))) * 6.2831855f) + this.phase;
        if (this.phase > 6.2831855f) {
            this.phase -= 6.2831855f;
        }
        float fVar = this.angle + (this.swayW * Prefs.getf(Prefs.SWAY_AMP, 18.0f) * ((float) Math.sin(this.phase)));
        int wrap2 = wrap(((int) Math.floor((fVar / 1.0f) / i)) * i);
        float wrap1802 = wrap180(fVar - this.lastShown);
        this.lastShown = fVar;
        if (wrap1802 > 0.05f) {
            this.dir = 1;
        } else if (wrap1802 < -0.05f) {
            this.dir = -1;
        }
        if (wrap2 != this.lastIdx) {
            this.lastIdx = wrap2;
            this.center = wrap2;
            wake();
        }
        updateNeon(min);
        this.car.crossfade = this.tierFade && Math.abs(this.vel) < 150.0f;
        checkHealth(min);
        this.car.draw(canvas, this.ox, this.oy, this.unit, fVar, this.light);
        if (!(iVar >= 2 && this.vel == CarRenderer.EXT_T && !this.down && this.light == f && (!this.neonOn || this.neonMode == 1)) || !this.running) {
            return;
        }
        stopLoop();
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int iVar = Prefs.geti(Prefs.ROT_MODE, 0);
        switch (motionEvent.getActionMasked()) {
            case ObdUi.TAB_PANEL /* 0 */:
                if (!this.forcePlatform && Prefs.geti(Prefs.DESIGN, 0) > 0) {
                    float x = motionEvent.getX();
                    float y = motionEvent.getY();
                    if (x < this.ox + (53.2f * this.unit) || x > this.ox + (706.8f * this.unit) || y < this.oy + (40.0f * this.unit) || y > this.oy + (291.0f * this.unit)) {
                        return false;
                    }
                }
                this.down = true;
                this.dragging = false;
                this.longFired = false;
                float x2 = motionEvent.getX();
                this.lastX = x2;
                this.downX = x2;
                this.downY = motionEvent.getY();
                this.lastMoveT = SystemClock.uptimeMillis();
                this.vel = CarRenderer.EXT_T;
                getParent().requestDisallowInterceptTouchEvent(true);
                kick();
                this.h.postDelayed(this.longPress, 700L);
                return true;
            case ObdUi.TAB_SENSORS /* 1 */:
            case ObdUi.TAB_CHARTS /* 3 */:
                this.h.removeCallbacks(this.longPress);
                if (this.down && !this.dragging && !this.longFired && motionEvent.getActionMasked() == 1 && this.listener != null) {
                    this.listener.onCarTap();
                }
                if (SystemClock.uptimeMillis() - this.lastMoveT > 90) {
                    this.vel = CarRenderer.EXT_T;
                }
                this.vel = Math.max(-720.0f, Math.min(720.0f, this.vel));
                this.down = false;
                this.releasedAt = SystemClock.uptimeMillis();
                kick();
                return true;
            case ObdUi.TAB_FAULTS /* 2 */:
                float x3 = motionEvent.getX() - this.lastX;
                if (!this.dragging && Math.abs(motionEvent.getX() - this.downX) > this.slop * 1.5f) {
                    this.dragging = true;
                    this.h.removeCallbacks(this.longPress);
                }
                if (this.dragging && iVar != 3) {
                    float max = ((-x3) / Math.max(1.0f, this.unit)) * 0.55f;
                    this.angle += max;
                    long uptimeMillis = SystemClock.uptimeMillis();
                    this.vel = ((max / (Math.max(1.0f, uptimeMillis - this.lastMoveT) / 1000.0f)) * 0.4f) + (this.vel * 0.6f);
                    this.lastMoveT = uptimeMillis;
                }
                this.lastX = motionEvent.getX();
                return true;
            default:
                return super.onTouchEvent(motionEvent);
        }
    }
}
