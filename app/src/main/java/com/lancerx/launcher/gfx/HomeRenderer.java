package com.lancerx.launcher.gfx;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import com.lancerx.launcher.gfx.UiState;

public final class HomeRenderer {
    private static final int BG = -16513269;
    private static final int CARD = -16184046;
    private static final int CARD_LINE = -14999255;
    public static final float DH = 780.0f;
    public static final int DOCK_SLOTS = 7;
    private static final float G_START = 147.0f;
    private static final float G_SWEEP = 246.0f;
    public static final int HIT_APPS = 130;
    public static final int HIT_CLOCK = 101;
    public static final int HIT_HOME = 100;
    public static final int HIT_MEDIA = 113;
    public static final int HIT_MODE = 123;
    public static final int HIT_NAV_OPEN = 140;
    public static final int HIT_NAV_SPLIT = 141;
    public static final int HIT_NEXT = 112;
    public static final int HIT_NONE = -1;
    public static final int HIT_PLAY = 111;
    public static final int HIT_PREV = 110;
    public static final int HIT_SPEED = 122;
    public static final int HIT_STATS = 121;
    public static final int HIT_STATUS = 125;
    public static final int HIT_TITLE = 124;
    public static final int HIT_WEATHER = 120;
    private static final float LEFT_R = 302.0f;
    private static final int RED = -56284;
    private static final float RIGHT_M = 16.0f;
    private static final float RIGHT_W = 350.0f;
    private static final int TXT = -854535;
    private static final int TXT2 = -7431506;
    private static final int TXT3 = -5655354;
    private float artSize;
    public int design;
    public boolean drive;
    private boolean navOn;
    private static final Typeface TF = Typeface.create("sans-serif", 0);
    private static final Typeface TF_M = Typeface.create("sans-serif-medium", 0);
    private static final Typeface TF_B = Typeface.create("sans-serif", 1);
    private static final Typeface TF_BI = Typeface.create("sans-serif", 3);
    private static final Typeface TF_I = Typeface.create("sans-serif", 2);
    private final Designs designs = new Designs();
    private final Paint p = new Paint(1);
    private final RectF r = new RectF();
    private final RectF r2 = new RectF();
    private final Path path = new Path();
    private final Geo geo = new Geo();
    private final RectF navR = new RectF();
    private final RectF mediaR = new RectF();
    private final RectF leftR = new RectF();

    public static final class Geo {
        public float carLeft;
        public float carScale;
        public float carTop;
        public float carUnit;
        public final RectF carView = new RectF();
        public float carViewOx;
        public float carViewOy;
        public boolean compact;
        public float cx;
        public float dw;
        public float ox;
        public float oy;
        public float rightX;
        public float sc;
    }

    public Geo geo(int i, int i2) {
        if (this.design > 0) {
            return geoDesign(i, i2);
        }
        Geo geo = this.geo;
        geo.compact = this.drive && ((float) i) < ((float) i2) * 1.15f;
        float max = geo.compact ? 700.0f : Math.max(1180.0f, Math.min(1900.0f, (i * 780.0f) / i2));
        geo.dw = max;
        geo.sc = Math.min(i / max, i2 / 780.0f);
        geo.ox = (i - (geo.sc * max)) / 2.0f;
        geo.oy = (i2 - (geo.sc * 780.0f)) / 2.0f;
        geo.rightX = (max - RIGHT_M) - RIGHT_W;
        if (this.drive) {
            float f = geo.compact ? max - 10.0f : (max / 2.0f) - 6.0f;
            geo.cx = (10.0f + f) / 2.0f;
            geo.carScale = Math.min(geo.compact ? 0.72f : 1.0f, ((f - 10.0f) - 6.0f) / 716.0f);
            geo.carLeft = (geo.cx - 8.0f) - (380.0f * geo.carScale);
            geo.carTop = (geo.compact ? 312.0f : 372.0f) - (275.0f * geo.carScale);
        } else {
            geo.cx = (LEFT_R + geo.rightX) / 2.0f;
            geo.carScale = Math.min(1.0f, ((geo.rightX - LEFT_R) + 24.0f) / 716.0f);
            geo.carLeft = (geo.cx - 8.0f) - (380.0f * geo.carScale);
            geo.carTop = 430.0f - (275.0f * geo.carScale);
        }
        float f2 = geo.sc * geo.carScale;
        geo.carUnit = f2;
        geo.carViewOx = 14.0f * f2;
        geo.carViewOy = CarRenderer.EXT_T * f2;
        geo.carView.set((geo.ox + (geo.sc * geo.carLeft)) - geo.carViewOx, (geo.oy + (geo.sc * geo.carTop)) - geo.carViewOy, geo.ox + (geo.sc * geo.carLeft) + (774.0f * f2), (f2 * 368.0f) + geo.oy + (geo.sc * geo.carTop));
        return geo;
    }

    private Geo geoDesign(int i, int i2) {
        Geo geo = this.geo;
        float[] anchor = this.designs.anchor(this.design);
        float scale = this.designs.scale(i, i2);
        float offX = this.designs.offX(i, i2);
        float offY = this.designs.offY(i, i2);
        float f = (anchor[2] / 760.0f) * scale;
        geo.compact = false;
        geo.sc = scale;
        geo.ox = offX;
        geo.oy = offY;
        geo.dw = 1280.0f + (2.0f * this.designs.extra(i, i2));
        geo.carUnit = f;
        geo.carViewOx = 14.0f * f;
        geo.carViewOy = CarRenderer.EXT_T * f;
        float extra = (offX + ((anchor[0] + (anchor[3] * this.designs.extra(i, i2))) * scale)) - (380.0f * f);
        float f2 = ((anchor[1] * scale) + offY) - (275.0f * f);
        geo.carView.set(extra - geo.carViewOx, f2 - geo.carViewOy, extra + (774.0f * f), f2 + (f * 368.0f));
        return geo;
    }

    private int slots(Geo geo) {
        return geo.compact ? 4 : 7;
    }

    private void layoutDrive(Geo geo) {
        this.navOn = !geo.compact;
        if (geo.compact) {
            this.leftR.set(10.0f, 80.0f, geo.dw - 10.0f, 412.0f);
            this.mediaR.set(10.0f, 424.0f, geo.dw - 10.0f, 560.0f);
            this.navR.set(CarRenderer.EXT_T, CarRenderer.EXT_T, CarRenderer.EXT_T, CarRenderer.EXT_T);
        } else {
            float f = geo.dw / 2.0f;
            this.leftR.set(10.0f, 80.0f, f - 6.0f, 560.0f);
            this.navR.set(f + 6.0f, 80.0f, geo.dw - 10.0f, 322.0f);
            this.mediaR.set(f + 6.0f, 334.0f, geo.dw - 10.0f, 560.0f);
        }
        this.artSize = Math.min(150.0f, (this.mediaR.bottom - this.mediaR.top) - 44.0f);
    }

    private static boolean in(RectF rectF, float f, float f2) {
        return f >= rectF.left && f <= rectF.right && f2 >= rectF.top && f2 <= rectF.bottom;
    }

    private float ctlX(int i) {
        return this.mediaR.left + 18.0f + this.artSize + 22.0f + 36.0f + (i * 84.0f);
    }

    private float ctlY(boolean z) {
        return this.mediaR.bottom - (z ? 28.0f : 46.0f);
    }

    private float dockX(int i, float f, int i2) {
        return 114.0f + ((i * (f - 228.0f)) / (i2 - 1));
    }

    public int hit(int i, int i2, float f, float f2) {
        if (this.design > 0) {
            return this.designs.hit(i, i2, f, f2);
        }
        Geo geo = geo(i, i2);
        float f3 = (f - geo.ox) / geo.sc;
        float f4 = (f2 - geo.oy) / geo.sc;
        float f5 = geo.rightX;
        if (f4 >= 722.0f) {
            if (Math.abs(f3 - (geo.dw / 2.0f)) < 90.0f) {
                return HIT_APPS;
            }
            return -1;
        }
        if (f4 > 566.0f) {
            int slots = slots(geo);
            for (int i3 = 0; i3 < slots; i3++) {
                if (Math.abs(f3 - dockX(i3, geo.dw, slots)) < (geo.dw - 228.0f) / ((slots - 1) * 2.0f)) {
                    return i3;
                }
            }
            return -1;
        }
        if (f4 < 68.0f) {
            if (f3 < 100.0f) {
                return 100;
            }
            if (f3 < 280.0f) {
                return HIT_CLOCK;
            }
            if (f3 > geo.dw - 330.0f) {
                return HIT_STATUS;
            }
            return -1;
        }
        if (this.drive) {
            return hitDrive(geo, f3, f4);
        }
        if (f3 <= f5 || f3 >= RIGHT_W + f5) {
            if (f3 >= LEFT_R) {
                if (f4 <= 80.0f || f4 >= 140.0f || Math.abs(f3 - (geo.cx + 15.0f)) >= 150.0f) {
                    return -1;
                }
                return HIT_TITLE;
            }
            if (f4 <= 314.0f || f4 >= 388.0f) {
                if (f4 < 310.0f) {
                    return 122;
                }
                return (f4 <= 407.0f || f4 >= 548.0f) ? -1 : 120;
            }
            if (f3 > 150.0f) {
                return HIT_MODE;
            }
            return -1;
        }
        if (f4 <= 88.0f || f4 >= 280.0f) {
            return (f4 <= 296.0f || f4 >= 548.0f) ? -1 : 121;
        }
        if (f4 > 196.0f) {
            if (f3 > f5 + 150.0f && f3 < f5 + 226.0f) {
                return 110;
            }
            if (f3 >= f5 + 226.0f && f3 < 290.0f + f5) {
                return 111;
            }
            if (f3 >= 290.0f + f5 && f3 < RIGHT_W + f5) {
                return 112;
            }
        }
        return 113;
    }

    private int hitDrive(Geo geo, float f, float f2) {
        layoutDrive(geo);
        if (this.navOn && in(this.navR, f, f2)) {
            return (f2 <= this.navR.bottom - 74.0f || f < (this.navR.left + this.navR.right) / 2.0f) ? HIT_NAV_OPEN : HIT_NAV_SPLIT;
        }
        if (in(this.mediaR, f, f2)) {
            if (Math.abs(f2 - ctlY(geo.compact)) < 40.0f) {
                if (Math.abs(f - ctlX(0)) < 40.0f) {
                    return 110;
                }
                if (Math.abs(f - ctlX(1)) < 40.0f) {
                    return 111;
                }
                if (Math.abs(f - ctlX(2)) < 40.0f) {
                    return 112;
                }
            }
            return 113;
        }
        if (in(this.leftR, f, f2)) {
            if (f2 < 150.0f && Math.abs(f - geo.cx) < 150.0f) {
                return HIT_TITLE;
            }
            if (f2 > this.leftR.bottom - 90.0f) {
                return f < geo.cx ? 122 : 120;
            }
        }
        return -1;
    }

    private void txt(Canvas canvas, String str, float f, float f2, float f3, int i, Typeface typeface, Paint.Align align) {
        this.p.setShader(null);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(i);
        this.p.setTypeface(typeface);
        this.p.setTextSize(f3);
        this.p.setTextAlign(align);
        canvas.drawText(str, f, f2, this.p);
    }

    private String fit(String str, float f, float f2, Typeface typeface) {
        this.p.setTypeface(typeface);
        this.p.setTextSize(f2);
        if (this.p.measureText(str) > f) {
            int length = str.length();
            while (length > 1 && this.p.measureText(str.substring(0, length) + "…") > f) {
                length--;
            }
            return str.substring(0, length) + "…";
        }
        return str;
    }

    private void txtFit(Canvas canvas, String str, float f, float f2, float f3, float f4, float f5, int i, Typeface typeface, Paint.Align align) {
        this.p.setTypeface(typeface);
        this.p.setTextSize(f4);
        float f6 = f4;
        while (f6 > f5 && this.p.measureText(str) > f3) {
            f6 -= 0.5f;
            this.p.setTextSize(f6);
        }
        txt(canvas, fit(str, f3, f6, typeface), f, f2, f6, i, typeface, align);
    }

    private void card(Canvas canvas, float f, float f2, float f3, float f4, float f5) {
        this.r.set(f, f2, f3, f4);
        this.p.setShader(null);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(CARD);
        canvas.drawRoundRect(this.r, f5, f5, this.p);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.4f);
        this.p.setColor(CARD_LINE);
        canvas.drawRoundRect(this.r, f5, f5, this.p);
        this.p.setStyle(Paint.Style.FILL);
    }

    public void draw(Canvas canvas, int i, int i2, UiState uiState) {
        if (this.design <= 0) {
            Geo geo = geo(i, i2);
            canvas.drawColor(BG);
            this.p.setStyle(Paint.Style.FILL);
            this.p.setShader(new RadialGradient(i / 2.0f, i2 * 0.52f, Math.max(i, i2) * 0.62f, new int[]{-15723494, -16250096, BG}, new float[]{CarRenderer.EXT_T, 0.55f, 1.0f}, Shader.TileMode.CLAMP));
            canvas.drawRect(CarRenderer.EXT_T, CarRenderer.EXT_T, i, i2, this.p);
            this.p.setShader(null);
            canvas.save();
            canvas.translate(geo.ox, geo.oy);
            canvas.scale(geo.sc, geo.sc);
            drawStreaks(canvas, geo);
            drawTopBar(canvas, geo, uiState);
            if (this.drive) {
                drawDrive(canvas, geo, uiState);
            } else {
                drawSpeed(canvas, uiState);
                drawMode(canvas, uiState);
                drawWeather(canvas, uiState);
                drawTitle(canvas, geo);
                drawMedia(canvas, geo, uiState);
                drawStats(canvas, geo, uiState);
            }
            drawDock(canvas, geo, uiState);
            drawBottom(canvas, geo, uiState);
            canvas.restore();
            return;
        }
        this.designs.draw(canvas, i, i2, uiState, this.design);
    }

    private void streak(Canvas canvas, float f, float f2, float f3, float f4, float f5, int i) {
        this.path.reset();
        this.path.moveTo(f + f5, f2);
        this.path.lineTo(f + f5 + f3, f2);
        this.path.lineTo(f + f3, f2 + f4);
        this.path.lineTo(f, f2 + f4);
        this.path.close();
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(i);
        canvas.drawPath(this.path, this.p);
    }

    private void drawStreaks(Canvas canvas, Geo geo) {
        float f = geo.cx;
        streak(canvas, f - 230.0f, 96.0f, 26.0f, 190.0f, 110.0f, 581964828);
        streak(canvas, f - 180.0f, 96.0f, 10.0f, 160.0f, 90.0f, 816845852);
        streak(canvas, f - 280.0f, 150.0f, 14.0f, 150.0f, 80.0f, 414192668);
        streak(canvas, f + 250.0f, 96.0f, 18.0f, 120.0f, 70.0f, 447747100);
    }

    private void drawTopBar(Canvas canvas, Geo geo, UiState uiState) {
        this.r.set(10.0f, 6.0f, geo.dw - 10.0f, 66.0f);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(-16249839);
        canvas.drawRoundRect(this.r, RIGHT_M, RIGHT_M, this.p);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.3f);
        this.p.setColor(-15459807);
        canvas.drawRoundRect(this.r, RIGHT_M, RIGHT_M, this.p);
        Icons.home(canvas, this.p, 54.0f, 34.0f, 30.0f, uiState.pressed == 100 ? RED : -1446413);
        txt(canvas, uiState.time, 120.0f, 44.0f, 30.0f, TXT, TF, Paint.Align.LEFT);
        float f = geo.dw - 27.0f;
        txt(canvas, uiState.outTemp, f, 43.0f, 26.0f, TXT, TF, Paint.Align.RIGHT);
        float measureText = (f - this.p.measureText(uiState.outTemp)) - 28.0f;
        Icons.battery(canvas, this.p, measureText, 35.0f, 28.0f, -1446413, uiState.battery);
        Icons.signal(canvas, this.p, measureText - 38.0f, 36.0f, 24.0f, uiState.mobile ? -1446413 : 1726606835);
        Icons.wifi(canvas, this.p, measureText - 76.0f, 36.0f, 26.0f, uiState.wifi ? -1446413 : 1726606835);
        Icons.bluetooth(canvas, this.p, measureText - 114.0f, 35.0f, 28.0f, uiState.bt ? -1446413 : 1726606835);
    }

    private void drawSpeed(Canvas canvas, UiState uiState) {
        this.p.setShader(new RadialGradient(160.0f, 215.0f, 150.0f, new int[]{-16052460, -16315890, 461326}, new float[]{CarRenderer.EXT_T, 0.8f, 1.0f}, Shader.TileMode.CLAMP));
        this.p.setStyle(Paint.Style.FILL);
        canvas.drawCircle(160.0f, 215.0f, 150.0f, this.p);
        this.p.setShader(null);
        Icons.stroke(this.p, -15789030, 3.0f);
        canvas.drawCircle(160.0f, 215.0f, 142.0f, this.p);
        this.r.set(160.0f - 122.0f, 215.0f - 122.0f, 160.0f + 122.0f, 215.0f + 122.0f);
        Icons.stroke(this.p, -14539219, 13.0f);
        this.p.setStrokeCap(Paint.Cap.BUTT);
        canvas.drawArc(this.r, G_START, G_SWEEP, false, this.p);
        float max = G_SWEEP * Math.max(CarRenderer.EXT_T, Math.min(1.0f, uiState.speed / Math.max(1, uiState.speedMax)));
        if (max > 0.5f) {
            this.p.setStrokeCap(Paint.Cap.BUTT);
            this.p.setColor(587143706);
            this.p.setStrokeWidth(26.0f);
            canvas.drawArc(this.r, G_START, max, false, this.p);
            this.p.setColor(1157569050);
            this.p.setStrokeWidth(19.0f);
            canvas.drawArc(this.r, G_START, max, false, this.p);
            this.p.setColor(-57569);
            this.p.setStrokeWidth(13.0f);
            canvas.drawArc(this.r, G_START, max, false, this.p);
        }
        this.p.setStyle(Paint.Style.FILL);
        txt(canvas, uiState.speedUnit, 160.0f, 171.0f, 21.0f, TXT, TF, Paint.Align.CENTER);
        String num = Integer.toString(Math.round(uiState.speed));
        txt(canvas, num, 160.0f + 4.0f, 243.0f, num.length() >= 3 ? 70.0f : 80.0f, TXT, TF_BI, Paint.Align.CENTER);
        txt(canvas, "0", 160.0f - 73.0f, 291.0f, 20.0f, TXT2, TF, Paint.Align.CENTER);
        txt(canvas, Integer.toString(uiState.speedMax), 160.0f + 76.0f, 291.0f, 20.0f, TXT2, TF, Paint.Align.CENTER);
    }

    private void drawMode(Canvas canvas, UiState uiState) {
        this.r.set(22.0f, 314.0f, 292.0f, 386.0f);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(-16249840);
        canvas.drawRoundRect(this.r, RIGHT_M, RIGHT_M, this.p);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.3f);
        this.p.setColor(-15459807);
        canvas.drawRoundRect(this.r, RIGHT_M, RIGHT_M, this.p);
        txt(canvas, uiState.gear, 76.0f, 363.0f, 40.0f, TXT, TF_B, Paint.Align.CENTER);
        if (uiState.showMode) {
            this.r.set(152.0f, 327.0f, 292.0f, 380.0f);
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(uiState.pressed == 123 ? -15328220 : -15920616);
            canvas.drawRoundRect(this.r, 12.0f, 12.0f, this.p);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setColor(CARD_LINE);
            canvas.drawRoundRect(this.r, 12.0f, 12.0f, this.p);
            txt(canvas, uiState.mode, 224.0f, 361.0f, 24.0f, RED, TF_M, Paint.Align.CENTER);
        }
    }

    private void drawWeather(Canvas canvas, UiState uiState) {
        card(canvas, 12.0f, 407.0f, 278.0f, 547.0f, 20.0f);
        Icons.weather(canvas, this.p, 64.0f, 462.0f, 62.0f, uiState.wIcon, CARD);
        txt(canvas, uiState.wTemp, 116.0f, 462.0f, 44.0f, TXT, TF, Paint.Align.LEFT);
        txt(canvas, fit(uiState.wCity, 152.0f, 22.0f, TF), 116.0f, 494.0f, 22.0f, TXT, TF, Paint.Align.LEFT);
        txt(canvas, fit(uiState.wDesc, 200.0f, 19.0f, TF), 38.0f, 526.0f, 19.0f, TXT2, TF, Paint.Align.LEFT);
    }

    private void spaced(Canvas canvas, String str, float f, float f2, float f3, float f4, int i, Typeface typeface) {
        this.p.setShader(null);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setTypeface(typeface);
        this.p.setTextSize(f3);
        this.p.setColor(i);
        this.p.setTextAlign(Paint.Align.LEFT);
        float f5 = CarRenderer.EXT_T;
        float[] fArr = new float[str.length()];
        for (int i2 = 0; i2 < str.length(); i2++) {
            fArr[i2] = this.p.measureText(str.substring(i2, i2 + 1));
            f5 += fArr[i2];
        }
        float max = (f4 - f5) / Math.max(1, str.length() - 1);
        for (int i3 = 0; i3 < str.length(); i3++) {
            canvas.drawText(str.substring(i3, i3 + 1), f, f2, this.p);
            f += fArr[i3] + max;
        }
    }

    private void drawTitle(Canvas canvas, Geo geo) {
        float f = geo.cx + 15.0f;
        spaced(canvas, "MITSUBISHI", f - 135.0f, 120.0f, 27.0f, 270.0f, -3551529, TF_BI);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(RED);
        this.r.set(f - 20.0f, 130.0f, f + 20.0f, 133.5f);
        canvas.drawRoundRect(this.r, 1.7f, 1.7f, this.p);
    }

    private void drawMedia(Canvas canvas, Geo geo, UiState uiState) {
        float f = geo.rightX;
        card(canvas, f, 89.0f, f + RIGHT_W, 277.0f, 22.0f);
        this.r.set(21.0f + f, 114.0f, 151.0f + f, 241.0f);
        if (uiState.mArt != null) {
            canvas.drawBitmap(uiState.mArt, (Rect) null, this.r, (Paint) null);
        } else {
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(-15723237);
            canvas.drawRoundRect(this.r, 8.0f, 8.0f, this.p);
            Icons.musicNote(canvas, this.p, f + 86.0f, 177.0f, 58.0f, -12958638);
        }
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.2f);
        this.p.setColor(-14472653);
        canvas.drawRoundRect(this.r, 8.0f, 8.0f, this.p);
        float f2 = f + 172.0f;
        txtFit(canvas, (uiState.mTitle == null || uiState.mTitle.length() == 0) ? "Sin reproducción" : uiState.mTitle, f2, 137.0f, 164.0f, 27.0f, 19.0f, TXT, TF_M, Paint.Align.LEFT);
        txtFit(canvas, uiState.mArtist == null ? "" : uiState.mArtist, f2, 165.0f, 164.0f, 20.0f, 15.0f, -8418141, TF, Paint.Align.LEFT);
        if (uiState.mSrcKind == 1) {
            Icons.spotifyLogo(canvas, this.p, f2 + 12.0f, 192.0f, 12.0f, CARD);
        } else if (uiState.mSrcIcon != null) {
            this.r2.set(f2, 180.0f, 24.0f + f2, 204.0f);
            canvas.drawBitmap(uiState.mSrcIcon, (Rect) null, this.r2, (Paint) null);
        }
        if (uiState.pressed == 110) {
            fade(canvas, 192.0f + f, 239.0f, 30.0f);
        }
        if (uiState.pressed == 112) {
            fade(canvas, 318.0f + f, 239.0f, 30.0f);
        }
        Icons.prev(canvas, this.p, f + 192.0f, 239.0f, 19.0f, TXT);
        Icons.next(canvas, this.p, f + 318.0f, 239.0f, 19.0f, TXT);
        Icons.stroke(this.p, -4866352, 1.8f);
        canvas.drawCircle(258.0f + f, 239.0f - 1.0f, 26.0f, this.p);
        this.p.setStyle(Paint.Style.FILL);
        if (uiState.pressed == 111) {
            fade(canvas, 258.0f + f, 239.0f - 1.0f, 26.0f);
        }
        if (uiState.mPlaying) {
            Icons.pause(canvas, this.p, f + 258.0f, 239.0f - 1.0f, 21.0f, TXT);
        } else {
            Icons.play(canvas, this.p, f + 260.0f, 239.0f - 1.0f, 21.0f, TXT);
        }
    }

    private void fade(Canvas canvas, float f, float f2, float f3) {
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(872415231);
        canvas.drawCircle(f, f2, f3, this.p);
    }

    private void drawStats(Canvas canvas, Geo geo, UiState uiState) {
        float f = geo.rightX;
        card(canvas, f, 296.0f, f + RIGHT_W, 547.0f, 22.0f);
        String[] strArr = {"Consumo promedio", "Distancia recorrida", "Temp. motor", "Voltaje batería"};
        for (int i = 0; i < 4; i++) {
            float f2 = 327.0f + (i * 61.6f);
            float f3 = f + 43.0f;
            switch (i) {
                case ObdUi.TAB_PANEL /* 0 */:
                    Icons.fuel(canvas, this.p, f3, f2, 34.0f, TXT3);
                    break;
                case ObdUi.TAB_SENSORS /* 1 */:
                    Icons.road(canvas, this.p, f3, f2, 34.0f, TXT3);
                    break;
                case ObdUi.TAB_FAULTS /* 2 */:
                    Icons.thermo(canvas, this.p, f3, f2, 34.0f, TXT3);
                    break;
                default:
                    Icons.carBattery(canvas, this.p, f3, f2, 34.0f, TXT3);
                    break;
            }
            float f4 = (RIGHT_W + f) - 17.0f;
            this.p.setTypeface(TF);
            this.p.setTextSize(19.0f);
            float measureText = this.p.measureText(uiState.statUnit[i]);
            this.p.setTextSize(25.0f);
            txtFit(canvas, strArr[i], f + 74.0f, f2 + 7.0f, ((((f4 - measureText) - 9.0f) - this.p.measureText(uiState.statVal[i])) - (74.0f + f)) - 10.0f, 18.0f, 14.0f, TXT3, TF, Paint.Align.LEFT);
            txt(canvas, uiState.statUnit[i], f4, f2 + 8.0f, 19.0f, TXT2, TF, Paint.Align.RIGHT);
            txt(canvas, uiState.statVal[i], (f4 - measureText) - 9.0f, f2 + 9.0f, 25.0f, TXT, TF, Paint.Align.RIGHT);
            if (i < 3) {
                this.p.setStyle(Paint.Style.STROKE);
                this.p.setStrokeWidth(1.2f);
                this.p.setColor(-14998997);
                float f5 = f2 + 30.8f;
                canvas.drawLine(f + 22.0f, f5, (RIGHT_W + f) - 22.0f, f5, this.p);
            }
        }
    }

    private void drawDrive(Canvas canvas, Geo geo, UiState uiState) {
        layoutDrive(geo);
        card(canvas, this.leftR.left, this.leftR.top, this.leftR.right, this.leftR.bottom, 24.0f);
        float f = geo.cx;
        spaced(canvas, "MITSUBISHI", f - 135.0f, 120.0f, 27.0f, 270.0f, -3551529, TF_BI);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(RED);
        this.r.set(f - 20.0f, 130.0f, 20.0f + f, 133.5f);
        canvas.drawRoundRect(this.r, 1.7f, 1.7f, this.p);
        float f2 = this.leftR.bottom - (geo.compact ? 20.0f : 30.0f);
        boolean z = uiState.pressed == 122;
        String valueOf = String.valueOf(Math.round(uiState.speed));
        txt(canvas, valueOf, 30.0f + this.leftR.left, f2, geo.compact ? 46.0f : 60.0f, z ? RED : TXT, TF_BI, Paint.Align.LEFT);
        txt(canvas, uiState.speedUnit, this.p.measureText(valueOf) + this.leftR.left + 30.0f + 10.0f, f2, 20.0f, TXT2, TF, Paint.Align.LEFT);
        float f3 = this.leftR.right - 28.0f;
        txt(canvas, uiState.wTemp, f3, f2 - (geo.compact ? 24.0f : 30.0f), geo.compact ? 26.0f : 32.0f, TXT, TF_M, Paint.Align.RIGHT);
        txtFit(canvas, uiState.wCity, f3, f2, 230.0f, 19.0f, 14.0f, TXT2, TF, Paint.Align.RIGHT);
        if (this.navOn) {
            drawNav(canvas, uiState);
        }
        drawMediaBox(canvas, geo, uiState);
    }

    private void drawNav(Canvas canvas, UiState uiState) {
        card(canvas, this.navR.left, this.navR.top, this.navR.right, this.navR.bottom, 24.0f);
        float f = this.navR.left;
        float f2 = this.navR.top;
        this.r.set(22.0f + f, 26.0f + f2, 22.0f + f + 112.0f, 26.0f + f2 + 112.0f);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(-15723237);
        canvas.drawRoundRect(this.r, 18.0f, 18.0f, this.p);
        if (uiState.navActive && uiState.navIcon != null) {
            canvas.drawBitmap(uiState.navIcon, (Rect) null, this.r, (Paint) null);
        } else {
            this.path.reset();
            float f3 = 78.0f + f;
            float f4 = 82.0f + f2;
            this.path.moveTo(f3, f4 - 40.0f);
            this.path.lineTo(34.0f + f3, f4 - 2.0f);
            this.path.lineTo(12.0f + f3, f4 - 2.0f);
            this.path.lineTo(12.0f + f3, 40.0f + f4);
            this.path.lineTo(f3 - 12.0f, 40.0f + f4);
            this.path.lineTo(f3 - 12.0f, f4 - 2.0f);
            this.path.lineTo(f3 - 34.0f, f4 - 2.0f);
            this.path.close();
            this.p.setColor(uiState.navActive ? TXT : -12958638);
            canvas.drawPath(this.path, this.p);
        }
        float f5 = f + 156.0f;
        float f6 = (this.navR.right - f5) - 24.0f;
        if (uiState.navActive) {
            txtFit(canvas, uiState.navTitle, f5, f2 + 68.0f, f6, 34.0f, 20.0f, TXT, TF_M, Paint.Align.LEFT);
            txtFit(canvas, uiState.navText, f5, f2 + 104.0f, f6, 24.0f, RIGHT_M, TXT3, TF, Paint.Align.LEFT);
            txtFit(canvas, uiState.navSub, f5, f2 + 134.0f, f6, 20.0f, 14.0f, -8418141, TF, Paint.Align.LEFT);
            txt(canvas, uiState.navApp, this.navR.right - 24.0f, f2 + 32.0f, 17.0f, -8406785, TF_M, Paint.Align.RIGHT);
        } else {
            txtFit(canvas, "Sin navegación activa", f5, f2 + 76.0f, f6, 30.0f, 20.0f, TXT, TF_M, Paint.Align.LEFT);
            txtFit(canvas, "Inicia una ruta en Google Maps o Waze y aparecerá aquí.", f5, f2 + 108.0f, f6, 19.0f, 14.0f, -8418141, TF, Paint.Align.LEFT);
        }
        float f7 = this.navR.bottom - 74.0f;
        float f8 = this.navR.bottom - 20.0f;
        float f9 = (this.navR.left + this.navR.right) / 2.0f;
        navButton(canvas, f + 22.0f, f7, f9 - 8.0f, f8, "Abrir mapa", uiState.pressed == 140, true);
        navButton(canvas, f9 + 8.0f, f7, this.navR.right - 22.0f, f8, "Pantalla dividida", uiState.pressed == 141, false);
    }

    private void navButton(Canvas canvas, float f, float f2, float f3, float f4, String str, boolean z, boolean z2) {
        int i;
        this.r.set(f, f2, f3, f4);
        this.p.setStyle(Paint.Style.FILL);
        Paint paint = this.p;
        if (z) {
            i = -14011843;
        } else {
            i = z2 ? -8778216 : -15723237;
        }
        paint.setColor(i);
        canvas.drawRoundRect(this.r, RIGHT_M, RIGHT_M, this.p);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.4f);
        this.p.setColor(z2 ? -2091478 : -14472653);
        canvas.drawRoundRect(this.r, RIGHT_M, RIGHT_M, this.p);
        txt(canvas, str, (f + f3) / 2.0f, ((f2 + f4) / 2.0f) + 7.0f, 20.0f, TXT, TF_M, Paint.Align.CENTER);
    }

    private void drawMediaBox(Canvas canvas, Geo geo, UiState uiState) {
        card(canvas, this.mediaR.left, this.mediaR.top, this.mediaR.right, this.mediaR.bottom, 24.0f);
        float f = this.mediaR.left + 18.0f;
        float f2 = this.mediaR.top + 18.0f;
        this.r.set(f, f2, this.artSize + f, this.artSize + f2);
        if (uiState.mArt != null) {
            canvas.drawBitmap(uiState.mArt, (Rect) null, this.r, (Paint) null);
        } else {
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(-15723237);
            canvas.drawRoundRect(this.r, 10.0f, 10.0f, this.p);
            Icons.musicNote(canvas, this.p, f + (this.artSize / 2.0f), f2 + (this.artSize / 2.0f), 0.42f * this.artSize, -12958638);
        }
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.2f);
        this.p.setColor(-14472653);
        canvas.drawRoundRect(this.r, 10.0f, 10.0f, this.p);
        float f3 = this.artSize + f + 22.0f;
        float f4 = (this.mediaR.right - f3) - 20.0f;
        txtFit(canvas, (uiState.mTitle == null || uiState.mTitle.length() == 0) ? "Sin reproducción" : uiState.mTitle, f3, f2 + (geo.compact ? 26.0f : 44.0f), f4, geo.compact ? 22.0f : 32.0f, 17.0f, TXT, TF_M, Paint.Align.LEFT);
        txtFit(canvas, uiState.mArtist == null ? "" : uiState.mArtist, f3, f2 + (geo.compact ? 50.0f : 78.0f), f4, geo.compact ? RIGHT_M : 22.0f, 13.0f, -8418141, TF, Paint.Align.LEFT);
        float ctlY = ctlY(geo.compact);
        float f5 = geo.compact ? 0.85f : 1.0f;
        if (uiState.pressed == 110) {
            fade(canvas, ctlX(0), ctlY, 30.0f * f5);
        }
        if (uiState.pressed == 112) {
            fade(canvas, ctlX(2), ctlY, 30.0f * f5);
        }
        Icons.prev(canvas, this.p, ctlX(0), ctlY, 19.0f * f5, TXT);
        Icons.next(canvas, this.p, ctlX(2), ctlY, 19.0f * f5, TXT);
        Icons.stroke(this.p, -4866352, 1.8f);
        canvas.drawCircle(ctlX(1), ctlY - 1.0f, 26.0f * f5, this.p);
        this.p.setStyle(Paint.Style.FILL);
        if (uiState.pressed == 111) {
            fade(canvas, ctlX(1), ctlY - 1.0f, 26.0f * f5);
        }
        if (!uiState.mPlaying) {
            Icons.play(canvas, this.p, 2.0f + ctlX(1), ctlY - 1.0f, 21.0f * f5, TXT);
        } else {
            Icons.pause(canvas, this.p, ctlX(1), ctlY - 1.0f, 21.0f * f5, TXT);
        }
    }

    private void drawDock(Canvas canvas, Geo geo, UiState uiState) {
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.2f);
        this.p.setColor(-15723237);
        canvas.drawLine(10.0f, 572.0f, geo.dw - 10.0f, 572.0f, this.p);
        int slots = slots(geo);
        int i = 0;
        while (i < slots) {
            float dockX = dockX(i, geo.dw, slots);
            boolean z = uiState.pressed == i;
            float f = z ? 0.94f : 1.0f;
            canvas.save();
            canvas.scale(f, f, dockX, 634.0f);
            this.r.set(dockX - 50.0f, 634.0f - 48.0f, 50.0f + dockX, 48.0f + 634.0f);
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(z ? -15788772 : -16249839);
            canvas.drawRoundRect(this.r, 22.0f, 22.0f, this.p);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(1.3f);
            this.p.setColor(-15328220);
            canvas.drawRoundRect(this.r, 22.0f, 22.0f, this.p);
            UiState.Item item = uiState.dock[i];
            if (item.icon != null) {
                this.r2.set(dockX - 44.0f, 634.0f - 44.0f, 44.0f + dockX, 634.0f + 44.0f);
                canvas.drawBitmap(item.icon, (Rect) null, this.r2, (Paint) null);
            } else {
                Icons.dockTile(canvas, this.p, item.kind, dockX, 634.0f, 88.0f, item.label);
            }
            canvas.restore();
            txt(canvas, fit(item.label, ((geo.dw - 228.0f) / (slots - 1)) - 8.0f, 19.0f, TF), dockX, 710.0f, 19.0f, -2498584, TF, Paint.Align.CENTER);
            i++;
        }
    }

    private void drawBottom(Canvas canvas, Geo geo, UiState uiState) {
        float f = geo.dw / 2.0f;
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.2f);
        this.p.setColor(-15723237);
        canvas.drawLine(10.0f, 722.0f, geo.dw - 10.0f, 722.0f, this.p);
        int i = 0;
        while (i < uiState.pages) {
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(i == uiState.page ? RED : -12959670);
            canvas.drawCircle(30.0f + (i * 25.0f), 745.0f, 5.5f, this.p);
            i++;
        }
        int i2 = 0;
        while (true) {
            int i3 = i2;
            if (i3 >= 2) {
                break;
            }
            float f2 = i3 == 0 ? -1.0f : 1.0f;
            float f3 = i3 == 0 ? 10.0f : geo.dw - 10.0f;
            float f4 = (245.0f * f2) + f;
            float f5 = (205.0f * f2) + f;
            this.path.reset();
            this.path.moveTo(f3, 758.0f);
            this.path.lineTo(f4, 758.0f);
            this.path.cubicTo(f4 - (22.0f * f2), 758.0f, (f2 * 22.0f) + f5, 773.0f, f5, 773.0f);
            this.path.lineTo(f + (58.0f * f2), 773.0f);
            this.p.setShader(null);
            this.p.setColor(-2091478);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(2.4f);
            this.p.setStrokeCap(Paint.Cap.BUTT);
            canvas.drawPath(this.path, this.p);
            i2 = i3 + 1;
        }
        int i4 = 0;
        while (true) {
            int i5 = i4;
            if (i5 >= 2) {
                break;
            }
            float f6 = i5 == 0 ? -1.0f : 1.0f;
            this.path.reset();
            this.path.moveTo((40.0f * f6) + f, 738.0f);
            this.path.lineTo((150.0f * f6) + f, 738.0f);
            this.path.lineTo((120.0f * f6) + f, 771.0f);
            this.path.lineTo((f6 * 40.0f) + f, 771.0f);
            this.path.close();
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(-16249839);
            canvas.drawPath(this.path, this.p);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(1.2f);
            this.p.setColor(-15064533);
            canvas.drawPath(this.path, this.p);
            i4 = i5 + 1;
        }
        boolean z = uiState.pressed == 130;
        if (z) {
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(870711314);
            canvas.drawCircle(f, 756.0f, 30.0f, this.p);
        }
        Icons.emblem(canvas, this.p, f, 757.0f, z ? 13.0f : 11.5f, z ? -54742 : -1703918);
    }
}
