package com.lancerx.launcher.gfx;

import android.graphics.Canvas;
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
    public static final String[] NAMES = {"Clásico", "Hero", "CarPlay", "Instrumentos", "Columna", "Cristal neón", "HUD", "Deportivo", "Claro", "Cinematográfico", "Tacómetro rojo"};
    public static final int COUNT = NAMES.length;
    private static final float[][] ANCHOR = {new float[]{CarRenderer.EXT_T, CarRenderer.EXT_T, CarRenderer.EXT_T, CarRenderer.EXT_T}, new float[]{640.0f, 548.0f, 1020.0f, 1.0f}, new float[]{1062.0f, 196.0f, 360.0f, 2.0f}, new float[]{640.0f, 474.0f, 520.0f, 1.0f}, new float[]{860.0f, 468.0f, 860.0f, 1.0f}, new float[]{640.0f, 560.0f, 980.0f, 1.0f}, new float[]{640.0f, 484.0f, 780.0f, 1.0f}, new float[]{850.0f, 522.0f, 840.0f, 1.5f}, new float[]{470.0f, 540.0f, 820.0f, 1.0f}, new float[]{640.0f, 536.0f, 1000.0f, 1.0f}, new float[]{1075.0f, 392.0f, 430.0f, 2.0f}};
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
        switch (i3) {
            case ObdUi.TAB_SENSORS /* 1 */:
                hero(canvas);
                break;
            case ObdUi.TAB_FAULTS /* 2 */:
                carplay(canvas);
                break;
            case ObdUi.TAB_CHARTS /* 3 */:
                cluster(canvas);
                break;
            case ObdUi.TAB_LOG /* 4 */:
                column(canvas);
                break;
            case ObdUi.TAB_CONFIG /* 5 */:
                glassNeon(canvas);
                break;
            case 6:
                hud(canvas);
                break;
            case HomeRenderer.DOCK_SLOTS /* 7 */:
                sport(canvas);
                break;
            case 8:
                light(canvas);
                break;
            case 10:
                tachTheme(canvas);
                break;
            default:
                cinema(canvas);
                break;
        }
        canvas.restore();
    }

    private void background(Canvas canvas, int i, int i2, int i3) {
        this.p.setStyle(Paint.Style.FILL);
        float f = i / 2.0f;
        float f2 = i2 / 2.0f;
        switch (i3) {
            case ObdUi.TAB_SENSORS /* 1 */:
                this.p.setShader(new RadialGradient(f, this.oy + (400.0f * this.u), Math.max(i, i2) * 0.62f, new int[]{-15328732, -16513526}, (float[]) null, Shader.TileMode.CLAMP));
                break;
            case ObdUi.TAB_FAULTS /* 2 */:
                this.p.setShader(new LinearGradient(CarRenderer.EXT_T, CarRenderer.EXT_T, i, i2, -15854548, -14151116, Shader.TileMode.CLAMP));
                break;
            case ObdUi.TAB_CHARTS /* 3 */:
                this.p.setShader(new RadialGradient(f, f2, Math.max(i, i2) * 0.6f, new int[]{-15591906, -16513784}, (float[]) null, Shader.TileMode.CLAMP));
                break;
            case ObdUi.TAB_LOG /* 4 */:
                this.p.setShader(new LinearGradient(CarRenderer.EXT_T, CarRenderer.EXT_T, i, i2, -16248796, -16513006, Shader.TileMode.CLAMP));
                break;
            case ObdUi.TAB_CONFIG /* 5 */:
                this.p.setShader(new LinearGradient(CarRenderer.EXT_T, CarRenderer.EXT_T, i, i2, -14283690, -16244132, Shader.TileMode.CLAMP));
                break;
            case 6:
                this.p.setShader(new RadialGradient(f, f2, Math.max(i, i2) * 0.62f, new int[]{-16247266, -16579062}, (float[]) null, Shader.TileMode.CLAMP));
                break;
            case HomeRenderer.DOCK_SLOTS /* 7 */:
                this.p.setShader(null);
                this.p.setColor(-16382456);
                break;
            case 8:
                this.p.setShader(new LinearGradient(CarRenderer.EXT_T, CarRenderer.EXT_T, CarRenderer.EXT_T, i2, -591621, -2432791, Shader.TileMode.CLAMP));
                break;
            case 10:
                this.p.setShader(new RadialGradient(f, f2, Math.max(i, i2) * 0.62f, new int[]{-15724012, -16645627}, (float[]) null, Shader.TileMode.CLAMP));
                break;
            default:
                this.p.setShader(new RadialGradient(f, f2, Math.max(i, i2) * 0.6f, new int[]{-14939634, -16645628}, (float[]) null, Shader.TileMode.CLAMP));
                break;
        }
        canvas.drawRect(CarRenderer.EXT_T, CarRenderer.EXT_T, i, i2, this.p);
        this.p.setShader(null);
    }

    private void hero(Canvas canvas) {
        int accent = accent(-14790401);
        at(canvas, 1.0f);
        glow(canvas, 640.0f, 570.0f, 520.0f, 70.0f, accent & 16777215, 70);
        title(canvas, 640.0f, 38.0f, 15.0f, -2630426, false);
        glass(canvas, 300.0f, 628.0f, 980.0f, 704.0f, 38.0f);
        for (int i = 0; i < 7; i++) {
            dockIcon(canvas, i, 345.0f + (i * 98.5f), 666.0f, 52.0f);
        }
        at(canvas, CarRenderer.EXT_T);
        time(canvas, 44.0f, 41.0f, 23.0f, -3617064, TF_M);
        speedText(canvas, 40.0f, 520.0f, 84.0f, -657414, TF_BI, Paint.Align.LEFT);
        txt(canvas, this.s.speedUnit, 44.0f, 548.0f, 20.0f, -8220512, TF_M, Paint.Align.LEFT);
        addHit(122, 30.0f, 430.0f, 300.0f, 560.0f);
        at(canvas, 2.0f);
        temp(canvas, 1236.0f, 40.0f, 19.0f, -3617064);
        glass(canvas, 880.0f, 86.0f, 1236.0f, 164.0f, 39.0f);
        addHit(113, 880.0f, 86.0f, 1236.0f, 164.0f);
        artBox(canvas, 892.0f, 98.0f, 54.0f, 27.0f);
        txtFit(canvas, titleOf(), 960.0f, 122.0f, 160.0f, 19.0f, 14.0f, -657414, TF_M, Paint.Align.LEFT);
        txtFit(canvas, this.s.mArtist, 960.0f, 146.0f, 160.0f, 14.0f, 11.0f, -8220512, TF, Paint.Align.LEFT);
        controls(canvas, 1138.0f, 125.0f, 34.0f, 13.0f, -657414);
    }

    private String titleOf() {
        return (this.s.mTitle == null || this.s.mTitle.length() == 0) ? "Sin reproducción" : this.s.mTitle;
    }

    /** Tema CarPlay: riel de apps, mapa con navegación al centro, auto y música a la derecha. */
    private void carplay(Canvas canvas) {
        // ---- Riel izquierdo
        at(canvas, CarRenderer.EXT_T);
        box(canvas, 16.0f, 16.0f, 120.0f, 704.0f, 28.0f, 1845493760, 419430399, 1.2f);
        time(canvas, 36.0f, 66.0f, 22.0f, -1, TF_B);
        txt(canvas, this.s.outTemp, 68.0f, 88.0f, 14.0f, -5590330, TF, Paint.Align.CENTER);
        addHit(HomeRenderer.HIT_STATUS, 20.0f, 70.0f, 116.0f, 96.0f);
        int[] slots = {0, 1, 3, 2, 5};
        for (int i = 0; i < slots.length; i++) {
            dockIcon(canvas, slots[i], 68.0f, (i * 100) + 150, 66.0f);
        }

        // ---- Mapa
        float mL = 140.0f;
        float mR = 840.0f + (2.0f * this.e);
        float mT = 16.0f;
        float mB = 704.0f;
        this.r.set(mL, mT, mR, mB);
        com.lancerx.launcher.MapTiles map = com.lancerx.launcher.MapTiles.peek();
        if (map != null) {
            canvas.save();
            android.graphics.Path clip = new android.graphics.Path();
            clip.addRoundRect(this.r, 34.0f, 34.0f, android.graphics.Path.Direction.CW);
            canvas.clipPath(clip);
            float zoom = 16.6f - Math.min(2.2f, Math.max(0.0f, this.s.speed) / 45.0f);
            map.draw(canvas, new RectF(mL, mT + 40.0f, mR, mB), zoom, 256.0f);
            canvas.restore();
            this.p.setShader(null);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(1.2f);
            this.p.setColor(419430399);
            canvas.drawRoundRect(this.r, 34.0f, 34.0f, this.p);
            this.p.setStyle(Paint.Style.FILL);
        } else {
            glass(canvas, mL, mT, mR, mB, 34.0f);
        }
        addHit(150, mL, mT, mR, mB);

        com.lancerx.launcher.MapRoute.Route rt = com.lancerx.launcher.MapRoute.route;
        if (rt != null) {
            // Tarjeta de la siguiente maniobra
            com.lancerx.launcher.MapRoute.Step nx = com.lancerx.launcher.MapRoute.next;
            box(canvas, mL + 18.0f, mT + 18.0f, mL + 430.0f, mT + 138.0f, 22.0f, -870375377, 0, 0.0f);
            drawTurn(canvas, mL + 74.0f, mT + 78.0f, 38.0f, nx == null ? "straight" : nx.icon);
            txt(canvas, com.lancerx.launcher.MapRoute.fmtDist(com.lancerx.launcher.MapRoute.nextM), mL + 128.0f, mT + 72.0f, 34.0f, -1, TF_B, Paint.Align.LEFT);
            txtFit(canvas, nx == null ? "Sigue la ruta" : nx.text, mL + 128.0f, mT + 108.0f, 290.0f, 18.0f, 12.0f, -2236963, TF_M, Paint.Align.LEFT);
            // Barra inferior: llegada, restante, destino, voz y cancelar
            float bT = mB - 92.0f;
            box(canvas, mL + 18.0f, bT, mR - 18.0f, mB - 18.0f, 22.0f, -870375377, 0, 0.0f);
            txt(canvas, com.lancerx.launcher.MapRoute.eta(), mL + 120.0f, bT + 42.0f, 28.0f, -12530134, TF_B, Paint.Align.LEFT);
            txt(canvas, "llegada", mL + 120.0f, bT + 62.0f, 12.0f, -6905666, TF, Paint.Align.LEFT);
            String rem = com.lancerx.launcher.MapRoute.fmtTime(com.lancerx.launcher.MapRoute.remainS) + " · " + com.lancerx.launcher.MapRoute.fmtDist(com.lancerx.launcher.MapRoute.remainM);
            txt(canvas, rem, mL + 228.0f, bT + 42.0f, 20.0f, -1, TF_M, Paint.Align.LEFT);
            txtFit(canvas, rt.destName, mL + 228.0f, bT + 62.0f, (mR - 150.0f) - (mL + 228.0f), 13.0f, 10.0f, -6905666, TF, Paint.Align.LEFT);
            boolean voice = com.lancerx.launcher.Prefs.getb(com.lancerx.launcher.Prefs.NAV_VOICE, true);
            box(canvas, mR - 146.0f, bT + 14.0f, mR - 96.0f, bT + 60.0f, 23.0f, voice ? -13740593 : 872415231, 0, 0.0f);
            txt(canvas, voice ? "🔊" : "🔇", mR - 121.0f, bT + 45.0f, 20.0f, -1, TF, Paint.Align.CENTER);
            addHit(152, mR - 150.0f, bT + 6.0f, mR - 92.0f, bT + 68.0f);
            box(canvas, mR - 84.0f, bT + 14.0f, mR - 34.0f, bT + 60.0f, 23.0f, -1755078, 0, 0.0f);
            txt(canvas, "✕", mR - 59.0f, bT + 45.0f, 22.0f, -1, TF_B, Paint.Align.CENTER);
            addHit(151, mR - 88.0f, bT + 6.0f, mR - 26.0f, bT + 68.0f);
            speedBubble(canvas, mL + 64.0f, bT + 37.0f, 38.0f);
        } else {
            // Buscador
            box(canvas, mL + 18.0f, mT + 18.0f, mL + 420.0f, mT + 78.0f, 30.0f, -870375377, 520093695, 1.0f);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(3.0f);
            this.p.setColor(-1);
            canvas.drawCircle(mL + 52.0f, mT + 45.0f, 10.0f, this.p);
            canvas.drawLine(mL + 59.0f, mT + 52.0f, mL + 67.0f, mT + 60.0f, this.p);
            this.p.setStyle(Paint.Style.FILL);
            String msg = com.lancerx.launcher.MapRoute.computing ? "Calculando ruta…" : (com.lancerx.launcher.MapRoute.error.length() > 0 ? com.lancerx.launcher.MapRoute.error : "¿A dónde vamos?");
            txtFit(canvas, msg, mL + 82.0f, mT + 55.0f, 320.0f, 20.0f, 12.0f, -1, TF_M, Paint.Align.LEFT);
            addHit(150, mL + 18.0f, mT + 18.0f, mL + 420.0f, mT + 78.0f);
            speedBubble(canvas, mL + 70.0f, mB - 70.0f, 46.0f);
            addHit(122, mL + 20.0f, mB - 120.0f, mL + 120.0f, mB - 20.0f);
        }

        // ---- Columna derecha (se recorre con el ancho extra)
        at(canvas, 2.0f);
        // Tarjeta del auto (el Evo lo dibuja su vista, anclado al centro de esta tarjeta)
        glass(canvas, 860.0f, 16.0f, 1264.0f, 336.0f, 30.0f);
        txt(canvas, "Lancer Evolution X", 884.0f, 54.0f, 17.0f, -1, TF_B, Paint.Align.LEFT);
        Icons.weather(canvas, this.p, 1176.0f, 46.0f, 30.0f, this.s.wIcon, -15066054);
        txt(canvas, this.s.wTemp, 1240.0f, 54.0f, 17.0f, -1, TF_M, Paint.Align.RIGHT);
        addHit(HomeRenderer.HIT_WEATHER, 1150.0f, 20.0f, 1264.0f, 76.0f);
        String[] lbl = {"Consumo", "Motor", "Batería"};
        int[] idx = {0, 2, 3};
        for (int i2 = 0; i2 < 3; i2++) {
            float fx = 884.0f + (i2 * 126.0f);
            txt(canvas, lbl[i2], fx, 292.0f, 12.0f, -6905666, TF, Paint.Align.LEFT);
            txtFit(canvas, this.s.statVal[idx[i2]] + " " + this.s.statUnit[idx[i2]], fx, 318.0f, 118.0f, 17.0f, 11.0f, -986118, TF_M, Paint.Align.LEFT);
        }
        addHit(121, 860.0f, 270.0f, 1264.0f, 336.0f);
        // Música
        glass(canvas, 860.0f, 352.0f, 1264.0f, 704.0f, 30.0f);
        addHit(113, 860.0f, 352.0f, 1264.0f, 600.0f);
        artBox(canvas, 884.0f, 376.0f, 150.0f, 20.0f);
        txtFit(canvas, titleOf(), 1052.0f, 420.0f, 196.0f, 24.0f, 15.0f, -1, TF_B, Paint.Align.LEFT);
        txtFit(canvas, this.s.mArtist, 1052.0f, 452.0f, 196.0f, 17.0f, 12.0f, -5589811, TF, Paint.Align.LEFT);
        txt(canvas, this.s.mSrcKind == 1 ? "Spotify" : "", 1052.0f, 500.0f, 13.0f, -6905666, TF, Paint.Align.LEFT);
        controls(canvas, 1062.0f, 630.0f, 64.0f, 18.0f, -1);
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
    private final TachDial tachDial = new TachDial();
    private float rpmShown;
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

    private void tachTheme(Canvas canvas) {
        int base = accent(-2088420);
        float cx = 600.0f;
        float cy = 320.0f;
        float rr = 262.0f;

        // Franja de fibra de carbono abajo, de lado a lado, con filo de luz.
        at(canvas, CarRenderer.EXT_T);
        this.r.set(-this.e, 600.0f, 1280.0f + this.e, 760.0f);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setShader(carbon());
        canvas.drawRect(this.r, this.p);
        this.p.setShader(new LinearGradient(0, 600.0f, 0, 640.0f, 0x66000000, 0, Shader.TileMode.CLAMP));
        canvas.drawRect(this.r, this.p);
        this.p.setShader(null);
        line(canvas, -this.e, 600.0f, 1280.0f + this.e, 600.0f, 0x33FFFFFF, 1.2f);
        // Líneas guía de los paneles laterales
        line(canvas, 40.0f, 140.0f, 330.0f, 140.0f, 0x22FFFFFF, 1.2f);
        line(canvas, 40.0f, 560.0f, 340.0f, 560.0f, 0x22FFFFFF, 1.2f);

        // ---- Centro: reloj, temperatura y dial
        at(canvas, 1.0f);
        glow(canvas, cx, cy, 330.0f, 330.0f, base & 16777215, 46);
        time(canvas, cx - 175.0f, 46.0f, 22.0f, -1, TF_B);
        temp(canvas, cx + 210.0f, 46.0f, 20.0f, -1);
        float target = Float.isNaN(this.s.rpm) ? CarRenderer.EXT_T : this.s.rpm / 1000.0f;
        this.rpmShown += (target - this.rpmShown) * 0.35f;
        if (Math.abs(target - this.rpmShown) < 0.01f) {
            this.rpmShown = target;
        }
        this.tachDial.configure(cx, cy, rr, base);
        this.tachDial.draw(canvas, this.rpmShown, 1.0f, null, null);
        addHit(122, cx - 110.0f, cy - 110.0f, cx + 110.0f, cy + 110.0f);

        // Cuadro de marcha sobre el borde inferior derecho del dial
        float gx = cx + 70.0f;
        float gy = cy + 92.0f;
        int gearBg = this.s.pressed == 123 ? -49088 : TachDial.shade(base, 0.70f);
        box(canvas, gx, gy, gx + 110.0f, gy + 92.0f, 8.0f, gearBg, 0x40FFFFFF, 1.2f);
        txt(canvas, this.s.gear, gx + 55.0f, gy + 62.0f, 64.0f, -1, TF_B, Paint.Align.CENTER);
        txt(canvas, this.s.showMode ? this.s.mode : "AUTO", gx + 55.0f, gy + 82.0f, 14.0f, -1, TF_M, Paint.Align.CENTER);
        addHit(HomeRenderer.HIT_MODE, gx, gy, gx + 110.0f, gy + 92.0f);

        // Combustible (OBD PID 2F) al centro de la franja
        float fuel = this.s.fuel;
        float fx = cx;
        float fy = 638.0f;
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(2.0f);
        this.p.setColor(-1);
        this.r.set(fx - 74.0f, fy - 19.0f, fx - 60.0f, fy);
        canvas.drawRect(this.r, this.p);
        canvas.drawLine(fx - 60.0f, fy - 14.0f, fx - 55.0f, fy - 10.0f, this.p);
        canvas.drawLine(fx - 55.0f, fy - 10.0f, fx - 55.0f, fy - 2.0f, this.p);
        this.p.setStyle(Paint.Style.FILL);
        txt(canvas, Float.isNaN(fuel) ? "--" : String.valueOf(Math.round(fuel)), fx - 44.0f, fy, 24.0f, -1, TF_B, Paint.Align.LEFT);
        txt(canvas, "%", fx - 44.0f + tw(Float.isNaN(fuel) ? "--" : String.valueOf(Math.round(fuel)), 24.0f, TF_B) + 4.0f, fy, 14.0f, -5589811, TF, Paint.Align.LEFT);
        int segs = 10;
        int lit = Float.isNaN(fuel) ? 0 : Math.round(fuel / 10.0f);
        for (int i = 0; i < segs; i++) {
            float x0 = (fx - 90.0f) + (i * 18.4f);
            int col = i < lit ? (lit <= 2 ? -49088 : -1) : 0x40FFFFFF;
            box(canvas, x0, fy + 10.0f, x0 + 14.0f, fy + 18.0f, 1.5f, col, 0, 0.0f);
        }
        addHit(121, fx - 100.0f, fy - 30.0f, fx + 100.0f, fy + 24.0f);

        // Dock de apps en la franja
        for (int i2 = 0; i2 < 7; i2++) {
            dockIcon(canvas, i2, (i2 * 74) + 378, 690.0f, 40.0f);
        }

        // ---- Izquierda: retícula con datos del motor (OBD) y velocidad
        at(canvas, CarRenderer.EXT_T);
        float gcx = 185.0f;
        float gcy = 340.0f;
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.4f);
        this.p.setColor(0x66C8CCD6);
        canvas.drawCircle(gcx, gcy, 92.0f, this.p);
        canvas.drawCircle(gcx, gcy, 58.0f, this.p);
        canvas.drawCircle(gcx, gcy, 24.0f, this.p);
        canvas.drawLine(gcx - 112.0f, gcy, gcx + 112.0f, gcy, this.p);
        canvas.drawLine(gcx, gcy - 112.0f, gcx, gcy + 112.0f, this.p);
        // Punto: acelerador a la derecha, RPM hacia arriba
        float thr = Float.isNaN(this.s.throttle) ? 0.0f : Math.min(1.0f, this.s.throttle / 100.0f);
        float rk = Math.min(1.0f, this.rpmShown / TachDial.MAX_K);
        float dx = gcx + (thr * 86.0f);
        float dy = gcy - (rk * 86.0f);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(-1);
        canvas.drawCircle(dx, dy, 6.0f, this.p);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(2.0f);
        canvas.drawCircle(dx, dy, 11.0f, this.p);
        this.p.setStyle(Paint.Style.FILL);
        int red = TachDial.mix(base, -1, 0.15f);
        txt(canvas, "MOTOR", gcx, gcy - 138.0f, 12.0f, red, TF_M, Paint.Align.CENTER);
        txt(canvas, fmt(this.s.coolant, "%.0f") + "°C", gcx, gcy - 118.0f, 17.0f, -1, TF_M, Paint.Align.CENTER);
        txt(canvas, "ADMISIÓN", gcx, gcy + 130.0f, 12.0f, red, TF_M, Paint.Align.CENTER);
        txt(canvas, fmt(this.s.intake, "%.0f") + "°C", gcx, gcy + 150.0f, 17.0f, -1, TF_M, Paint.Align.CENTER);
        txt(canvas, "VOLT", gcx - 120.0f, gcy - 8.0f, 12.0f, red, TF_M, Paint.Align.RIGHT);
        txt(canvas, fmt(this.s.volts, "%.1f"), gcx - 120.0f, gcy + 14.0f, 17.0f, -1, TF_M, Paint.Align.RIGHT);
        txt(canvas, "ACEL", gcx + 120.0f, gcy - 8.0f, 12.0f, red, TF_M, Paint.Align.LEFT);
        txt(canvas, fmt(this.s.throttle, "%.0f") + "%", gcx + 120.0f, gcy + 14.0f, 17.0f, -1, TF_M, Paint.Align.LEFT);
        addHit(121, 40.0f, 180.0f, 340.0f, 500.0f);
        // Velocidad
        String sp = String.valueOf(Math.round(this.s.speed));
        speedText(canvas, 44.0f, 548.0f, 46.0f, -1, TF_B, Paint.Align.LEFT);
        txt(canvas, this.s.speedUnit, 52.0f + tw(sp, 46.0f, TF_B), 548.0f, 16.0f, -5589811, TF_M, Paint.Align.LEFT);
        addHit(122, 30.0f, 500.0f, 300.0f, 560.0f);

        // ---- Derecha: modo, auto (vista propia), pestañas y música
        at(canvas, 2.0f);
        String mode = this.s.showMode ? this.s.mode : "AUTO";
        txt(canvas, mode, 1240.0f, 150.0f, 18.0f, -1, TF_BI, Paint.Align.RIGHT);
        line(canvas, 1240.0f - tw(mode, 18.0f, TF_BI), 158.0f, 1240.0f, 158.0f, -24064, 2.0f);
        line(canvas, 900.0f, 168.0f, 1250.0f, 168.0f, 0x22FFFFFF, 1.2f);
        addHit(HomeRenderer.HIT_MODE, 1100.0f, 120.0f, 1250.0f, 170.0f);
        String[] tabs = {"VEHÍCULO", "AUDIO", "RUTA", "APPS"};
        int[] tabHit = {121, 113, HomeRenderer.HIT_NAV_OPEN, HomeRenderer.HIT_APPS};
        float tx = 900.0f;
        for (int i3 = 0; i3 < tabs.length; i3++) {
            float w = tw(tabs[i3], 14.0f, TF_M);
            txt(canvas, tabs[i3], tx, 500.0f, 14.0f, i3 == 0 ? -1 : -5589811, TF_M, Paint.Align.LEFT);
            if (i3 == 0) {
                line(canvas, tx, 478.0f, tx + w, 478.0f, base, 2.0f);
            }
            addHit(tabHit[i3], tx - 8.0f, 470.0f, tx + w + 8.0f, 512.0f);
            tx += w + 30.0f;
        }
        line(canvas, 890.0f, 516.0f, 1250.0f, 516.0f, 0x22FFFFFF, 1.2f);
        // Música: fuente + título
        box(canvas, 900.0f, 534.0f, 940.0f, 560.0f, 4.0f, 0x33FFFFFF, 0, 0.0f);
        if (this.s.mPlaying) {
            Icons.pause(canvas, this.p, 920.0f, 547.0f, 9.0f, -1);
        } else {
            Icons.play(canvas, this.p, 921.0f, 547.0f, 9.0f, -1);
        }
        addHit(111, 896.0f, 528.0f, 944.0f, 566.0f);
        txtFit(canvas, titleOf(), 954.0f, 546.0f, 290.0f, 15.0f, 11.0f, -1, TF_M, Paint.Align.LEFT);
        txtFit(canvas, this.s.mArtist, 954.0f, 566.0f, 290.0f, 13.0f, 10.0f, -5589811, TF, Paint.Align.LEFT);
        addHit(113, 950.0f, 528.0f, 1250.0f, 574.0f);
        // Clima en la franja derecha
        Icons.weather(canvas, this.p, 1150.0f, 650.0f, 34.0f, this.s.wIcon, -15066054);
        txt(canvas, this.s.wTemp, 1176.0f, 660.0f, 22.0f, -1, TF_B, Paint.Align.LEFT);
        addHit(HomeRenderer.HIT_WEATHER, 1120.0f, 620.0f, 1260.0f, 680.0f);
    }

    private void cluster(Canvas canvas) {
        int accent = accent(-1369816);
        at(canvas, 1.0f);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(-16118510);
        canvas.drawCircle(640.0f, 372.0f, 300.0f, this.p);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(2.0f);
        this.p.setColor(-14801874);
        canvas.drawCircle(640.0f, 372.0f, 300.0f, this.p);
        this.r.set((640.0f - 300.0f) + 14.0f, (372.0f - 300.0f) + 14.0f, (640.0f + 300.0f) - 14.0f, (372.0f + 300.0f) - 14.0f);
        this.p.setStrokeWidth(16.0f);
        this.p.setStrokeCap(Paint.Cap.BUTT);
        this.p.setColor(-14538702);
        canvas.drawArc(this.r, 150.0f, 240.0f, false, this.p);
        float max = Math.max(0.01f, Math.min(1.0f, this.s.speed / Math.max(1, this.s.speedMax)));
        this.p.setColor(accent);
        canvas.drawArc(this.r, 150.0f, 240.0f * max, false, this.p);
        this.p.setStrokeWidth(2.0f);
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 >= 25) {
                break;
            }
            double radians = Math.toRadians((i2 * 10) + 150);
            float f = 300.0f - 44.0f;
            float f2 = 300.0f - (i2 % 5 == 0 ? 60 : 52);
            this.p.setColor(i2 % 5 == 0 ? -8879462 : -12827568);
            canvas.drawLine(640.0f + (((float) Math.cos(radians)) * f), 372.0f + (((float) Math.sin(radians)) * f), 640.0f + (((float) Math.cos(radians)) * f2), 372.0f + (((float) Math.sin(radians)) * f2), this.p);
            i = i2 + 1;
        }
        this.p.setStyle(Paint.Style.FILL);
        speedText(canvas, 640.0f, 232.0f, 110.0f, -1, TF_BI, Paint.Align.CENTER);
        txt(canvas, this.s.speedUnit, 640.0f, 268.0f, 20.0f, -8220512, TF_M, Paint.Align.CENTER);
        addHit(122, 500.0f, 120.0f, 780.0f, 290.0f);
        title(canvas, 640.0f, 604.0f, 14.0f, -3617062, false);
        for (int i3 = 0; i3 < 7; i3++) {
            dockIcon(canvas, i3, (i3 * 83) + 390, 672.0f, 50.0f);
        }
        at(canvas, CarRenderer.EXT_T);
        time(canvas, 44.0f, 38.0f, 22.0f, -4274992, TF_M);
        at(canvas, 2.0f);
        temp(canvas, 1236.0f, 38.0f, 18.0f, -4274992);
        String[][] strArr = {new String[]{"Temp. motor", this.s.statVal[2], "°C"}, new String[]{"Voltaje", this.s.statVal[3], "V"}, new String[]{"Consumo", this.s.statVal[0], this.s.statUnit[0]}};
        float[] fArr = {num(this.s.statVal[2]) / 130.0f, num(this.s.statVal[3]) / 16.0f, num(this.s.statVal[0]) / 20.0f};
        String[][] strArr2 = {new String[]{"Clima", this.s.wTemp.replace("°C", ""), "°C"}, new String[]{"Viaje", this.s.statVal[1], this.s.statUnit[1]}, new String[]{"Música", titleOf(), ""}};
        float[] fArr2 = {num(this.s.wTemp) / 45.0f, num(this.s.statVal[1]) / 1000.0f, CarRenderer.EXT_T};
        at(canvas, CarRenderer.EXT_T);
        int i4 = 0;
        while (true) {
            int i5 = i4;
            if (i5 >= 3) {
                break;
            }
            gauge(canvas, 40.0f, (i5 * HomeRenderer.HIT_NAV_OPEN) + 150, strArr[i5], fArr[i5], accent);
            i4 = i5 + 1;
        }
        addHit(121, 40.0f, 150.0f, 270.0f, 570.0f);
        at(canvas, 2.0f);
        int i6 = 0;
        while (true) {
            int i7 = i6;
            if (i7 >= 3) {
                addHit(120, 1010.0f, 150.0f, 1240.0f, 262.0f);
                addHit(113, 1010.0f, 430.0f, 1240.0f, 542.0f);
                return;
            } else {
                gauge(canvas, 1010.0f, (i7 * HomeRenderer.HIT_NAV_OPEN) + 150, strArr2[i7], fArr2[i7], accent);
                i6 = i7 + 1;
            }
        }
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

    private void column(Canvas canvas) {
        int accent = accent(-14790401);
        at(canvas, 1.0f);
        glow(canvas, 930.0f, 400.0f, 420.0f, 220.0f, accent & 16777215, 60);
        title(canvas, 860.0f, 64.0f, 18.0f, -1971976, false);
        for (int i = 0; i < 7; i++) {
            dockIcon(canvas, i, (i * 100) + 516, 656.0f, 60.0f);
        }
        at(canvas, CarRenderer.EXT_T);
        glass(canvas, 24.0f, 24.0f, 404.0f, 696.0f, 34.0f);
        time(canvas, 56.0f, 126.0f, 74.0f, -1, TF_L);
        txt(canvas, this.s.date, 58.0f, 158.0f, 17.0f, -6904376, TF, Paint.Align.LEFT);
        line(canvas, 56.0f, 182.0f, 372.0f, 182.0f, 486539263, 1.2f);
        Icons.weather(canvas, this.p, 84.0f, 232.0f, 52.0f, this.s.wIcon, -15986138);
        txt(canvas, this.s.wTemp, 130.0f, 234.0f, 30.0f, -1, TF_M, Paint.Align.LEFT);
        txtFit(canvas, this.s.wDesc + " · " + this.s.wCity, 130.0f, 258.0f, 240.0f, 14.0f, 11.0f, -6904376, TF, Paint.Align.LEFT);
        addHit(120, 40.0f, 196.0f, 390.0f, 284.0f);
        line(canvas, 56.0f, 290.0f, 372.0f, 290.0f, 486539263, 1.2f);
        addHit(113, 40.0f, 296.0f, 390.0f, 450.0f);
        artBox(canvas, 56.0f, 312.0f, 84.0f, 16.0f);
        txtFit(canvas, titleOf(), 158.0f, 344.0f, 210.0f, 21.0f, 14.0f, -1, TF_M, Paint.Align.LEFT);
        txtFit(canvas, this.s.mArtist, 158.0f, 370.0f, 210.0f, 15.0f, 11.0f, -6904376, TF, Paint.Align.LEFT);
        controls(canvas, 190.0f, 424.0f, 62.0f, 14.0f, -1);
        line(canvas, 56.0f, 468.0f, 372.0f, 468.0f, 486539263, 1.2f);
        String[] strArr = {"Consumo", "Distancia", "Temp. motor", "Batería"};
        int i2 = 0;
        while (true) {
            int i3 = i2;
            if (i3 < 4) {
                float f = ((i3 % 2) * 160) + 56;
                float f2 = ((i3 / 2) * 94) + 504;
                txt(canvas, strArr[i3], f, f2, 13.0f, -7562306, TF, Paint.Align.LEFT);
                txt(canvas, this.s.statVal[i3] + " " + this.s.statUnit[i3], f, f2 + 36.0f, 26.0f, -1, TF_M, Paint.Align.LEFT);
                i2 = i3 + 1;
            } else {
                addHit(121, 40.0f, 480.0f, 390.0f, 690.0f);
                at(canvas, 2.0f);
                speedText(canvas, 1236.0f, 105.0f, 84.0f, -1, TF_BI, Paint.Align.RIGHT);
                txt(canvas, this.s.speedUnit, 1236.0f, 130.0f, 18.0f, -6904376, TF_M, Paint.Align.RIGHT);
                addHit(122, 1040.0f, 20.0f, 1260.0f, 140.0f);
                return;
            }
        }
    }

    private void glassNeon(Canvas canvas) {
        int accent = accent(-3654436);
        at(canvas, CarRenderer.EXT_T);
        glow(canvas, 240.0f, 150.0f, 300.0f, 200.0f, 12462280, 120);
        pill(canvas, 40.0f, 28.0f, 190.0f, 80.0f, 26.0f);
        time(canvas, 72.0f, 63.0f, 24.0f, -1, TF_B);
        pill(canvas, 40.0f, 130.0f, 330.0f, 250.0f, 34.0f);
        addHit(113, 40.0f, 130.0f, 330.0f, 250.0f);
        artBox(canvas, 56.0f, 146.0f, 88.0f, 20.0f);
        txtFit(canvas, titleOf(), 162.0f, 182.0f, 150.0f, 22.0f, 14.0f, -1, TF_B, Paint.Align.LEFT);
        txtFit(canvas, this.s.mArtist, 162.0f, 208.0f, 150.0f, 15.0f, 11.0f, -1976321, TF, Paint.Align.LEFT);
        controls(canvas, 186.0f, 230.0f, 52.0f, 12.0f, -1);
        at(canvas, 2.0f);
        glow(canvas, 1060.0f, 600.0f, 360.0f, 220.0f, 1357030, 110);
        pill(canvas, 1010.0f, 28.0f, 1240.0f, 80.0f, 26.0f);
        Icons.weather(canvas, this.p, 1046.0f, 54.0f, 28.0f, this.s.wIcon, -13619592);
        txtFit(canvas, this.s.wTemp + " · " + this.s.wDesc, 1074.0f, 60.0f, 156.0f, 17.0f, 12.0f, -1, TF_M, Paint.Align.LEFT);
        addHit(120, 1010.0f, 28.0f, 1240.0f, 80.0f);
        pill(canvas, 950.0f, 130.0f, 1240.0f, 250.0f, 34.0f);
        addHit(122, 950.0f, 130.0f, 1240.0f, 250.0f);
        speedText(canvas, 1095.0f, 200.0f, 64.0f, -1, TF_BI, Paint.Align.CENTER);
        txt(canvas, this.s.speedUnit, 1095.0f, 230.0f, 16.0f, -1976321, TF_M, Paint.Align.CENTER);
        at(canvas, 1.0f);
        glow(canvas, 640.0f, 560.0f, 380.0f, 60.0f, accent & 16777215, 90);
        title(canvas, 640.0f, 62.0f, 22.0f, -1, false);
        pill(canvas, 330.0f, 624.0f, 950.0f, 700.0f, 38.0f);
        for (int i = 0; i < 7; i++) {
            dockIcon(canvas, i, (i * 92) + 380, 662.0f, 50.0f);
        }
    }

    private void pill(Canvas canvas, float f, float f2, float f3, float f4, float f5) {
        box(canvas, f, f2, f3, f4, f5, 452984831, 1191182335, 1.4f);
    }

    private void hud(Canvas canvas) {
        int accent = accent(-14096676);
        int i = accent & 16777215;
        at(canvas, CarRenderer.EXT_T);
        for (float f = -400.0f; f <= this.dw + 400.0f; f += 80.0f) {
            line(canvas, f, CarRenderer.EXT_T, f, 720.0f, a(28, 1989220), 1.0f);
        }
        int i2 = 0;
        while (true) {
            int i3 = i2;
            if (i3 > 720) {
                break;
            }
            line(canvas, -400.0f, i3, this.dw + 400.0f, i3, a(28, 1989220), 1.0f);
            i2 = i3 + 80;
        }
        time(canvas, 44.0f, 38.0f, 20.0f, -6892841, TF_M);
        int a = a(255, mix(i, 16777215, 0.35f));
        callout(canvas, 520.0f + this.e, 392.0f, 330.0f, 190.0f, false, "TEMP. MOTOR", this.s.statVal[2], "°C", accent, a);
        callout(canvas, 560.0f + this.e, 530.0f, 300.0f, 600.0f, false, "BATERÍA", this.s.statVal[3], "V", accent, a);
        callout(canvas, 900.0f + this.e, 396.0f, 1000.0f + (2.0f * this.e), 190.0f, true, "CONSUMO", this.s.statVal[0], this.s.statUnit[0], accent, a);
        callout(canvas, 820.0f + this.e, 520.0f, 1010.0f + (2.0f * this.e), 600.0f, true, "VIAJE", this.s.statVal[1], this.s.statUnit[1], accent, a);
        addHit(121, 100.0f, 140.0f, this.dw - 80.0f, 620.0f);
        media(canvas, 40.0f, 628.0f, 340.0f, 692.0f, 42.0f, -1310721, a, false, 11.0f);
        at(canvas, 2.0f);
        temp(canvas, 1236.0f, 38.0f, 17.0f, -6892841);
        at(canvas, 1.0f);
        glow(canvas, 640.0f, 490.0f, 360.0f, 40.0f, i, 70);
        title(canvas, 640.0f, 56.0f, 17.0f, -5575701, false);
        this.r.set(540.0f, 90.0f, 740.0f, 290.0f);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(8.0f);
        this.p.setStrokeCap(Paint.Cap.BUTT);
        this.p.setColor(-14793136);
        canvas.drawArc(this.r, 200.0f, 140.0f, false, this.p);
        float max = Math.max(0.01f, Math.min(1.0f, this.s.speed / Math.max(1, this.s.speedMax)));
        this.p.setColor(accent);
        canvas.drawArc(this.r, 200.0f, 140.0f * max, false, this.p);
        this.p.setStyle(Paint.Style.FILL);
        speedText(canvas, 640.0f, 214.0f, 40.0f, -1310721, TF_BI, Paint.Align.CENTER);
        txt(canvas, this.s.speedUnit.toUpperCase(), 640.0f, 242.0f, 12.0f, a, TF_M, Paint.Align.CENTER);
        addHit(122, 540.0f, 130.0f, 740.0f, 260.0f);
        for (int i4 = 0; i4 < 7; i4++) {
            dockIcon(canvas, i4, ((i4 - 3) * 76) + 640, 684.0f, 40.0f);
        }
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

    private void sport(Canvas canvas) {
        int accent = accent(-4977124);
        int i = accent & 16777215;
        at(canvas, CarRenderer.EXT_T);
        this.path.reset();
        this.path.moveTo((560.0f + this.e) - (400.0f * (-0.3611111f)), -400.0f);
        this.path.lineTo(this.dw + 600.0f, -400.0f);
        this.path.lineTo(this.dw + 600.0f, 1120.0f);
        this.path.lineTo(560.0f + this.e + (1120.0f * (-0.3611111f)), 1120.0f);
        this.path.close();
        this.p.setStyle(Paint.Style.FILL);
        this.p.setShader(new LinearGradient(560.0f + this.e, CarRenderer.EXT_T, this.dw, 720.0f, new int[]{mix(i, 16777215, 0.08f) | (-16777216), accent}, (float[]) null, Shader.TileMode.CLAMP));
        canvas.drawPath(this.path, this.p);
        this.p.setShader(null);
        for (int i2 = 0; i2 < 20; i2++) {
            float f = 560.0f + this.e + (i2 * 90);
            if (f > this.dw + 700.0f) {
                break;
            }
            this.path.reset();
            this.path.moveTo((40.0f + f) - (400.0f * (-0.3611111f)), -400.0f);
            this.path.lineTo((60.0f + f) - (400.0f * (-0.3611111f)), -400.0f);
            this.path.lineTo(60.0f + f + (1120.0f * (-0.3611111f)), 1120.0f);
            this.path.lineTo(f + 40.0f + (1120.0f * (-0.3611111f)), 1120.0f);
            this.path.close();
            this.p.setColor(a(40, 16777215));
            canvas.drawPath(this.path, this.p);
        }
        speedText(canvas, 56.0f, 420.0f, 250.0f, -1, TF_BI, Paint.Align.LEFT);
        txt(canvas, this.s.speedUnit.toUpperCase(), 66.0f, 478.0f, 22.0f, -3617064, TF_B, Paint.Align.LEFT);
        addHit(122, 40.0f, 200.0f, 560.0f, 500.0f);
        title(canvas, 62.0f, 80.0f, 26.0f, -1, true);
        time(canvas, 62.0f, 150.0f, 17.0f, -5590336, TF_M);
        txt(canvas, this.s.outTemp + " " + this.s.wDesc, 62.0f + tw(this.s.time, 17.0f, TF_M) + 14.0f, 150.0f, 17.0f, -5590336, TF, Paint.Align.LEFT);
        addHit(120, 200.0f, 126.0f, 480.0f, 160.0f);
        glass(canvas, 40.0f, 584.0f, 560.0f, 692.0f, 30.0f);
        addHit(113, 40.0f, 584.0f, 560.0f, 692.0f);
        artBox(canvas, 56.0f, 600.0f, 76.0f, 18.0f);
        txtFit(canvas, titleOf(), 152.0f, 630.0f, 210.0f, 22.0f, 14.0f, -1, TF_B, Paint.Align.LEFT);
        txtFit(canvas, this.s.mArtist, 152.0f, 658.0f, 210.0f, 15.0f, 11.0f, -4932406, TF, Paint.Align.LEFT);
        controls(canvas, 400.0f, 640.0f, 56.0f, 13.0f, -1);
        at(canvas, 1.5f);
        glow(canvas, 850.0f, 400.0f, 420.0f, 220.0f, mix(i, 16777215, 0.25f), 90);
        at(canvas, 2.0f);
        for (int i3 = 0; i3 < 7; i3++) {
            dockIcon(canvas, i3, (i3 * 84) + 650, 652.0f, 54.0f);
        }
    }

    private void light(Canvas canvas) {
        at(canvas, CarRenderer.EXT_T);
        time(canvas, 48.0f, 52.0f, 26.0f, -15197148, TF_B);
        speedText(canvas, 48.0f, 170.0f, 96.0f, -15197148, TF_BI, Paint.Align.LEFT);
        txt(canvas, this.s.speedUnit, 52.0f, 202.0f, 18.0f, -9405812, TF_M, Paint.Align.LEFT);
        addHit(122, 40.0f, 80.0f, 300.0f, 210.0f);
        at(canvas, 1.0f);
        title(canvas, 640.0f, 50.0f, 16.0f, -12828080, false);
        card(canvas, 300.0f, 610.0f, 980.0f, 698.0f, 44.0f);
        for (int i = 0; i < 7; i++) {
            dockIcon(canvas, i, (i * 96) + 352, 654.0f, 56.0f);
        }
        at(canvas, 2.0f);
        temp(canvas, 1232.0f, 50.0f, 20.0f, -15197148);
        card(canvas, 880.0f, 92.0f, 1236.0f, 262.0f);
        addHit(113, 880.0f, 92.0f, 1236.0f, 262.0f);
        artBox(canvas, 902.0f, 114.0f, 90.0f, 18.0f);
        txtFit(canvas, titleOf(), 1010.0f, 150.0f, 210.0f, 22.0f, 14.0f, -15197148, TF_B, Paint.Align.LEFT);
        txtFit(canvas, this.s.mArtist, 1010.0f, 176.0f, 210.0f, 15.0f, 11.0f, -9405812, TF, Paint.Align.LEFT);
        controls(canvas, 1040.0f, 224.0f, 50.0f, 14.0f, -15197148);
        card(canvas, 880.0f, 282.0f, 1236.0f, 412.0f);
        addHit(120, 880.0f, 282.0f, 1236.0f, 412.0f);
        Icons.weather(canvas, this.p, 930.0f, 347.0f, 52.0f, this.s.wIcon, -1);
        txt(canvas, this.s.wTemp, 980.0f, 350.0f, 34.0f, -15197148, TF_B, Paint.Align.LEFT);
        txtFit(canvas, this.s.wDesc + " · " + this.s.wCity, 980.0f, 378.0f, 240.0f, 14.0f, 11.0f, -9405812, TF, Paint.Align.LEFT);
        card(canvas, 880.0f, 432.0f, 1236.0f, 584.0f);
        addHit(121, 880.0f, 432.0f, 1236.0f, 584.0f);
        String[] strArr = {"Consumo", "Distancia", "Motor", "Batería"};
        for (int i2 = 0; i2 < 4; i2++) {
            float f = ((i2 % 2) * 170) + 906;
            float f2 = ((i2 / 2) * 62) + 472;
            txt(canvas, strArr[i2], f, f2, 12.0f, -9405812, TF, Paint.Align.LEFT);
            txt(canvas, this.s.statVal[i2] + " " + this.s.statUnit[i2], f, f2 + 24.0f, 19.0f, -15197148, TF_B, Paint.Align.LEFT);
        }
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

    private void cinema(Canvas canvas) {
        int accent = accent(-55236) & 16777215;
        at(canvas, CarRenderer.EXT_T);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setShader(new LinearGradient(CarRenderer.EXT_T, 380.0f, CarRenderer.EXT_T, 440.0f, new int[]{a(0, accent), a(150, accent), a(0, accent)}, new float[]{CarRenderer.EXT_T, 0.5f, 1.0f}, Shader.TileMode.CLAMP));
        canvas.drawRect(-600.0f, 380.0f, this.dw + 600.0f, 440.0f, this.p);
        this.p.setShader(null);
        at(canvas, 1.0f);
        glow(canvas, 640.0f, 560.0f, 460.0f, 50.0f, accent, 80);
        at(canvas, CarRenderer.EXT_T);
        this.p.setColor(-16777216);
        canvas.drawRect(-600.0f, -200.0f, this.dw + 600.0f, 64.0f, this.p);
        canvas.drawRect(-600.0f, 596.0f, this.dw + 600.0f, 1000.0f, this.p);
        title(canvas, 48.0f, 40.0f, 17.0f, -1973012, true);
        speedText(canvas, 60.0f, 684.0f, 64.0f, -1, TF_L, Paint.Align.LEFT);
        txt(canvas, this.s.speedUnit, 70.0f + tw(String.valueOf(Math.round(this.s.speed)), 64.0f, TF_L), 684.0f, 16.0f, -8222056, TF, Paint.Align.LEFT);
        addHit(122, 40.0f, 616.0f, 280.0f, 712.0f);
        at(canvas, 1.0f);
        for (int i = 0; i < 7; i++) {
            dockIcon(canvas, i, (i * 70) + 420, 656.0f, 44.0f);
        }
        at(canvas, 2.0f);
        txt(canvas, this.s.time + "   ·   " + this.s.outTemp, 1232.0f, 40.0f, 17.0f, -4274992, TF_M, Paint.Align.RIGHT);
        addHit(HomeRenderer.HIT_CLOCK, 1000.0f, 14.0f, 1240.0f, 52.0f);
        addHit(113, 940.0f, 610.0f, 1260.0f, 706.0f);
        artBox(canvas, 960.0f, 622.0f, 62.0f, 14.0f);
        txtFit(canvas, titleOf(), 1034.0f, 646.0f, 110.0f, 17.0f, 12.0f, -1, TF_B, Paint.Align.LEFT);
        txtFit(canvas, this.s.mArtist, 1034.0f, 670.0f, 110.0f, 13.0f, 10.0f, -8222056, TF, Paint.Align.LEFT);
        controls(canvas, 1150.0f, 650.0f, 32.0f, 11.0f, -1);
    }
}
