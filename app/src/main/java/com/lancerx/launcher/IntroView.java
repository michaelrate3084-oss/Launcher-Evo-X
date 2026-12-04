package com.lancerx.launcher;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import java.io.InputStream;
import java.util.Locale;

/**
 * Intro unificada: faros → tacómetro que barre → el auto viaja a su lugar y el launcher aparece.
 *
 * Línea de tiempo (ms):
 *   0-250     negro
 *   250-700   faros con parpadeo
 *   700-1150  aparece el auto (de frente)
 *   900-1400  aparece el tacómetro; "EVO X" con barrido de luz
 *   1150-2400 la aguja sube, sostiene y baja (el sonido del motor va con ella)
 *   2400-3500 el auto se desliza y encoge hasta su posición real; el tacómetro se encoge y se
 *             desvanece; el launcher se revela debajo; el auto real toma el relevo al final
 *
 * Es ligera a propósito: solo existe mientras se reproduce, usa un único cuadro del auto (640x303)
 * y una máscara de faros que se liberan en release(). Un toque la salta.
 */
public final class IntroView extends View {

    /** Quien muestra el launcher debajo. */
    public interface Host {
        /** Rectángulo (en coordenadas de esta vista) donde queda el auto real. false si aún no hay layout. */
        boolean getCarTarget(RectF out);

        /** reveal: 0..1 cuánto se ve el launcher; carAlpha: 0..1 cuánto se ve el auto real. */
        void onIntroFrame(float reveal, float carAlpha);

        /** La intro terminó (o se saltó/cortó): dejar todo visible y normal. */
        void onIntroEnd();
    }

    /** Cuadro del set car3d en el que el auto queda de frente. */
    public static final int FRONT_FRAME = 157;
    private static final String PACK = "car3d";

    private static final long T_LAMPS = 250;
    private static final long T_BODY0 = 700;
    private static final long T_BODY1 = 1150;
    private static final long T_RING0 = 900;
    private static final long T_REV0 = 1150;
    private static final long T_REV1 = 1950;
    private static final long T_HOLD1 = 2050;
    private static final long T_REV2 = 2400;
    private static final long T_TRANS = 2400;
    private static final long T_END = 3500;

    private static final float ARC_START = 135f;
    private static final float ARC_SWEEP = 270f;

    private final AssetManager assets;
    private Host host;
    private MediaPlayer mp;

    private Bitmap body;
    private Bitmap lamps;
    private float lampCy = 0.55f, lampLx = 0.43f, lampRx = 0.75f;

    // Pinturas (se crean una vez)
    private final Paint bodyPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint lampPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint redTickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint needlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint numPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint unitPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markXPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix tmpM = new Matrix();
    private SweepGradient arcShader;
    private LinearGradient markShader;

    private final RectF carRect = new RectF();
    private final RectF center = new RectF();
    private final RectF target = new RectF();
    private final RectF arcRect = new RectF();

    // Geometría del tacómetro
    private float cx, cy, R;
    private float[] minorTicks = new float[0];
    private float[] majorTicks = new float[0];
    private float[] redTicks = new float[0];
    private float[] labelXY = new float[0];
    private String[] labels = new String[0];
    private int dispMax = 240;
    private float unitMul = 1f;
    private String unitText = "km/h";
    private boolean geoReady;

    private long start;
    private boolean playing;
    private boolean targetOk;

    public IntroView(Context ctx) {
        super(ctx);
        this.assets = ctx.getAssets();
        lampPaint.setColor(Color.rgb(225, 238, 255));
        lampPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
        glowPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
        arcGlowPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));

        tickPaint.setColor(Color.rgb(205, 212, 225));
        tickPaint.setStrokeCap(Paint.Cap.ROUND);
        redTickPaint.setColor(Color.rgb(235, 55, 55));
        redTickPaint.setStrokeCap(Paint.Cap.ROUND);
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setColor(Color.rgb(90, 98, 112));
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
        arcGlowPaint.setStyle(Paint.Style.STROKE);
        arcGlowPaint.setStrokeCap(Paint.Cap.ROUND);
        needlePaint.setStrokeCap(Paint.Cap.ROUND);
        labelPaint.setColor(Color.rgb(170, 178, 192));
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        numPaint.setColor(Color.WHITE);
        numPaint.setTextAlign(Paint.Align.CENTER);
        numPaint.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD_ITALIC));
        unitPaint.setColor(Color.rgb(150, 160, 178));
        unitPaint.setTextAlign(Paint.Align.CENTER);
        unitPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        markPaint.setTextAlign(Paint.Align.LEFT);
        markPaint.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD_ITALIC));
        markXPaint.setTextAlign(Paint.Align.LEFT);
        markXPaint.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD_ITALIC));
        markXPaint.setColor(Color.rgb(235, 40, 45));
        barPaint.setColor(Color.rgb(235, 40, 45));
        barPaint.setStrokeCap(Paint.Cap.ROUND);

        setVisibility(GONE);
        setClickable(true);
    }

    public boolean isPlaying() {
        return playing;
    }

    /** Arranca la intro. host recibe los avisos para mostrar el launcher debajo. */
    public void play(Host host) {
        this.host = host;
        if (!ensureLoaded()) {
            end();
            return;
        }
        this.target.setEmpty();
        this.targetOk = host != null && host.getCarTarget(this.target)
                && this.target.width() > 8 && this.target.height() > 8;
        geoReady = false;
        if (getWidth() > 0) {
            buildGeometry(getWidth(), getHeight());
        }
        startSound();
        this.start = SystemClock.uptimeMillis();
        this.playing = true;
        setVisibility(VISIBLE);
        bringToFront();
        postInvalidateOnAnimation();
    }

    /** Corta la intro (toque o la app se pausó) y deja todo normal. */
    public void stop() {
        if (!playing) return;
        end();
    }

    private void end() {
        playing = false;
        stopSound();
        setVisibility(GONE);
        Host h = host;
        host = null;
        if (h != null) h.onIntroEnd();
    }

    /** Libera los bitmaps (llamar en onTrimMemory / onDestroy). */
    public void release() {
        if (playing) return;
        if (body != null) { body.recycle(); body = null; }
        if (lamps != null) { lamps.recycle(); lamps = null; }
    }

    // ------------------------------------------------------------------ sonido

    private void startSound() {
        stopSound();
        try {
            if (!Prefs.getb(Prefs.INTRO_SOUND, true)) return;
            AudioManager am = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
            // Si ya suena música, no encimar la intro.
            if (am != null && am.isMusicActive()) return;
            mp = MediaPlayer.create(getContext(), com.lancerx.launcher.R.raw.intro);
            if (mp != null) {
                mp.setVolume(0.8f, 0.8f);
                mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                    @Override
                    public void onCompletion(MediaPlayer m) {
                        stopSound();
                    }
                });
                mp.start();
            }
        } catch (Throwable t) {
            stopSound();
        }
    }

    private void stopSound() {
        MediaPlayer m = mp;
        mp = null;
        if (m != null) {
            try { m.stop(); } catch (Throwable ignored) { }
            try { m.release(); } catch (Throwable ignored) { }
        }
    }

    // ------------------------------------------------------------------ carga

    private boolean ensureLoaded() {
        if (body != null && lamps != null) return true;
        try {
            body = decode(String.format(Locale.US, "%s/c_%03d.webp", PACK, FRONT_FRAME));
            Bitmap raw = decode(String.format(Locale.US, "%s/h_%03d.png", PACK, FRONT_FRAME));
            lamps = raw.extractAlpha();
            findLampCenters(raw);
            raw.recycle();
            return true;
        } catch (Throwable t) {
            release();
            return false;
        }
    }

    private Bitmap decode(String path) throws Exception {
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
        lampLx = lw > 0 ? (float) (lx / lw / w) : 0.43f;
        lampRx = rw > 0 ? (float) (rx / rw / w) : 0.75f;
    }

    // ------------------------------------------------------------- geometría

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        if (playing) buildGeometry(w, h);
    }

    private static int niceRound(float v) {
        return Math.max(10, Math.round(v / 10f) * 10);
    }

    private void buildGeometry(int w, int h) {
        if (w <= 0 || h <= 0) return;
        cx = w / 2f;
        cy = h * 0.47f;
        R = Math.min(h * 0.40f, w * 0.30f);

        // Unidades y máximo igual que el velocímetro del launcher.
        int kmhMax = Prefs.geti(Prefs.SPEED_MAX, ObdData.HN);
        boolean mph = Prefs.getb(Prefs.UNIT_MPH, false);
        unitMul = mph ? 0.621371f : 1f;
        unitText = mph ? "mph" : "km/h";
        dispMax = mph ? niceRound(kmhMax * unitMul) : Math.max(10, kmhMax);

        int majorStep = dispMax > 150 ? 20 : 10;
        int minorStep = majorStep / 2;
        int nMinor = dispMax / minorStep + 1;
        float redFrom = dispMax * 0.85f;

        float[] mi = new float[nMinor * 4];
        float[] ma = new float[nMinor * 4];
        float[] rd = new float[nMinor * 4];
        float[] lab = new float[nMinor * 2];
        String[] labs = new String[nMinor];
        int ni = 0, na = 0, nr = 0, nl = 0;
        for (int i = 0; i < nMinor; i++) {
            int val = i * minorStep;
            boolean isMajor = val % majorStep == 0;
            float ang = (float) Math.toRadians(ARC_START + ARC_SWEEP * val / dispMax);
            float cs = (float) Math.cos(ang), sn = (float) Math.sin(ang);
            float r0 = isMajor ? 0.86f * R : 0.91f * R;
            float r1 = 0.97f * R;
            float[] dst;
            int di;
            if (isMajor) {
                if (val >= redFrom) { dst = rd; di = nr; nr += 4; } else { dst = ma; di = na; na += 4; }
            } else {
                dst = mi; di = ni; ni += 4;
            }
            dst[di] = cx + cs * r0; dst[di + 1] = cy + sn * r0;
            dst[di + 2] = cx + cs * r1; dst[di + 3] = cy + sn * r1;
            if (isMajor && (val / majorStep) % 2 == 0) {
                lab[nl * 2] = cx + cs * 0.72f * R;
                lab[nl * 2 + 1] = cy + sn * 0.72f * R;
                labs[nl] = String.valueOf(val);
                nl++;
            }
        }
        minorTicks = java.util.Arrays.copyOf(mi, ni);
        majorTicks = java.util.Arrays.copyOf(ma, na);
        redTicks = java.util.Arrays.copyOf(rd, nr);
        labelXY = java.util.Arrays.copyOf(lab, nl * 2);
        labels = java.util.Arrays.copyOf(labs, nl);

        tickPaint.setStrokeWidth(Math.max(2f, R * 0.012f));
        redTickPaint.setStrokeWidth(Math.max(2f, R * 0.012f));
        float arcW = Math.max(4f, R * 0.04f);
        trackPaint.setStrokeWidth(arcW);
        arcPaint.setStrokeWidth(arcW);
        arcGlowPaint.setStrokeWidth(arcW * 2.6f);
        arcRect.set(cx - 0.80f * R, cy - 0.80f * R, cx + 0.80f * R, cy + 0.80f * R);
        labelPaint.setTextSize(R * 0.075f);
        numPaint.setTextSize(R * 0.27f);
        unitPaint.setTextSize(R * 0.085f);
        needlePaint.setStrokeWidth(Math.max(3f, R * 0.016f));

        // Degradado de la barra: azul-blanco → rojo (0 = inicio del arco, 135°).
        arcShader = new SweepGradient(cx, cy,
                new int[]{Color.rgb(120, 190, 255), Color.rgb(235, 245, 255), Color.rgb(255, 120, 90), Color.rgb(235, 40, 45), Color.rgb(235, 40, 45)},
                new float[]{0f, 0.45f, 0.64f, 0.75f, 1f});
        tmpM.setRotate(ARC_START, cx, cy);
        arcShader.setLocalMatrix(tmpM);
        arcPaint.setShader(arcShader);

        // Wordmark "EVO X": tamaño y degradado con brillo que barre.
        float ms = R * 0.21f;
        markPaint.setTextSize(ms);
        markXPaint.setTextSize(ms);
        markShader = new LinearGradient(-R * 0.5f, 0, R * 0.5f, 0,
                new int[]{Color.rgb(200, 205, 215), Color.WHITE, Color.rgb(200, 205, 215)},
                new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
        markPaint.setShader(markShader);

        // Rectángulo del auto centrado dentro del aro.
        float bw = R * 1.55f;
        float bh = bw * body.getHeight() / body.getWidth();
        float ccy = cy + R * 0.14f;
        center.set(cx - bw / 2f, ccy - bh / 2f, cx + bw / 2f, ccy + bh / 2f);
        geoReady = true;
    }

    // --------------------------------------------------------------- entrada

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (playing && e.getAction() == MotionEvent.ACTION_DOWN) {
            stop();
        }
        return true;
    }

    // ----------------------------------------------------------------- tiempo

    private static float clamp01(float v) {
        return v < 0 ? 0 : (v > 1 ? 1 : v);
    }

    private static float smooth(float v) {
        v = clamp01(v);
        return v * v * (3 - 2 * v);
    }

    private static float easeInOut(float v) {
        v = clamp01(v);
        return v < 0.5f ? 4 * v * v * v : 1 - (float) Math.pow(-2 * v + 2, 3) / 2f;
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static int a255(float v) {
        return (int) (255 * clamp01(v));
    }

    /** Encendido con dos parpadeos, como un faro de xenón al arrancar. */
    private static float lampLevel(long t) {
        if (t < T_LAMPS) return 0;
        long k = t - T_LAMPS;
        if (k < 60) return 0.9f;
        if (k < 120) return 0.1f;
        if (k < 170) return 1f;
        if (k < 220) return 0.35f;
        return 0.55f + 0.45f * smooth((k - 220) / 250f);
    }

    /** Valor del tacómetro 0..1: sube acelerando, sostiene con temblor y baja. */
    private static float gaugeValue(long t) {
        if (t < T_REV0) return 0;
        if (t < T_REV1) {
            float u = (t - T_REV0) / (float) (T_REV1 - T_REV0);
            return 0.93f * u * u * (1.4f - 0.4f * u);
        }
        if (t < T_HOLD1) {
            return 0.93f + 0.015f * (float) Math.sin((t - T_REV1) / 100f * 6.2832f * 2f);
        }
        if (t < T_REV2) {
            float u = (t - T_HOLD1) / (float) (T_REV2 - T_HOLD1);
            return 0.93f * (1f - smooth(u));
        }
        return 0;
    }

    // ----------------------------------------------------------------- dibujo

    @Override
    protected void onDraw(Canvas c) {
        if (!playing || body == null) return;
        long t = SystemClock.uptimeMillis() - start;
        if (t >= T_END) {
            end();
            return;
        }
        if (!geoReady) {
            buildGeometry(getWidth(), getHeight());
            if (!geoReady) { postInvalidateOnAnimation(); return; }
        }

        // Fase de transición.
        float r = t >= T_TRANS ? clamp01((t - T_TRANS) / (float) (T_END - T_TRANS)) : 0f;
        float p = easeInOut(r);
        float reveal = smooth(r);
        float realCar = smooth((p - 0.80f) / 0.20f);
        if (host != null) host.onIntroFrame(reveal, realCar);

        // 1) Fondo negro que deja ver el launcher.
        c.drawColor(Color.argb(a255(1f - reveal), 0, 0, 0));

        // 2) Auto: del centro del aro a su lugar real.
        if (targetOk) {
            carRect.set(lerp(center.left, target.left, p), lerp(center.top, target.top, p),
                    lerp(center.right, target.right, p), lerp(center.bottom, target.bottom, p));
        } else {
            carRect.set(center);
        }
        float bodyA = smooth((t - T_BODY0) / (float) (T_BODY1 - T_BODY0)) * (1f - realCar);
        if (bodyA > 0) {
            bodyPaint.setAlpha(a255(bodyA));
            c.drawBitmap(body, null, carRect, bodyPaint);
        }

        // 3) Faros + resplandor (se apagan al llegar; el auto real manda después).
        float lamp = lampLevel(t) * (1f - smooth(p * 1.8f));
        if (lamp > 0.001f) {
            lampPaint.setAlpha(a255(lamp));
            c.drawBitmap(lamps, null, carRect, lampPaint);
            float bw = carRect.width();
            float lr = bw * 0.22f;
            float ly = carRect.top + carRect.height() * lampCy;
            drawGlow(c, carRect.left + bw * lampLx, ly, lr, lamp);
            drawGlow(c, carRect.left + bw * lampRx, ly, lr, lamp);
            if (t < T_BODY1 + 200) {
                float flare = lamp * (1f - smooth((t - T_BODY0) / 600f) * 0.6f);
                drawGlow(c, carRect.centerX(), ly, getWidth() * 0.55f, flare * 0.3f);
            }
        }

        // 4) Tacómetro.
        float ringA = smooth((t - T_RING0) / 450f) * (1f - smooth(p * 1.6f));
        if (ringA > 0.002f) {
            float s = 1f - 0.35f * p;
            c.save();
            c.scale(s, s, cx, cy);
            drawGauge(c, ringA, gaugeValue(t));
            c.restore();
        }

        // 5) "EVO X".
        float markA = smooth((t - 1300) / 450f) * (1f - smooth(p * 2.5f));
        if (markA > 0.002f) {
            drawWordmark(c, markA, t);
        }

        postInvalidateOnAnimation();
    }

    private void drawGlow(Canvas c, float x, float y, float rad, float level) {
        if (rad <= 1 || level <= 0) return;
        int a = a255(level * 0.78f);
        glowPaint.setShader(new RadialGradient(x, y, rad,
                new int[]{Color.argb(a, 235, 244, 255), Color.argb(a / 4, 150, 190, 255), 0},
                new float[]{0f, 0.25f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, rad, glowPaint);
        glowPaint.setShader(null);
    }

    private void drawGauge(Canvas c, float a, float v) {
        // Marcas
        tickPaint.setAlpha(a255(a * 0.85f));
        redTickPaint.setAlpha(a255(a));
        c.drawLines(minorTicks, tickPaint);
        c.drawLines(majorTicks, tickPaint);
        c.drawLines(redTicks, redTickPaint);

        // Números
        labelPaint.setAlpha(a255(a * 0.9f));
        for (int i = 0; i < labels.length; i++) {
            c.drawText(labels[i], labelXY[i * 2], labelXY[i * 2 + 1] + R * 0.027f, labelPaint);
        }

        // Pista y barra activa (con resplandor)
        trackPaint.setAlpha(a255(a * 0.55f));
        c.drawArc(arcRect, ARC_START, ARC_SWEEP, false, trackPaint);
        if (v > 0.002f) {
            arcGlowPaint.setShader(arcShader);
            arcGlowPaint.setAlpha(a255(a * 0.22f));
            c.drawArc(arcRect, ARC_START, ARC_SWEEP * v, false, arcGlowPaint);
            arcPaint.setAlpha(a255(a));
            c.drawArc(arcRect, ARC_START, ARC_SWEEP * v, false, arcPaint);
        }

        // Aguja corta (no tapa al auto)
        float ang = (float) Math.toRadians(ARC_START + ARC_SWEEP * v);
        float cs = (float) Math.cos(ang), sn = (float) Math.sin(ang);
        needlePaint.setColor(Color.argb(a255(a), 255, 255, 255));
        c.drawLine(cx + cs * 0.56f * R, cy + sn * 0.56f * R, cx + cs * 0.97f * R, cy + sn * 0.97f * R, needlePaint);
        needlePaint.setColor(Color.argb(a255(a), 235, 40, 45));
        c.drawLine(cx + cs * 0.90f * R, cy + sn * 0.90f * R, cx + cs * 0.97f * R, cy + sn * 0.97f * R, needlePaint);

        // Lectura digital en el hueco inferior
        numPaint.setAlpha(a255(a));
        unitPaint.setAlpha(a255(a * 0.9f));
        c.drawText(String.valueOf(Math.round(v * dispMax)), cx, cy + 0.90f * R, numPaint);
        c.drawText(unitText, cx, cy + 1.0f * R, unitPaint);
    }

    private void drawWordmark(Canvas c, float a, long t) {
        String left = "E V O";
        String x = "X";
        float gap = R * 0.10f;
        float wl = markPaint.measureText(left);
        float wx = markXPaint.measureText(x);
        float total = wl + gap + wx;
        float bx = cx - total / 2f;
        float by = cy - R * 0.50f;

        float sweep = lerp(-R * 0.6f, total + R * 0.6f, clamp01((t - 1300) / 900f));
        tmpM.setTranslate(bx - R * 0.5f + sweep, 0);
        markShader.setLocalMatrix(tmpM);
        markPaint.setAlpha(a255(a));
        markXPaint.setAlpha(a255(a));
        c.drawText(left, bx, by, markPaint);
        c.drawText(x, bx + wl + gap, by, markXPaint);

        // Barra de acento que crece desde el centro.
        float k = smooth((t - 1400) / 450f);
        float half = total * 0.5f * k;
        barPaint.setStrokeWidth(Math.max(2f, R * 0.012f));
        barPaint.setAlpha(a255(a));
        c.drawLine(cx - half, by + R * 0.06f, cx + half, by + R * 0.06f, barPaint);
    }
}
