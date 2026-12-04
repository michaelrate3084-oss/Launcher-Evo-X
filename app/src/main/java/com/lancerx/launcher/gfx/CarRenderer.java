package com.lancerx.launcher.gfx;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;

public final class CarRenderer {
    public static final float EXT_B = 8.0f;
    public static final float EXT_L = 14.0f;
    public static final float EXT_R = 14.0f;
    public static final float EXT_T = 0.0f;
    private static final float FRAME0_YAW = -35.0f;
    private static final float GROUND_SQUASH = 0.172f;
    public static final int N = 360;
    private static final float NEON_A = 282.0f;
    private static final float NEON_B = 104.0f;
    public static final float PIVOT_X = 380.0f;
    public static final float PIVOT_Y = 275.0f;
    private static final float RING_RX = 344.0f;
    private static final float RING_RY = 59.0f;
    public static final float SH = 360.0f;
    public static final float SW = 760.0f;
    private float cs;
    public volatile int draws;
    public volatile int missed;
    private float sn;
    private final Shader surfaceShader;
    private final Shader wallShader;
    public final Bitmap[] frames = new Bitmap[N];
    public final Bitmap[] head = new Bitmap[N];
    public final Bitmap[] tail = new Bitmap[N];
    public volatile int stride = 1;
    public volatile int neonRgb = 1986815;
    public volatile float neonLevel = EXT_T;
    public volatile boolean platform = true;
    public volatile boolean crossfade = true;
    private final Path neonPath = new Path();
    private final Paint bmp = new Paint(3);
    private final Paint p = new Paint(1);
    private final Paint glow = new Paint(3);
    private final RectF dst = new RectF(EXT_T, EXT_T, 760.0f, 360.0f);
    private final RectF rect = new RectF();

    public CarRenderer() {
        this.glow.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
        this.wallShader = new LinearGradient(20.0f, EXT_T, 740.0f, EXT_T, new int[]{-15855597, -13354686, -14868443, -13354686, -15855597}, new float[]{EXT_T, 0.25f, 0.5f, 0.75f, 1.0f}, Shader.TileMode.CLAMP);
        this.surfaceShader = new RadialGradient(EXT_T, EXT_T, 340.0f, new int[]{-14539220, -15263201, -15724011}, new float[]{EXT_T, 0.6f, 1.0f}, Shader.TileMode.CLAMP);
    }

    public static void tintInPlace(Bitmap bitmap, byte[] bArr, int i, float f) {
        float f2;
        float f3;
        float f4;
        if (i != 0) {
            float f5 = ((i >> 16) & 255) / 255.0f;
            float f6 = ((i >> 8) & 255) / 255.0f;
            float f7 = (i & 255) / 255.0f;
            int[] iArr = new int[256];
            int[] iArr2 = new int[256];
            int[] iArr3 = new int[256];
            int i2 = 0;
            while (true) {
                int i3 = i2;
                if (i3 >= 256) {
                    break;
                }
                float f8 = (i3 / 255.0f) / f;
                if (f8 <= 1.0f) {
                    f2 = f5 * f8;
                    f3 = f6 * f8;
                    f4 = f8 * f7;
                } else {
                    float pow = (float) Math.pow(Math.min(1.0f, (f8 - 1.0f) / ((1.0f / f) - 1.0f)), 1.3d);
                    f2 = f5 + ((1.0f - f5) * pow);
                    f3 = ((1.0f - f6) * pow) + f6;
                    f4 = (pow * (1.0f - f7)) + f7;
                }
                iArr[i3] = Math.min(255, Math.round(f2 * 255.0f));
                iArr2[i3] = Math.min(255, Math.round(f3 * 255.0f));
                iArr3[i3] = Math.min(255, Math.round(f4 * 255.0f));
                i2 = i3 + 1;
            }
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            int i4 = width * height;
            int[] iArr4 = new int[i4];
            bitmap.getPixels(iArr4, 0, width, 0, 0, width, height);
            for (int i5 = 0; i5 < i4; i5++) {
                int i6 = bArr[i5] & 255;
                if (i6 != 0) {
                    int i7 = iArr4[i5];
                    int i8 = (i7 >> 16) & 255;
                    int i9 = (i7 >> 8) & 255;
                    int i10 = i7 & 255;
                    int i11 = (((i8 * 77) + (i9 * 150)) + (i10 * 29)) >> 8;
                    int i12 = 255 - i6;
                    iArr4[i5] = (((i6 * iArr3[i11]) + (i10 * i12)) / 255) | (i7 & (-16777216)) | ((((i8 * i12) + (iArr[i11] * i6)) / 255) << 16) | ((((i9 * i12) + (iArr2[i11] * i6)) / 255) << 8);
                }
            }
            bitmap.setPixels(iArr4, 0, width, 0, 0, width, height);
        }
    }

    private int nearest(Bitmap[] bitmapArr, int i) {
        if (bitmapArr[i] == null) {
            int i2 = 1;
            while (true) {
                int i3 = i2;
                if (i3 <= 60) {
                    int i4 = (i + i3) % N;
                    int i5 = ((i - i3) + N) % N;
                    if (bitmapArr[i4] != null) {
                        return i4;
                    }
                    if (bitmapArr[i5] != null) {
                        return i5;
                    }
                    i2 = i3 + 1;
                } else {
                    return -1;
                }
            }
        } else {
            return i;
        }
    }

    public void draw(Canvas canvas, float f, float f2, float f3, float f4, float f5) {
        Bitmap bitmap;
        canvas.save();
        canvas.translate(f, f2);
        canvas.scale(f3, f3);
        if (this.platform) {
            drawPlatform(canvas, f5);
        }
        if (this.neonLevel > 0.01f) {
            drawNeon(canvas, f4);
        }
        int max = Math.max(1, this.stride);
        int i = N / max;
        float angleFrames = (f4 / 1.0f) / max;
        float floor = angleFrames - (((float) Math.floor(angleFrames / i)) * i);
        int i2 = ((int) floor) % i;
        float f6 = floor - ((int) floor);
        int i3 = i2 * max;
        int i4 = max * ((i2 + 1) % i);
        this.draws++;
        if (this.frames[i3] == null) {
            this.missed++;
        }
        if (!this.crossfade && f6 > 0.5f && this.frames[i4] != null) {
            f6 = EXT_T;
            i3 = i4;
        }
        int nearest = nearest(this.frames, i3);
        if (nearest >= 0 && (bitmap = this.frames[nearest]) != null) {
            this.bmp.setAlpha(255);
            canvas.drawBitmap(bitmap, (Rect) null, this.dst, this.bmp);
            Bitmap bitmap2 = (this.crossfade && f6 > 0.03f && nearest == i3) ? this.frames[i4] : null;
            if (bitmap2 != null) {
                this.bmp.setAlpha(Math.round(255.0f * f6));
                canvas.drawBitmap(bitmap2, (Rect) null, this.dst, this.bmp);
                this.bmp.setAlpha(255);
            }
        }
        if (f5 > 0.01f) {
            int i5 = f6 > 0.5f ? i4 : i3;
            drawLamps(canvas, this.head, i5, -3374, f5);
            drawLamps(canvas, this.tail, i5, -54754, f5 * 0.9f);
        }
        canvas.restore();
    }

    private void drawNeon(Canvas canvas, float f) {
        double radians = Math.toRadians(FRAME0_YAW - f);
        this.cs = (float) Math.cos(radians);
        this.sn = (float) Math.sin(radians);
        int i = this.neonRgb & 16777215;
        float min = Math.min(1.0f, this.neonLevel);
        this.glow.setStyle(Paint.Style.STROKE);
        this.glow.setStrokeJoin(Paint.Join.ROUND);
        this.glow.setStrokeCap(Paint.Cap.ROUND);
        float[][] fArr = {new float[]{-104.0f, -219.95999f, -104.0f, 219.95999f}, new float[]{NEON_B, -219.95999f, NEON_B, 219.95999f}, new float[]{-74.880005f, NEON_A, 74.880005f, NEON_A}, new float[]{-74.880005f, -282.0f, 74.880005f, -282.0f}};
        float[] fArr2 = {78.0f, 58.0f, 42.0f, 28.0f, 16.0f};
        int[] iArr = {12, 24, 44, 70, 105};
        for (int i2 = 0; i2 < fArr2.length; i2++) {
            this.glow.setStrokeWidth(fArr2[i2]);
            this.glow.setColor((-16777216) | i);
            this.glow.setAlpha(Math.round(iArr[i2] * min));
            for (float[] fArr3 : fArr) {
                this.neonPath.reset();
                moveTo(fArr3[0], fArr3[1]);
                lineTo(fArr3[2], fArr3[3]);
                canvas.drawPath(this.neonPath, this.glow);
            }
        }
        this.glow.setStyle(Paint.Style.FILL);
    }

    private void moveTo(float f, float f2) {
        this.neonPath.moveTo(380.0f + (this.cs * f) + (this.sn * f2), 279.0f + ((((-f) * this.sn) + (this.cs * f2)) * GROUND_SQUASH));
    }

    private void lineTo(float f, float f2) {
        this.neonPath.lineTo(380.0f + (this.cs * f) + (this.sn * f2), 279.0f + ((((-f) * this.sn) + (this.cs * f2)) * GROUND_SQUASH));
    }

    private static int blendWhite(int i, float f) {
        return ((((i >> 16) & 255) + ((int) ((255 - ((i >> 16) & 255)) * f))) << 16) | ((((i >> 8) & 255) + ((int) ((255 - ((i >> 8) & 255)) * f))) << 8) | ((i & 255) + ((int) ((255 - (i & 255)) * f)));
    }

    private void drawLamps(Canvas canvas, Bitmap[] bitmapArr, int i, int i2, float f) {
        Bitmap bitmap;
        int nearest = nearest(bitmapArr, i);
        if (nearest >= 0 && (bitmap = bitmapArr[nearest]) != null) {
            this.glow.setColor(i2);
            this.glow.setAlpha(Math.min(255, Math.round(255.0f * f)));
            canvas.drawBitmap(bitmap, (Rect) null, this.dst, this.glow);
        }
    }

    private void drawPlatform(Canvas canvas, float f) {
        this.p.setStyle(Paint.Style.FILL);
        this.p.setShader(this.wallShader);
        this.rect.set(380.0f - 358.0f, (275.0f - 63.0f) + 16.0f, 358.0f + 380.0f, 275.0f + 63.0f + 16.0f);
        canvas.drawOval(this.rect, this.p);
        this.p.setShader(null);
        this.p.setColor(-15394788);
        this.rect.set(380.0f - 354.0f, 275.0f - 63.0f, 380.0f + 354.0f, 275.0f + 63.0f);
        canvas.drawOval(this.rect, this.p);
        canvas.save();
        canvas.translate(380.0f, 275.0f - 4.0f);
        canvas.scale(1.0f, 0.18f);
        this.p.setShader(this.surfaceShader);
        canvas.drawCircle(EXT_T, EXT_T, 340.0f, this.p);
        this.p.setShader(null);
        canvas.restore();
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.6f);
        this.p.setColor(-11906981);
        this.rect.set(380.0f - 354.0f, 275.0f - 63.0f, 380.0f + 354.0f, 275.0f + 63.0f);
        canvas.drawOval(this.rect, this.p);
        float f2 = (0.35f * f) + 1.0f;
        this.rect.set(380.0f - RING_RX, 275.0f - RING_RY, 380.0f + RING_RX, 275.0f + RING_RY);
        this.p.setColor(-57811);
        this.p.setAlpha((int) (26.0f * f2));
        this.p.setStrokeWidth(15.0f);
        canvas.drawOval(this.rect, this.p);
        this.p.setColor(-57811);
        this.p.setAlpha((int) (52.0f * f2));
        this.p.setStrokeWidth(8.0f);
        canvas.drawOval(this.rect, this.p);
        this.p.setColor(-1701860);
        this.p.setAlpha(255);
        this.p.setStrokeWidth(2.6f);
        canvas.drawOval(this.rect, this.p);
        this.p.setStyle(Paint.Style.FILL);
    }
}
