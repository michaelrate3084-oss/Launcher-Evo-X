package com.lancerx.launcher.gfx;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;

/**
 * Tacómetro redondo de cara de color (estilo cluster deportivo): bisel oscuro con marcas finas,
 * cara con degradado, números grandes en cursiva que se "encienden" al pasar la aguja,
 * aguja fina con brillo y un centro oscuro donde va la velocidad.
 *
 * Lo comparten el tema "Tacómetro rojo" y la intro, para que se vean idénticos.
 * Es un componente de dibujo puro: no reserva memoria por cuadro (los degradados y las
 * marcas se calculan una vez en configure()).
 */
public final class TachDial {
    /** El 0 queda abajo; el arco gira en sentido horario hasta el lado derecho. */
    public static final float START = 100f;
    public static final float SWEEP = 260f;
    /** Escala del dial en miles de RPM (0..9). */
    public static final float MAX_K = 9f;

    private static final Typeface TF_NUM = Typeface.create("sans-serif-condensed", Typeface.BOLD_ITALIC);
    private static final Typeface TF_TXT = Typeface.create("sans-serif-medium", Typeface.NORMAL);

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint t = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float cx, cy, r;
    private int base;
    private boolean ready;
    private RadialGradient bezel, face, hub;
    private float[] fine = new float[0];
    private float[] minor = new float[0];
    private float[] major = new float[0];
    private final float[] numXY = new float[(int) MAX_K * 2 + 2];

    public TachDial() {
        t.setTextAlign(Paint.Align.CENTER);
    }

    public static int shade(int c, float k) {
        return Color.rgb(clamp255(Color.red(c) * k), clamp255(Color.green(c) * k), clamp255(Color.blue(c) * k));
    }

    public static int mix(int a, int b, float k) {
        return Color.rgb(
                clamp255(Color.red(a) + (Color.red(b) - Color.red(a)) * k),
                clamp255(Color.green(a) + (Color.green(b) - Color.green(a)) * k),
                clamp255(Color.blue(a) + (Color.blue(b) - Color.blue(a)) * k));
    }

    private static int clamp255(float v) {
        return v < 0 ? 0 : (v > 255 ? 255 : (int) v);
    }

    private static int a255(float v) {
        return clamp255(255f * v);
    }

    private static int argb(float alpha, int rgb) {
        return Color.argb(a255(alpha), Color.red(rgb), Color.green(rgb), Color.blue(rgb));
    }

    private static float rad(float deg) {
        return (float) Math.toRadians(deg);
    }

    /** Centro, radio y color base de la cara. Recalcula solo si algo cambió. */
    public void configure(float cx, float cy, float r, int baseColor) {
        baseColor |= 0xFF000000;
        if (ready && cx == this.cx && cy == this.cy && r == this.r && baseColor == this.base) return;
        this.cx = cx;
        this.cy = cy;
        this.r = r;
        this.base = baseColor;

        bezel = new RadialGradient(cx - 0.3f * r, cy - 0.35f * r, 1.4f * r,
                new int[]{0xFF3A3B41, 0xFF121317}, null, Shader.TileMode.CLAMP);
        int light = mix(baseColor, 0xFFFFA24A, 0.30f);
        face = new RadialGradient(cx - 0.12f * r, cy + 0.08f * r, 0.95f * r,
                new int[]{light, baseColor, shade(baseColor, 0.50f)},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP);
        hub = new RadialGradient(cx, cy - 0.10f * r, 0.46f * r,
                new int[]{0xFF202127, 0xFF050506}, null, Shader.TileMode.CLAMP);

        // Marcas finas del bisel (cada 3°)
        fine = new float[120 * 4];
        for (int i = 0; i < 120; i++) {
            float a = rad(i * 3f);
            float cs = (float) Math.cos(a), sn = (float) Math.sin(a);
            fine[i * 4] = cx + cs * 0.925f * r;
            fine[i * 4 + 1] = cy + sn * 0.925f * r;
            fine[i * 4 + 2] = cx + cs * 0.975f * r;
            fine[i * 4 + 3] = cy + sn * 0.975f * r;
        }

        // Marcas de la cara: cada 0.2k, las enteras más largas.
        int nMinor = 0, nMajor = 0;
        float[] mi = new float[((int) MAX_K * 5) * 4];
        float[] ma = new float[((int) MAX_K + 1) * 4];
        for (int s = 0; s <= (int) MAX_K * 5; s++) {
            float k = s / 5f;
            float a = rad(START + SWEEP * k / MAX_K);
            float cs = (float) Math.cos(a), sn = (float) Math.sin(a);
            boolean isMajor = s % 5 == 0;
            float r0 = (isMajor ? 0.77f : 0.81f) * r;
            float r1 = 0.85f * r;
            float[] dst = isMajor ? ma : mi;
            int di = isMajor ? nMajor : nMinor;
            if (di + 4 > dst.length) continue;
            dst[di] = cx + cs * r0;
            dst[di + 1] = cy + sn * r0;
            dst[di + 2] = cx + cs * r1;
            dst[di + 3] = cy + sn * r1;
            if (isMajor) nMajor += 4; else nMinor += 4;
        }
        minor = java.util.Arrays.copyOf(mi, nMinor);
        major = java.util.Arrays.copyOf(ma, nMajor);

        // Posición de los números
        for (int k = 0; k <= (int) MAX_K; k++) {
            float a = rad(START + SWEEP * k / MAX_K);
            numXY[k * 2] = cx + (float) Math.cos(a) * 0.62f * r;
            numXY[k * 2 + 1] = cy + (float) Math.sin(a) * 0.62f * r;
        }
        ready = true;
    }

    /** Ángulo (grados) de la aguja para un valor en miles de RPM. */
    public static float angleFor(float rpmK) {
        float k = rpmK < 0 ? 0 : (rpmK > MAX_K + 0.3f ? MAX_K + 0.3f : rpmK);
        return START + SWEEP * k / MAX_K;
    }

    /**
     * @param rpmK        miles de RPM (0..9)
     * @param alpha       opacidad global 0..1
     * @param centerText  texto grande del centro (velocidad); puede ser null
     * @param centerUnit  texto pequeño bajo el número; puede ser null
     */
    public void draw(Canvas c, float rpmK, float alpha, String centerText, String centerUnit) {
        if (!ready || alpha <= 0.002f) return;

        // 1) Bisel con marcas finas
        p.setStyle(Paint.Style.FILL);
        p.setShader(bezel);
        p.setAlpha(a255(alpha));
        c.drawCircle(cx, cy, r, p);
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.BUTT);
        p.setStrokeWidth(Math.max(1f, r * 0.008f));
        p.setColor(argb(alpha * 0.55f, 0xFF9A9CA6));
        c.drawLines(fine, p);
        p.setStrokeWidth(Math.max(1.5f, r * 0.012f));
        p.setColor(argb(alpha * 0.9f, 0xFF050506));
        c.drawCircle(cx, cy, 0.905f * r, p);

        // 2) Cara de color
        p.setStyle(Paint.Style.FILL);
        p.setShader(face);
        p.setAlpha(a255(alpha));
        c.drawCircle(cx, cy, 0.90f * r, p);
        p.setShader(null);

        // 3) Marcas de la cara
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(Math.max(1.5f, r * 0.007f));
        p.setColor(argb(alpha * 0.55f, shade(base, 0.38f)));
        c.drawLines(minor, p);
        p.setStrokeWidth(Math.max(2f, r * 0.014f));
        p.setColor(argb(alpha * 0.85f, shade(base, 0.30f)));
        c.drawLines(major, p);

        // 4) Números: oscuros hasta que la aguja los alcanza, luego se encienden.
        t.setTypeface(TF_NUM);
        t.setTextSize(r * 0.235f);
        int dark = shade(base, 0.40f);
        for (int k = 0; k <= (int) MAX_K; k++) {
            boolean lit = rpmK + 0.12f >= k;
            t.setColor(lit ? argb(alpha, 0xFFFFEEE6) : argb(alpha * 0.92f, dark));
            c.drawText(String.valueOf(k), numXY[k * 2], numXY[k * 2 + 1] + r * 0.085f, t);
        }

        // 5) Centro oscuro
        p.setStyle(Paint.Style.FILL);
        p.setShader(hub);
        p.setAlpha(a255(alpha));
        c.drawCircle(cx, cy, 0.41f * r, p);
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1.5f, r * 0.012f));
        p.setColor(argb(alpha * 0.9f, 0xFF3C3E46));
        c.drawCircle(cx, cy, 0.41f * r, p);

        // 6) Aguja: brillo + línea fina + cola corta
        float ang = rad(angleFor(rpmK));
        float cs = (float) Math.cos(ang), sn = (float) Math.sin(ang);
        int needle = mix(base, 0xFFFFC8A0, 0.65f);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(Math.max(4f, r * 0.04f));
        p.setColor(argb(alpha * 0.22f, needle));
        c.drawLine(cx - cs * 0.10f * r, cy - sn * 0.10f * r, cx + cs * 0.86f * r, cy + sn * 0.86f * r, p);
        p.setStrokeWidth(Math.max(2f, r * 0.016f));
        p.setColor(argb(alpha, needle));
        c.drawLine(cx - cs * 0.10f * r, cy - sn * 0.10f * r, cx + cs * 0.86f * r, cy + sn * 0.86f * r, p);

        // Eje de la aguja
        p.setStyle(Paint.Style.FILL);
        p.setColor(argb(alpha, 0xFF08080A));
        c.drawCircle(cx, cy, 0.062f * r, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(2f, r * 0.016f));
        p.setColor(argb(alpha, mix(base, 0xFFFF6A50, 0.4f)));
        c.drawCircle(cx, cy, 0.062f * r, p);

        // 7) Velocidad en el centro, bajo el eje
        if (centerText != null) {
            t.setTypeface(TF_NUM);
            t.setTextSize(r * 0.20f);
            t.setColor(argb(alpha, 0xFFFFFFFF));
            c.drawText(centerText, cx, cy + 0.27f * r, t);
        }
        if (centerUnit != null) {
            t.setTypeface(TF_TXT);
            t.setTextSize(r * 0.065f);
            t.setColor(argb(alpha * 0.9f, 0xFF9AA0AE));
            c.drawText(centerUnit, cx, cy + 0.34f * r, t);
        }
    }
}
