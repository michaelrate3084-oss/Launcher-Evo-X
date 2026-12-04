package com.lancerx.launcher;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import java.io.InputStream;

/**
 * Intro "faros primero": pantalla negra → se encienden los faros (con parpadeo)
 * → aparece el auto → se desvanece hacia el launcher.
 *
 * Ligera a propósito: solo existe mientras se reproduce (~1.7 s), usa un único
 * cuadro del auto de frente (640x303) y la máscara de los faros, que se decodifican
 * una sola vez y se liberan con release(). Un toque la salta.
 */
public final class IntroView extends View {
    /** Cuadro del set car3d en el que el auto queda de frente. */
    private static final int FRONT_FRAME = 157;
    private static final String PACK = "car3d";

    // Línea de tiempo (ms)
    private static final long T_BLACK = 250;   // negro inicial
    private static final long T_LAMPS = 800;   // faros encendidos (con parpadeo)
    private static final long T_BODY = 1350;   // el auto aparece
    private static final long T_END = 1700;    // se desvanece todo

    private final AssetManager assets;
    private Bitmap body;
    private Bitmap lamps;            // máscara alfa de los faros
    private float lampCx = 0.5f, lampLx = 0.3f, lampRx = 0.7f, lampCy = 0.55f;
    private final Paint bodyPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint lampPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF dst = new RectF();
    private long start;
    private boolean playing;
    private Runnable onDone;

    public IntroView(Context ctx) {
        super(ctx);
        this.assets = ctx.getAssets();
        lampPaint.setColor(Color.rgb(225, 238, 255));
        lampPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
        glowPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
        setVisibility(GONE);
        setClickable(true);
    }

    public boolean isPlaying() {
        return playing;
    }

    /** Arranca la intro. onDone se llama al terminar o al saltarla. */
    public void play(Runnable onDone) {
        if (!ensureLoaded()) {
            if (onDone != null) onDone.run();
            return;
        }
        this.onDone = onDone;
        this.start = SystemClock.uptimeMillis();
        this.playing = true;
        setAlpha(1f);
        setVisibility(VISIBLE);
        bringToFront();
        postInvalidateOnAnimation();
    }

    /** Corta la intro (p. ej. si la app se pausa). */
    public void stop() {
        if (!playing) return;
        playing = false;
        setVisibility(GONE);
        Runnable r = onDone;
        onDone = null;
        if (r != null) r.run();
    }

    /** Libera los bitmaps (llamar en onTrimMemory / onDestroy). */
    public void release() {
        if (playing) return;
        if (body != null) { body.recycle(); body = null; }
        if (lamps != null) { lamps.recycle(); lamps = null; }
    }

    private boolean ensureLoaded() {
        if (body != null && lamps != null) return true;
        try {
            body = decode(String.format(java.util.Locale.US, "%s/c_%03d.webp", PACK, FRONT_FRAME), false);
            Bitmap raw = decode(String.format(java.util.Locale.US, "%s/h_%03d.png", PACK, FRONT_FRAME), true);
            lamps = raw.extractAlpha();
            findLampCenters(raw);
            raw.recycle();
            return true;
        } catch (Throwable t) {
            release();
            return false;
        }
    }

    private Bitmap decode(String path, boolean alphaOnly) throws Exception {
        InputStream in = assets.open(path);
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inScaled = false;
            o.inPreferredConfig = Bitmap.Config.ARGB_8888;
            return BitmapFactory.decodeStream(in, null, o);
        } finally {
            in.close();
        }
    }

    /** Ubica el centro de cada faro (mitad izquierda / derecha de la máscara). */
    private void findLampCenters(Bitmap m) {
        int w = m.getWidth(), h = m.getHeight();
        int[] px = new int[w * h];
        m.getPixels(px, 0, w, 0, 0, w, h);
        double lx = 0, lw = 0, rx = 0, rw = 0, sy = 0, sw = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int a = px[y * w + x] >>> 24;
                if (a < 40) continue;
                if (x < w / 2) { lx += x * a; lw += a; } else { rx += x * a; rw += a; }
                sy += y * a; sw += a;
            }
        }
        if (sw <= 0) return;
        lampCy = (float) (sy / sw / h);
        lampLx = lw > 0 ? (float) (lx / lw / w) : 0.3f;
        lampRx = rw > 0 ? (float) (rx / rw / w) : 0.7f;
        lampCx = (lampLx + lampRx) / 2f;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (playing && e.getAction() == MotionEvent.ACTION_DOWN) {
            stop();
        }
        return true;
    }

    private static float clamp01(float v) {
        return v < 0 ? 0 : (v > 1 ? 1 : v);
    }

    private static float smooth(float v) {
        v = clamp01(v);
        return v * v * (3 - 2 * v);
    }

    /** Encendido con dos parpadeos, como un faro de xenón al arrancar. */
    private static float lampLevel(long t) {
        if (t < T_BLACK) return 0;
        long k = t - T_BLACK;
        if (k < 60) return 0.9f;
        if (k < 120) return 0.1f;
        if (k < 170) return 1f;
        if (k < 220) return 0.35f;
        return 0.55f + 0.45f * smooth((k - 220) / 250f);
    }

    @Override
    protected void onDraw(Canvas c) {
        if (!playing || body == null) return;
        long t = SystemClock.uptimeMillis() - start;
        if (t >= T_END) {
            stop();
            return;
        }

        c.drawColor(Color.BLACK);

        // Auto centrado, ocupando ~70% del ancho.
        int vw = getWidth(), vh = getHeight();
        float bw = vw * 0.70f;
        float bh = bw * body.getHeight() / body.getWidth();
        if (bh > vh * 0.8f) { bh = vh * 0.8f; bw = bh * body.getWidth() / body.getHeight(); }
        float left = (vw - bw) / 2f, top = (vh - bh) / 2f;
        dst.set(left, top, left + bw, top + bh);

        // 1) Carrocería: aparece entre T_LAMPS y T_BODY.
        float bodyA = smooth((t - T_LAMPS) / (float) (T_BODY - T_LAMPS));
        if (bodyA > 0) {
            bodyPaint.setAlpha((int) (255 * bodyA));
            c.drawBitmap(body, null, dst, bodyPaint);
        }

        // 2) Faros + resplandor.
        float lamp = lampLevel(t);
        if (lamp > 0) {
            lampPaint.setAlpha((int) (255 * lamp));
            c.drawBitmap(lamps, null, dst, lampPaint);
            float r = bw * 0.22f;
            drawGlow(c, left + bw * lampLx, top + bh * lampCy, r, lamp);
            drawGlow(c, left + bw * lampRx, top + bh * lampCy, r, lamp);
            // Haz horizontal tenue que cruza la pantalla.
            float flare = lamp * (1f - bodyA * 0.6f);
            drawGlow(c, left + bw * lampCx, top + bh * lampCy, vw * 0.55f, flare * 0.35f);
        }

        // 3) Desvanecido final hacia el launcher.
        if (t > T_BODY) {
            setAlpha(1f - smooth((t - T_BODY) / (float) (T_END - T_BODY)));
        }
        postInvalidateOnAnimation();
    }

    private void drawGlow(Canvas c, float x, float y, float r, float level) {
        if (r <= 1 || level <= 0) return;
        int a = (int) (200 * clamp01(level));
        glowPaint.setShader(new RadialGradient(x, y, r,
                new int[]{Color.argb(a, 235, 244, 255), Color.argb(a / 4, 150, 190, 255), 0},
                new float[]{0f, 0.25f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, glowPaint);
        glowPaint.setShader(null);
    }
}
