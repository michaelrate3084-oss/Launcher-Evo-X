package com.lancerx.launcher.gfx;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import com.lancerx.launcher.gfx.UiState;

public final class Designs {
    private float dx;
    private float e;
    private int hn;
    private float ox;
    private float oy;
    private UiState s;
    public static final String[] NAMES = {"Clásico", "Multimedia", "Navegación"};
    public static final int COUNT = NAMES.length;
    private static final float[][] ANCHOR = {new float[]{CarRenderer.EXT_T, CarRenderer.EXT_T, CarRenderer.EXT_T, CarRenderer.EXT_T}, new float[]{428.0f, 604.0f, 600.0f, 0.5f}, new float[]{1060.0f, 456.0f, 380.0f, 2.0f}};
    private static final Typeface TF = Typeface.create("sans-serif", 0);
    private static final Typeface TF_L = Typeface.create("sans-serif-light", 0);
    private static final Typeface TF_M = Typeface.create("sans-serif-medium", 0);
    private static final Typeface TF_B = Typeface.create("sans-serif", 1);
    private static final Typeface TF_BI = Typeface.create("sans-serif", 3);
    private static final Typeface TF_I = Typeface.create("sans-serif", 2);
    private final Paint p = new Paint(1);
    private final RectF r = new RectF();
    private final Path path = new Path();
    private final float[] hl = new float[96];
    private final float[] ht = new float[96];
    private final float[] hr = new float[96];
    private final float[] hb = new float[96];
    private final int[] hid = new int[96];
    private float u = 1.0f;
    private float dw = 1280.0f;

    public boolean isUsable(int i) {
        return i > 0 && i < COUNT;
    }

    public float[] anchor(int i) {
        return ANCHOR[Math.max(0, Math.min(COUNT - 1, i))];
    }

    private static float dwOf(int i, int i2) {
        return Math.max(1280.0f, (720.0f * i) / i2);
    }

    public float scale(int i, int i2) {
        return Math.min(i / dwOf(i, i2), i2 / 720.0f);
    }

    public float offX(int i, int i2) {
        return (i - (dwOf(i, i2) * scale(i, i2))) / 2.0f;
    }

    public float offY(int i, int i2) {
        return (i2 - (720.0f * scale(i, i2))) / 2.0f;
    }

    public float extra(int i, int i2) {
        return (dwOf(i, i2) - 1280.0f) / 2.0f;
    }

    private void at(Canvas canvas, float f) {
        canvas.restore();
        canvas.save();
        this.dx = this.e * f;
        canvas.translate(this.ox + (this.dx * this.u), this.oy);
        canvas.scale(this.u, this.u);
    }

    public int hit(int i, int i2, float f, float f2) {
        float scale = scale(i, i2);
        float offX = (f - offX(i, i2)) / scale;
        float offY = (f2 - offY(i, i2)) / scale;
        for (int i3 = this.hn - 1; i3 >= 0; i3--) {
            if (offX >= this.hl[i3] && offX <= this.hr[i3] && offY >= this.ht[i3] && offY <= this.hb[i3]) {
                return this.hid[i3];
            }
        }
        return -1;
    }

    private void addHit(int i, float f, float f2, float f3, float f4) {
        if (this.hn < this.hid.length) {
            this.hl[this.hn] = this.dx + f;
            this.ht[this.hn] = f2;
            this.hr[this.hn] = this.dx + f3;
            this.hb[this.hn] = f4;
            this.hid[this.hn] = i;
            this.hn++;
        }
    }

    private static int a(int i, int i2) {
        return (i << 24) | (16777215 & i2);
    }

    private void txt(Canvas canvas, String str, float f, float f2, float f3, int i, Typeface typeface, Paint.Align align) {
        this.p.setShader(null);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(i);
        this.p.setTypeface(typeface);
        this.p.setTextSize(f3);
        this.p.setTextAlign(align);
        if (str == null) {
            str = "";
        }
        canvas.drawText(str, f, f2, this.p);
    }

    private float tw(String str, float f, Typeface typeface) {
        this.p.setTypeface(typeface);
        this.p.setTextSize(f);
        Paint paint = this.p;
        if (str == null) {
            str = "";
        }
        return paint.measureText(str);
    }

    private void txtFit(Canvas canvas, String str, float f, float f2, float f3, float f4, float f5, int i, Typeface typeface, Paint.Align align) {
        String str2;
        if (str == null) {
            str = "";
        }
        float f6 = f4;
        while (f6 > f5 && tw(str, f6, typeface) > f3) {
            f6 -= 0.5f;
        }
        if (tw(str, f6, typeface) > f3) {
            int length = str.length();
            while (length > 1 && tw(str.substring(0, length) + "…", f6, typeface) > f3) {
                length--;
            }
            str2 = str.substring(0, length) + "…";
        } else {
            str2 = str;
        }
        txt(canvas, str2, f, f2, f6, i, typeface, align);
    }

    private void spaced(Canvas canvas, String str, float f, float f2, float f3, float f4, int i, Typeface typeface) {
        this.p.setShader(null);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setTypeface(typeface);
        this.p.setTextSize(f4);
        this.p.setColor(i);
        this.p.setTextAlign(Paint.Align.LEFT);
        float f5 = CarRenderer.EXT_T;
        float[] fArr = new float[str.length()];
        for (int i2 = 0; i2 < str.length(); i2++) {
            fArr[i2] = this.p.measureText(str.substring(i2, i2 + 1));
            f5 += fArr[i2];
        }
        float max = (f2 - f5) / Math.max(1, str.length() - 1);
        for (int i3 = 0; i3 < str.length(); i3++) {
            canvas.drawText(str.substring(i3, i3 + 1), f, f3, this.p);
            f += fArr[i3] + max;
        }
    }

    private void box(Canvas canvas, float f, float f2, float f3, float f4, float f5, int i, int i2, float f6) {
        this.r.set(f, f2, f3, f4);
        this.p.setShader(null);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(i);
        canvas.drawRoundRect(this.r, f5, f5, this.p);
        if ((i2 >>> 24) != 0) {
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(f6);
            this.p.setColor(i2);
            canvas.drawRoundRect(this.r, f5, f5, this.p);
            this.p.setStyle(Paint.Style.FILL);
        }
    }

    private void glass(Canvas canvas, float f, float f2, float f3, float f4, float f5) {
        box(canvas, f, f2, f3, f4, f5, 318767103, 687865855, 1.3f);
    }

    private void glow(Canvas canvas, float f, float f2, float f3, float f4, int i, int i2) {
        canvas.save();
        canvas.translate(f, f2);
        canvas.scale(1.0f, f4 / f3);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setShader(new RadialGradient(CarRenderer.EXT_T, CarRenderer.EXT_T, f3, new int[]{a(i2, i), a(0, i)}, new float[]{CarRenderer.EXT_T, 1.0f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(CarRenderer.EXT_T, CarRenderer.EXT_T, f3, this.p);
        this.p.setShader(null);
        canvas.restore();
    }

    private void line(Canvas canvas, float f, float f2, float f3, float f4, int i, float f5) {
        this.p.setShader(null);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(f5);
        this.p.setColor(i);
        canvas.drawLine(f, f2, f3, f4, this.p);
        this.p.setStyle(Paint.Style.FILL);
    }

    private int accent(int i) {
        return this.s.accent != 0 ? (-16777216) | this.s.accent : i;
    }

    private void time(Canvas canvas, float f, float f2, float f3, int i, Typeface typeface) {
        txt(canvas, this.s.time, f, f2, f3, i, typeface, Paint.Align.LEFT);
        addHit(HomeRenderer.HIT_CLOCK, f - 10.0f, (f2 - f3) - 6.0f, 10.0f + tw(this.s.time, f3, typeface) + f, f2 + 10.0f);
    }

    private void temp(Canvas canvas, float f, float f2, float f3, int i) {
        txt(canvas, this.s.outTemp, f, f2, f3, i, TF_M, Paint.Align.RIGHT);
        addHit(HomeRenderer.HIT_STATUS, (f - tw(this.s.outTemp, f3, TF_M)) - 14.0f, (f2 - f3) - 6.0f, f + 10.0f, f2 + 10.0f);
    }

    private void title(Canvas canvas, float f, float f2, float f3, int i, boolean z) {
        float f4 = f3 * 10.0f;
        float f5 = z ? f : f - (f4 / 2.0f);
        spaced(canvas, "MITSUBISHI", f5, f4, f2, f3, i, TF_BI);
        this.p.setColor(-2091478);
        this.p.setStyle(Paint.Style.FILL);
        float f6 = (f4 / 2.0f) + f5;
        this.r.set(f6 - 20.0f, 8.0f + f2, f6 + 20.0f, 11.0f + f2);
        canvas.drawRoundRect(this.r, 1.5f, 1.5f, this.p);
        addHit(this.s.pressed == 130 ? HomeRenderer.HIT_APPS : HomeRenderer.HIT_APPS, f5 - 12.0f, (f2 - f3) - 8.0f, f5 + f4 + 12.0f, f2 + 22.0f);
    }

    private void speedText(Canvas canvas, float f, float f2, float f3, int i, Typeface typeface, Paint.Align align) {
        txt(canvas, String.valueOf(Math.round(this.s.speed)), f, f2, f3, this.s.pressed == 122 ? -49088 : i, typeface, align);
    }

    private void dockIcon(Canvas canvas, int i, float f, float f2, float f3) {
        float f4 = this.s.pressed == i ? 0.92f : 1.0f;
        canvas.save();
        canvas.scale(f4, f4, f, f2);
        UiState.Item item = this.s.dock[i];
        if (item.icon != null) {
            this.r.set(f - (f3 / 2.0f), f2 - (f3 / 2.0f), (f3 / 2.0f) + f, (f3 / 2.0f) + f2);
            canvas.drawBitmap(item.icon, (Rect) null, this.r, (Paint) null);
        } else {
            Icons.dockTile(canvas, this.p, item.kind, f, f2, f3, item.label);
        }
        canvas.restore();
        addHit(i, (f - (f3 / 2.0f)) - 8.0f, (f2 - (f3 / 2.0f)) - 8.0f, (f3 / 2.0f) + f + 8.0f, (f3 / 2.0f) + f2 + 8.0f);
    }

    private void artBox(Canvas canvas, float f, float f2, float f3, float f4) {
        this.r.set(f, f2, f + f3, f2 + f3);
        if (this.s.mArt != null) {
            canvas.save();
            this.path.reset();
            this.path.addRoundRect(this.r, f4, f4, Path.Direction.CW);
            canvas.clipPath(this.path);
            canvas.drawBitmap(this.s.mArt, (Rect) null, this.r, (Paint) null);
            canvas.restore();
            return;
        }
        this.p.setStyle(Paint.Style.FILL);
        this.p.setShader(new LinearGradient(f, f2, f + f3, f2 + f3, -4181432, -14020580, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(this.r, f4, f4, this.p);
        this.p.setShader(null);
        Icons.musicNote(canvas, this.p, f + (f3 / 2.0f), f2 + (f3 / 2.0f), f3 * 0.5f, -855638017);
    }

    private void controls(Canvas canvas, float f, float f2, float f3, float f4, int i) {
        if (this.s.pressed == 110) {
            fade(canvas, f, f2, f4);
        }
        if (this.s.pressed == 111) {
            fade(canvas, f + f3, f2, f4);
        }
        if (this.s.pressed == 112) {
            fade(canvas, (2.0f * f3) + f, f2, f4);
        }
        Icons.prev(canvas, this.p, f, f2, f4, i);
        if (this.s.mPlaying) {
            Icons.pause(canvas, this.p, f + f3, f2, f4 * 1.2f, i);
        } else {
            Icons.play(canvas, this.p, 1.0f + f + f3, f2, f4 * 1.2f, i);
        }
        Icons.next(canvas, this.p, f + (2.0f * f3), f2, f4, i);
        float max = Math.max(24.0f, 1.5f * f4);
        addHit(110, f - (f3 / 2.0f), f2 - max, f + (f3 / 2.0f), f2 + max);
        addHit(111, f + (f3 / 2.0f), f2 - max, f + (1.5f * f3), f2 + max);
        addHit(112, f + (1.5f * f3), f2 - max, f + (2.5f * f3), f2 + max);
    }

    private void fade(Canvas canvas, float f, float f2, float f3) {
        this.p.setStyle(Paint.Style.FILL);
        this.p.setShader(null);
        this.p.setColor(872415231);
        canvas.drawCircle(f, f2, 1.6f * f3, this.p);
    }

    private void media(Canvas canvas, float f, float f2, float f3, float f4, float f5, int i, int i2, boolean z, float f6) {
        addHit(113, f, f2, f3, f4);
        artBox(canvas, f + 16.0f, f2 + 16.0f, f5, f5 * 0.2f);
        float f7 = 16.0f + f + f5 + 18.0f;
        float f8 = (f3 - f7) - 16.0f;
        String str = (this.s.mTitle == null || this.s.mTitle.length() == 0) ? "Sin reproducción" : this.s.mTitle;
        float max = Math.max(16.0f, 0.26f * f5);
        txtFit(canvas, str, f7, 16.0f + f2 + (0.42f * f5), f8, max, 13.0f, i, TF_M, Paint.Align.LEFT);
        txtFit(canvas, this.s.mArtist, f7, 16.0f + f2 + (0.42f * f5) + (0.95f * max), f8, max * 0.7f, 11.0f, i2, TF, Paint.Align.LEFT);
        if (!z) {
            controls(canvas, ((f3 - 16.0f) - (6.4f * f6)) - f6, (f2 + f4) / 2.0f, f6 * 3.2f, f6, i);
        } else {
            controls(canvas, f7 + ctlSizeOff(f6), ((16.0f + f2) + f5) - (0.4f * f6), f6 * 3.2f, f6, i);
        }
    }

    private float ctlSizeOff(float f) {
        return 1.2f * f;
    }

    public void draw(Canvas canvas, int i, int i2, UiState uiState, int i3) {
        this.s = uiState;
        this.hn = 0;
        this.u = scale(i, i2);
        this.ox = offX(i, i2);
        this.oy = offY(i, i2);
        this.dw = dwOf(i, i2);
        this.e = (this.dw - 1280.0f) / 2.0f;
        background(canvas, i, i2, i3);
        canvas.save();
        at(canvas, CarRenderer.EXT_T);
        evox(canvas, i3 == 2);
        canvas.restore();
    }

    private void background(Canvas canvas, int i, int i2, int i3) {
        this.p.setStyle(Paint.Style.FILL);
        this.p.setShader(new RadialGradient(i * 0.3f, CarRenderer.EXT_T, Math.max(i, i2) * 0.9f, new int[]{-15069170, -16250356}, (float[]) null, Shader.TileMode.CLAMP));
        canvas.drawRect(CarRenderer.EXT_T, CarRenderer.EXT_T, i, i2, this.p);
        this.p.setShader(null);
    }


    private String titleOf() {
        return (this.s.mTitle == null || this.s.mTitle.length() == 0) ? "Sin reproducción" : this.s.mTitle;
    }

    
    // =====================================================================
    //  Tema EvoX (único): racing JDM, dos modos (Multimedia / Navegación)
    // =====================================================================
    /** Imagen de fondo del panel del auto (la carga MainActivity desde assets/bg_jdm.webp). */
    public static volatile android.graphics.Bitmap bg;
    private static final int RED = -54733;              // #FF2A33
    private static final int RED_DK = -6090726;         // #A3101A
    private static final int MUTED = -6643282;          // #9AA1AE
    private static final Typeface TF_CI = Typeface.create("sans-serif-condensed", Typeface.BOLD_ITALIC);
    private static final Typeface TF_C = Typeface.create("sans-serif-condensed", Typeface.BOLD);
    private final android.graphics.Path cut = new android.graphics.Path();
    private final android.graphics.Rect bgSrc = new android.graphics.Rect();
    private final RectF bgDst = new RectF();

    private android.graphics.Path cutPath(float l, float t, float r, float b, float c) {
        cut.reset();
        cut.moveTo(l + c, t);
        cut.lineTo(r, t);
        cut.lineTo(r, b - c);
        cut.lineTo(r - c, b);
        cut.lineTo(l, b);
        cut.lineTo(l, t + c);
        cut.close();
        return cut;
    }

    /** Tarjeta con esquinas cortadas, relleno oscuro y filo rojo brillante en las puntas. */
    private void jcard(Canvas canvas, float l, float t, float r, float b, float c) {
        android.graphics.Path pa = cutPath(l, t, r, b, c);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setShader(new LinearGradient(l, t, l, b, -15263461, -16053487, Shader.TileMode.CLAMP));
        canvas.drawPath(pa, this.p);
        edge(canvas, l, t, r, b, c);
    }

    private void edge(Canvas canvas, float l, float t, float r, float b, float c) {
        android.graphics.Path pa = cutPath(l, t, r, b, c);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.6f);
        this.p.setShader(new LinearGradient(l, t, r, b, new int[]{RED, 0x26FF2A33, 0x10FFFFFF, 0x26FF2A33, RED},
                new float[]{0f, 0.22f, 0.5f, 0.78f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawPath(pa, this.p);
        this.p.setShader(null);
        this.p.setStyle(Paint.Style.FILL);
    }

    /** Bloque inclinado (paralelogramo). */
    private void slant(Canvas canvas, float l, float t, float r, float b, int color, boolean redLine) {
        cut.reset();
        float k = (b - t) * 0.3f;
        cut.moveTo(l + k, t);
        cut.lineTo(r, t);
        cut.lineTo(r - k, b);
        cut.lineTo(l, b);
        cut.close();
        this.p.setShader(null);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(color);
        canvas.drawPath(cut, this.p);
        if (redLine) {
            this.p.setColor(RED);
            canvas.drawRect(l, b - 2.5f, r - k, b, this.p);
        }
    }

    private void bgImage(Canvas canvas, float l, float t, float r, float b, float c, float darkLeft) {
        android.graphics.Bitmap bm = bg;
        canvas.save();
        canvas.clipPath(cutPath(l, t, r, b, c));
        if (bm != null && !bm.isRecycled()) {
            // "cover": recortar la imagen al aspecto del panel
            float pw = r - l, ph = b - t;
            float sw = bm.getWidth(), sh = bm.getHeight();
            float k = Math.max(pw / sw, ph / sh);
            float cw = pw / k, ch = ph / k;
            int sx = (int) ((sw - cw) * 0.5f), sy = (int) ((sh - ch) * 0.35f);
            bgSrc.set(sx, sy, (int) (sx + cw), (int) (sy + ch));
            bgDst.set(l, t, r, b);
            this.p.setShader(null);
            this.p.setFilterBitmap(true);
            this.p.setAlpha(255);
            canvas.drawBitmap(bm, bgSrc, bgDst, this.p);
        } else {
            this.p.setColor(-15526377);
            canvas.drawRect(l, t, r, b, this.p);
        }
        // Velo para que el texto se lea y el auto resalte
        this.p.setShader(new LinearGradient(l, t, r, t, Color.argb((int) (220 * darkLeft), 8, 9, 12), Color.argb(40, 8, 9, 12), Shader.TileMode.CLAMP));
        canvas.drawRect(l, t, r, b, this.p);
        this.p.setShader(new LinearGradient(l, b - (b - t) * 0.45f, l, b, 0, -301989888, Shader.TileMode.CLAMP));
        canvas.drawRect(l, t, r, b, this.p);
        this.p.setShader(null);
        canvas.restore();
        edge(canvas, l, t, r, b, c);
    }

    private void stat(Canvas canvas, float l, float t, float r, float b, String label, String val, String unit, float vs) {
        slant(canvas, l, t, r, b, -383178212, true);
        float k = (b - t) * 0.3f;
        txt(canvas, label, l + k + 8.0f, t + 18.0f, 12.0f, MUTED, TF, Paint.Align.LEFT);
        txt(canvas, val, l + k + 8.0f, b - 10.0f, vs, -1, TF_CI, Paint.Align.LEFT);
        txt(canvas, unit, l + k + 12.0f + tw(val, vs, TF_CI), b - 10.0f, vs * 0.6f, MUTED, TF, Paint.Align.LEFT);
    }

    private static String nz(float v, String fmt) {
        return Float.isNaN(v) ? "--" : String.format(java.util.Locale.US, fmt, Float.valueOf(v));
    }

    private void evox(Canvas canvas, boolean nav) {
        // ---- Riel de apps (fijo a la izquierda)
        at(canvas, CarRenderer.EXT_T);
        jcard(canvas, 14.0f, 14.0f, 106.0f, 706.0f, 22.0f);
        time(canvas, 28.0f, 52.0f, 26.0f, -1, TF_C);
        txt(canvas, this.s.outTemp, 60.0f, 74.0f, 13.0f, MUTED, TF, Paint.Align.CENTER);
        addHit(HomeRenderer.HIT_STATUS, 18.0f, 30.0f, 102.0f, 80.0f);
        this.p.setColor(RED);
        canvas.drawRect(38.0f, 88.0f, 82.0f, 90.0f, this.p);
        for (int i = 0; i < 6; i++) {
            dockIcon(canvas, i, 60.0f, 140.0f + (i * 84.0f), 54.0f);
        }
        // Todas las apps
        this.p.setColor(-1);
        for (int gx = 0; gx < 2; gx++) {
            for (int gy = 0; gy < 2; gy++) {
                this.r.set(48.0f + gx * 13, 650.0f + gy * 13, 58.0f + gx * 13, 660.0f + gy * 13);
                canvas.drawRoundRect(this.r, 2.0f, 2.0f, this.p);
            }
        }
        addHit(HomeRenderer.HIT_APPS, 20.0f, 630.0f, 100.0f, 690.0f);

        // ---- Barra superior
        txt(canvas, "EVO", 124.0f, 54.0f, 34.0f, -1, TF_CI, Paint.Align.LEFT);
        txt(canvas, "X", 130.0f + tw("EVO", 34.0f, TF_CI), 54.0f, 34.0f, RED, TF_CI, Paint.Align.LEFT);
        slant(canvas, 196.0f, 28.0f, 204.0f, 56.0f, RED, false);
        String fuel = Float.isNaN(this.s.fuel) ? "" : " · Combustible " + Math.round(this.s.fuel) + "%";
        txt(canvas, (this.s.obdLive ? "OBD conectado" : "OBD sin conexión") + fuel, 220.0f, 48.0f, 14.0f, -4867130, TF, Paint.Align.LEFT);
        at(canvas, 2.0f);
        slant(canvas, 990.0f, 18.0f, 1128.0f, 62.0f, nav ? -15395556 : RED, false);
        txt(canvas, "Multimedia", 1059.0f, 46.0f, 16.0f, nav ? -4867130 : -1, TF_M, Paint.Align.CENTER);
        addHit(160, 990.0f, 14.0f, 1128.0f, 66.0f);
        slant(canvas, 1130.0f, 18.0f, 1268.0f, 62.0f, nav ? RED : -15395556, false);
        txt(canvas, "Navegación", 1199.0f, 46.0f, 16.0f, nav ? -1 : -4867130, TF_M, Paint.Align.CENTER);
        addHit(161, 1130.0f, 14.0f, 1268.0f, 66.0f);

        if (!nav) {
            evoxMedia(canvas);
        } else {
            evoxNav(canvas);
        }
    }

    /** Modo Multimedia: el Evo grande con el fondo, reproductor grande y mini mapa. */
    private void evoxMedia(Canvas canvas) {
        // Panel del auto (crece con la mitad del ancho extra)
        at(canvas, CarRenderer.EXT_T);
        float pR = 737.0f + this.e;
        bgImage(canvas, 120.0f, 76.0f, pR, 706.0f, 22.0f, 0.75f);
        speedText(canvas, 150.0f, 196.0f, 112.0f, -1, TF_CI, Paint.Align.LEFT);
        txt(canvas, this.s.speedUnit, 160.0f + tw(String.valueOf(Math.round(this.s.speed)), 112.0f, TF_CI), 196.0f, 26.0f, -2565917, TF_CI, Paint.Align.LEFT);
        addHit(122, 130.0f, 90.0f, 420.0f, 210.0f);
        this.p.setShader(new LinearGradient(150.0f, 0, 380.0f, 0, RED, 0, Shader.TileMode.CLAMP));
        canvas.drawRect(150.0f, 210.0f, 380.0f, 213.0f, this.p);
        this.p.setShader(null);
        txt(canvas, "Lancer", 150.0f, 244.0f, 26.0f, -1, TF_CI, Paint.Align.LEFT);
        txt(canvas, "Evolution X", 158.0f + tw("Lancer", 26.0f, TF_CI), 244.0f, 26.0f, RED, TF_CI, Paint.Align.LEFT);
        float sw = ((pR - 16.0f) - 136.0f - 24.0f) / 4.0f;
        String[][] st = {
                {"Combustible", nz(this.s.fuel, "%.0f"), "%"},
                {"Motor", nz(this.s.coolant, "%.0f"), "°C"},
                {"Batería", nz(this.s.volts, "%.1f"), "V"},
                {"Viaje", this.s.statVal[1], this.s.statUnit[1]}};
        for (int i = 0; i < 4; i++) {
            float l = 136.0f + i * (sw + 8.0f);
            stat(canvas, l, 626.0f, l + sw, 690.0f, st[i][0], st[i][1], st[i][2], 24.0f);
        }
        addHit(121, 136.0f, 620.0f, pR - 16.0f, 692.0f);

        // Columna derecha: reproductor y mini mapa (se recorre con el ancho extra completo)
        float L = 751.0f + this.e;
        float R = 1266.0f + (2.0f * this.e);
        jcard(canvas, L, 76.0f, R, 540.0f, 22.0f);
        addHit(113, L, 76.0f, R, 420.0f);
        artBox(canvas, L + 24.0f, 100.0f, 158.0f, 8.0f);
        float tx = L + 202.0f;
        float tW = (R - 24.0f) - tx;
        txt(canvas, this.s.mSrcKind == 1 ? "● Spotify" : "● Reproduciendo", tx, 134.0f, 13.0f, this.s.mSrcKind == 1 ? -12725141 : MUTED, TF_M, Paint.Align.LEFT);
        txtFit(canvas, titleOf(), tx, 176.0f, tW, 30.0f, 16.0f, -1, TF_CI, Paint.Align.LEFT);
        txtFit(canvas, this.s.mArtist, tx, 204.0f, tW, 16.0f, 11.0f, MUTED, TF, Paint.Align.LEFT);
        // Ecualizador decorativo
        float[] eq = {0.4f, 0.75f, 0.55f, 0.95f, 0.65f, 0.85f, 0.45f, 0.7f};
        this.p.setColor(this.s.mPlaying ? -1711330765 : 1442829619);
        for (int i = 0; i < eq.length; i++) {
            canvas.drawRect(tx + i * 10.0f, 250.0f - 34.0f * eq[i], tx + i * 10.0f + 6.0f, 250.0f, this.p);
        }
        this.p.setColor(RED);
        canvas.drawRect(L + 24.0f, 300.0f, R - 24.0f, 302.0f, this.p);
        // Botón de pausa con anillo rojo
        float cx = (L + R) / 2.0f;
        glow(canvas, cx, 420.0f, 60.0f, 60.0f, 16722483, 80);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(3.0f);
        this.p.setColor(RED);
        canvas.drawCircle(cx, 420.0f, 38.0f, this.p);
        this.p.setStyle(Paint.Style.FILL);
        controls(canvas, cx - 110.0f, 420.0f, 110.0f, 24.0f, -1);

        // Mini mapa con la siguiente vuelta
        miniMap(canvas, L, 554.0f, R, 706.0f);
    }

    private void miniMap(Canvas canvas, float l, float t, float r, float b) {
        com.lancerx.launcher.MapTiles map = com.lancerx.launcher.MapTiles.peek();
        canvas.save();
        canvas.clipPath(cutPath(l, t, r, b, 22.0f));
        if (map != null) {
            map.draw(canvas, new RectF(l + (r - l) * 0.35f, t, r, b), 16.0f, 256.0f);
        }
        this.p.setShader(new LinearGradient(l, t, l + (r - l) * 0.75f, t, -267252459, 0, Shader.TileMode.CLAMP));
        canvas.drawRect(l, t, r, b, this.p);
        this.p.setShader(null);
        canvas.restore();
        edge(canvas, l, t, r, b, 22.0f);
        com.lancerx.launcher.MapRoute.Route rt = com.lancerx.launcher.MapRoute.route;
        if (rt != null) {
            com.lancerx.launcher.MapRoute.Step nx = com.lancerx.launcher.MapRoute.next;
            drawTurn(canvas, l + 50.0f, t + 62.0f, 30.0f, nx == null ? "straight" : nx.icon);
            txt(canvas, com.lancerx.launcher.MapRoute.fmtDist(com.lancerx.launcher.MapRoute.nextM), l + 96.0f, t + 58.0f, 32.0f, -1, TF_CI, Paint.Align.LEFT);
            txtFit(canvas, nx == null ? "Sigue la ruta" : nx.text, l + 96.0f, t + 84.0f, (r - l) * 0.6f, 15.0f, 11.0f, -2565917, TF, Paint.Align.LEFT);
            txt(canvas, "Llegada " + com.lancerx.launcher.MapRoute.eta(), l + 24.0f, b - 18.0f, 14.0f, -4867130, TF_M, Paint.Align.LEFT);
        } else {
            txt(canvas, "¿A dónde vamos?", l + 24.0f, t + 64.0f, 26.0f, -1, TF_CI, Paint.Align.LEFT);
            txt(canvas, "Toca para buscar destino", l + 24.0f, t + 92.0f, 14.0f, MUTED, TF, Paint.Align.LEFT);
        }
        addHit(153, l, t, r, b);
        addHit(150, l, t, l + (r - l) * 0.5f, b);
    }

    /** Modo Navegación: mapa grande, el Evo a la derecha y reproductor compacto. */
    private void evoxNav(Canvas canvas) {
        at(canvas, CarRenderer.EXT_T);
        float mL = 120.0f, mT = 76.0f, mB = 706.0f;
        float mR = 840.0f + (2.0f * this.e);
        com.lancerx.launcher.MapTiles map = com.lancerx.launcher.MapTiles.peek();
        canvas.save();
        canvas.clipPath(cutPath(mL, mT, mR, mB, 22.0f));
        if (map != null) {
            float zoom = 16.6f - Math.min(2.2f, Math.max(0.0f, this.s.speed) / 45.0f);
            map.draw(canvas, new RectF(mL, mT + 40.0f, mR, mB), zoom, 256.0f);
        } else {
            this.p.setColor(-15526377);
            canvas.drawRect(mL, mT, mR, mB, this.p);
        }
        canvas.restore();
        edge(canvas, mL, mT, mR, mB, 22.0f);
        addHit(153, mL, mT, mR, mB);

        com.lancerx.launcher.MapRoute.Route rt = com.lancerx.launcher.MapRoute.route;
        if (rt != null) {
            com.lancerx.launcher.MapRoute.Step nx = com.lancerx.launcher.MapRoute.next;
            android.graphics.Path pa = cutPath(mL + 18.0f, mT + 18.0f, mL + 450.0f, mT + 132.0f, 18.0f);
            this.p.setColor(-284896751);
            canvas.drawPath(pa, this.p);
            edge(canvas, mL + 18.0f, mT + 18.0f, mL + 450.0f, mT + 132.0f, 18.0f);
            drawTurn(canvas, mL + 70.0f, mT + 76.0f, 38.0f, nx == null ? "straight" : nx.icon);
            txt(canvas, com.lancerx.launcher.MapRoute.fmtDist(com.lancerx.launcher.MapRoute.nextM), mL + 122.0f, mT + 74.0f, 44.0f, -1, TF_CI, Paint.Align.LEFT);
            txtFit(canvas, nx == null ? "Sigue la ruta" : nx.text, mL + 122.0f, mT + 108.0f, 310.0f, 17.0f, 12.0f, -2565917, TF, Paint.Align.LEFT);
            float bT = mB - 90.0f;
            pa = cutPath(mL + 18.0f, bT, mR - 18.0f, mB - 18.0f, 16.0f);
            this.p.setColor(-284896751);
            canvas.drawPath(pa, this.p);
            this.p.setColor(RED);
            canvas.drawRect(mL + 18.0f, mB - 20.5f, mR - 34.0f, mB - 18.0f, this.p);
            speedText(canvas, mL + 40.0f, bT + 52.0f, 46.0f, -1, TF_CI, Paint.Align.LEFT);
            txt(canvas, this.s.speedUnit, mL + 46.0f + tw(String.valueOf(Math.round(this.s.speed)), 46.0f, TF_CI), bT + 52.0f, 13.0f, MUTED, TF, Paint.Align.LEFT);
            txt(canvas, com.lancerx.launcher.MapRoute.eta(), mL + 200.0f, bT + 40.0f, 28.0f, -12725141, TF_CI, Paint.Align.LEFT);
            txt(canvas, "llegada", mL + 200.0f, bT + 60.0f, 12.0f, MUTED, TF, Paint.Align.LEFT);
            String rem = com.lancerx.launcher.MapRoute.fmtTime(com.lancerx.launcher.MapRoute.remainS) + " · " + com.lancerx.launcher.MapRoute.fmtDist(com.lancerx.launcher.MapRoute.remainM);
            txt(canvas, rem, mL + 300.0f, bT + 40.0f, 18.0f, -1, TF_M, Paint.Align.LEFT);
            txtFit(canvas, rt.destName, mL + 300.0f, bT + 60.0f, (mR - 160.0f) - (mL + 300.0f), 13.0f, 10.0f, MUTED, TF, Paint.Align.LEFT);
            boolean voice = com.lancerx.launcher.Prefs.getb(com.lancerx.launcher.Prefs.NAV_VOICE, true);
            slant(canvas, mR - 150.0f, bT + 14.0f, mR - 96.0f, bT + 58.0f, voice ? -13740593 : 872415231, false);
            txt(canvas, voice ? "VOZ" : "MUDO", mR - 123.0f, bT + 42.0f, 12.0f, -1, TF_M, Paint.Align.CENTER);
            addHit(152, mR - 154.0f, bT + 6.0f, mR - 92.0f, bT + 66.0f);
            this.p.setShader(new LinearGradient(mR - 86.0f, bT, mR - 34.0f, bT, RED, RED_DK, Shader.TileMode.CLAMP));
            canvas.drawPath(cutPath(mR - 86.0f, bT + 12.0f, mR - 34.0f, bT + 60.0f, 10.0f), this.p);
            this.p.setShader(null);
            txt(canvas, "✕", mR - 60.0f, bT + 45.0f, 22.0f, -1, TF_B, Paint.Align.CENTER);
            addHit(151, mR - 90.0f, bT + 6.0f, mR - 28.0f, bT + 66.0f);
        } else {
            android.graphics.Path pa = cutPath(mL + 18.0f, mT + 18.0f, mL + 420.0f, mT + 78.0f, 14.0f);
            this.p.setColor(-284896751);
            canvas.drawPath(pa, this.p);
            edge(canvas, mL + 18.0f, mT + 18.0f, mL + 420.0f, mT + 78.0f, 14.0f);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(3.0f);
            this.p.setColor(-1);
            canvas.drawCircle(mL + 52.0f, mT + 45.0f, 10.0f, this.p);
            canvas.drawLine(mL + 59.0f, mT + 52.0f, mL + 67.0f, mT + 60.0f, this.p);
            this.p.setStyle(Paint.Style.FILL);
            String msg = com.lancerx.launcher.MapRoute.computing ? "Calculando ruta…" : (com.lancerx.launcher.MapRoute.error.length() > 0 ? com.lancerx.launcher.MapRoute.error : "¿A dónde vamos?");
            txtFit(canvas, msg, mL + 82.0f, mT + 56.0f, 320.0f, 21.0f, 12.0f, -1, TF_CI, Paint.Align.LEFT);
            addHit(150, mL + 18.0f, mT + 18.0f, mL + 420.0f, mT + 78.0f);
            speedBubble(canvas, mL + 70.0f, mB - 70.0f, 46.0f);
            addHit(122, mL + 20.0f, mB - 120.0f, mL + 120.0f, mB - 20.0f);
        }

        // Columna derecha
        at(canvas, 2.0f);
        bgImage(canvas, 854.0f, 76.0f, 1266.0f, 582.0f, 22.0f, 0.35f);
        txt(canvas, "Lancer", 876.0f, 112.0f, 22.0f, -1, TF_CI, Paint.Align.LEFT);
        txt(canvas, "Evolution X", 882.0f + tw("Lancer", 22.0f, TF_CI), 112.0f, 22.0f, RED, TF_CI, Paint.Align.LEFT);
        txt(canvas, this.s.wTemp, 1244.0f, 112.0f, 16.0f, -4867130, TF_M, Paint.Align.RIGHT);
        addHit(HomeRenderer.HIT_WEATHER, 1150.0f, 84.0f, 1266.0f, 124.0f);
        String[][] st = {
                {"Combustible", nz(this.s.fuel, "%.0f"), "%"},
                {"Consumo", this.s.statVal[0], this.s.statUnit[0]},
                {"Motor", nz(this.s.coolant, "%.0f"), "°C"},
                {"Batería", nz(this.s.volts, "%.1f"), "V"}};
        for (int i = 0; i < 4; i++) {
            float l = 870.0f + (i % 2) * 192.0f;
            float t = 470.0f + (i / 2) * 54.0f;
            stat(canvas, l, t, l + 184.0f, t + 48.0f, st[i][0], st[i][1], st[i][2], 20.0f);
        }
        addHit(121, 860.0f, 466.0f, 1260.0f, 576.0f);
        // Reproductor compacto
        jcard(canvas, 854.0f, 596.0f, 1266.0f, 706.0f, 20.0f);
        addHit(113, 854.0f, 596.0f, 1110.0f, 706.0f);
        artBox(canvas, 872.0f, 613.0f, 76.0f, 6.0f);
        txtFit(canvas, titleOf(), 962.0f, 646.0f, 150.0f, 20.0f, 13.0f, -1, TF_CI, Paint.Align.LEFT);
        txtFit(canvas, this.s.mArtist, 962.0f, 670.0f, 150.0f, 13.0f, 10.0f, MUTED, TF, Paint.Align.LEFT);
        controls(canvas, 1136.0f, 651.0f, 52.0f, 16.0f, -1);
    }

    private void speedBubble(Canvas canvas, float x, float y, float rad) {
        this.p.setShader(null);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(-870375377);
        canvas.drawCircle(x, y, rad, this.p);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(2.0f);
        this.p.setColor(520093695);
        canvas.drawCircle(x, y, rad, this.p);
        this.p.setStyle(Paint.Style.FILL);
        txt(canvas, String.valueOf(Math.round(this.s.speed)), x, y + (rad * 0.22f), rad * 0.72f, -1, TF_B, Paint.Align.CENTER);
        txt(canvas, this.s.speedUnit, x, y + (rad * 0.62f), rad * 0.28f, -6905666, TF, Paint.Align.CENTER);
    }

    /** Flecha de maniobra. */
    private void drawTurn(Canvas canvas, float x, float y, float sz, String icon) {
        float ang;
        if (icon.contains("uturn")) ang = 180.0f;
        else if (icon.contains("sharp left")) ang = -135.0f;
        else if (icon.contains("sharp right")) ang = 135.0f;
        else if (icon.contains("slight left")) ang = -40.0f;
        else if (icon.contains("slight right")) ang = 40.0f;
        else if (icon.contains("left")) ang = -90.0f;
        else if (icon.contains("right")) ang = 90.0f;
        else ang = 0.0f;
        this.p.setShader(null);
        if ("arrive".equals(icon)) {
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(-1755078);
            canvas.drawCircle(x, y, sz * 0.6f, this.p);
            this.p.setColor(-1);
            canvas.drawCircle(x, y, sz * 0.22f, this.p);
            return;
        }
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeCap(Paint.Cap.ROUND);
        this.p.setStrokeJoin(Paint.Join.ROUND);
        this.p.setStrokeWidth(sz * 0.2f);
        this.p.setColor(-1);
        android.graphics.Path ar = new android.graphics.Path();
        ar.moveTo(x, y + sz * 0.8f);
        ar.lineTo(x, y);
        float rad = (float) Math.toRadians(ang - 90.0f);
        float ex = x + (float) Math.cos(rad) * sz * 0.7f;
        float ey = y + (float) Math.sin(rad) * sz * 0.7f;
        ar.lineTo(ex, ey);
        canvas.drawPath(ar, this.p);
        // Punta
        this.p.setStyle(Paint.Style.FILL);
        android.graphics.Path tip = new android.graphics.Path();
        float hx = (float) Math.cos(rad), hy = (float) Math.sin(rad);
        float hs = sz * 0.36f;
        tip.moveTo(ex + hx * hs * 0.9f, ey + hy * hs * 0.9f);
        tip.lineTo(ex - hy * hs * 0.7f, ey + hx * hs * 0.7f);
        tip.lineTo(ex + hy * hs * 0.7f, ey - hx * hs * 0.7f);
        tip.close();
        canvas.drawPath(tip, this.p);
        this.p.setStrokeCap(Paint.Cap.BUTT);
    }

    /** Tema "Tacómetro rojo": cluster deportivo con dial rojo, datos OBD, auto grande y franja de fibra. */
    private static android.graphics.BitmapShader carbon;

    private static android.graphics.BitmapShader carbon() {
        if (carbon == null) {
            int n = 8;
            int[] px = new int[n * n];
            for (int y = 0; y < n; y++) {
                for (int x = 0; x < n; x++) {
                    boolean a = ((x / 4) + (y / 4)) % 2 == 0;
                    int k = a ? ((x % 4) < 2 ? 0x1C : 0x14) : ((y % 4) < 2 ? 0x1A : 0x11);
                    px[y * n + x] = 0xFF000000 | (k << 16) | (k << 8) | (k + 3);
                }
            }
            android.graphics.Bitmap bm = android.graphics.Bitmap.createBitmap(px, n, n, android.graphics.Bitmap.Config.ARGB_8888);
            carbon = new android.graphics.BitmapShader(bm, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
            android.graphics.Matrix m = new android.graphics.Matrix();
            m.setRotate(45.0f);
            carbon.setLocalMatrix(m);
        }
        return carbon;
    }

    private static String fmt(float v, String pat) {
        return Float.isNaN(v) ? "--" : String.format(java.util.Locale.US, pat, Float.valueOf(v));
    }



    private static float num(String str) {
        try {
            return Math.max(CarRenderer.EXT_T, Math.min(1.2f, Float.parseFloat(str.replaceAll("[^0-9.\\-]", ""))));
        } catch (Throwable th) {
            return CarRenderer.EXT_T;
        }
    }

    private void gauge(Canvas canvas, float f, float f2, String[] strArr, float f3, int i) {
        box(canvas, f, f2, f + 230.0f, f2 + 112.0f, 22.0f, -16118510, -14801874, 1.4f);
        txt(canvas, strArr[0], f + 22.0f, f2 + 34.0f, 14.0f, -8220512, TF, Paint.Align.LEFT);
        boolean z = strArr[2].length() == 0;
        float f4 = z ? 26.0f : 34.0f;
        txtFit(canvas, strArr[1], f + 22.0f, f2 + 78.0f, z ? 190.0f : 120.0f, f4, 16.0f, -657414, TF_M, Paint.Align.LEFT);
        if (!z) {
            txt(canvas, strArr[2], 28.0f + f + tw(strArr[1], f4, TF_M), f2 + 78.0f, 15.0f, -8220512, TF, Paint.Align.LEFT);
        }
        box(canvas, f + 22.0f, f2 + 96.0f, f + 208.0f, f2 + 100.0f, 2.0f, -14801874, 0, CarRenderer.EXT_T);
        if (f3 > CarRenderer.EXT_T) {
            box(canvas, f + 22.0f, f2 + 96.0f, 22.0f + f + (186.0f * Math.min(1.0f, f3)), f2 + 100.0f, 2.0f, i, 0, CarRenderer.EXT_T);
        }
    }



    private void pill(Canvas canvas, float f, float f2, float f3, float f4, float f5) {
        box(canvas, f, f2, f3, f4, f5, 452984831, 1191182335, 1.4f);
    }


    private static int mix(int i, int i2, float f) {
        return (((int) ((((i >> 16) & 255) * (1.0f - f)) + (((i2 >> 16) & 255) * f))) << 16) | (((int) ((((i >> 8) & 255) * (1.0f - f)) + (((i2 >> 8) & 255) * f))) << 8) | ((int) (((i & 255) * (1.0f - f)) + ((i2 & 255) * f)));
    }

    private void callout(Canvas canvas, float f, float f2, float f3, float f4, boolean z, String str, String str2, String str3, int i, int i2) {
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.6f);
        this.p.setColor(i);
        this.path.reset();
        this.path.moveTo(f, f2);
        this.path.lineTo(f3, f4);
        this.path.lineTo((z ? 150 : -150) + f3, f4);
        canvas.drawPath(this.path, this.p);
        this.p.setStyle(Paint.Style.FILL);
        canvas.drawCircle(f, f2, 5.0f, this.p);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.2f);
        this.p.setColor(a(110, i));
        canvas.drawCircle(f, f2, 11.0f, this.p);
        this.p.setStyle(Paint.Style.FILL);
        float f5 = z ? f3 + 10.0f : f3 - 160.0f;
        txt(canvas, str, f5, f4 - 38.0f, 13.0f, i2, TF_M, Paint.Align.LEFT);
        txt(canvas, str2, f5, f4 - 6.0f, 30.0f, -1310721, TF_BI, Paint.Align.LEFT);
        txt(canvas, str3, tw(str2, 30.0f, TF_BI) + f5 + 6.0f, f4 - 6.0f, 15.0f, i2, TF, Paint.Align.LEFT);
    }



    private void card(Canvas canvas, float f, float f2, float f3, float f4) {
        card(canvas, f, f2, f3, f4, 28.0f);
    }

    private void card(Canvas canvas, float f, float f2, float f3, float f4, float f5) {
        int i = 3;
        while (true) {
            int i2 = i;
            if (i2 < 1) {
                box(canvas, f, f2, f3, f4, f5, -1, -1512206, 1.2f);
                return;
            } else {
                box(canvas, f - (i2 * 2), 10.0f + f2 + (i2 * 3), f3 + (i2 * 2), 10.0f + f4 + (i2 * 3), f5 + (i2 * 2), a(10, 1976390), 0, CarRenderer.EXT_T);
                i = i2 - 1;
            }
        }
    }

}
