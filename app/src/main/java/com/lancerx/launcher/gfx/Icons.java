package com.lancerx.launcher.gfx;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

public final class Icons {
    private static final RectF R = new RectF();
    private static final Path P = new Path();

    private Icons() {
    }

    public static void fill(Paint paint, int i) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(i);
    }

    public static void stroke(Paint paint, int i, float f) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(i);
        paint.setStrokeWidth(f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    private static void rr(Canvas canvas, Paint paint, float f, float f2, float f3, float f4, float f5) {
        R.set(f, f2, f3, f4);
        canvas.drawRoundRect(R, f5, f5, paint);
    }

    public static void home(Canvas canvas, Paint paint, float f, float f2, float f3, int i) {
        fill(paint, i);
        P.reset();
        P.moveTo(f, f2 - (0.52f * f3));
        P.lineTo((0.58f * f3) + f, f2 + CarRenderer.EXT_T);
        P.lineTo((f3 * 0.4f) + f, f2 + CarRenderer.EXT_T);
        P.lineTo((f3 * 0.4f) + f, (f3 * 0.5f) + f2);
        P.lineTo((f3 * 0.13f) + f, (f3 * 0.5f) + f2);
        P.lineTo((f3 * 0.13f) + f, (f3 * 0.17f) + f2);
        P.lineTo(f - (f3 * 0.13f), (f3 * 0.17f) + f2);
        P.lineTo(f - (f3 * 0.13f), (f3 * 0.5f) + f2);
        P.lineTo(f - (f3 * 0.4f), (f3 * 0.5f) + f2);
        P.lineTo(f - (f3 * 0.4f), f2 + CarRenderer.EXT_T);
        P.lineTo(f - (0.58f * f3), f2 + CarRenderer.EXT_T);
        P.close();
        canvas.drawPath(P, paint);
    }

    public static void bluetooth(Canvas canvas, Paint paint, float f, float f2, float f3, int i) {
        stroke(paint, i, 0.1f * f3);
        P.reset();
        P.moveTo(f - (f3 * 0.26f), f2 - (f3 * 0.22f));
        P.lineTo((f3 * 0.26f) + f, (f3 * 0.24f) + f2);
        P.lineTo(f, (f3 * 0.5f) + f2);
        P.lineTo(f, f2 - (f3 * 0.5f));
        P.lineTo((f3 * 0.26f) + f, f2 - (f3 * 0.24f));
        P.lineTo(f - (f3 * 0.26f), (f3 * 0.22f) + f2);
        canvas.drawPath(P, paint);
    }

    public static void wifi(Canvas canvas, Paint paint, float f, float f2, float f3, int i) {
        fill(paint, i);
        float f4 = (0.42f * f3) + f2;
        P.reset();
        R.set(f - (f3 * 0.62f), f4 - (f3 * 0.62f), (f3 * 0.62f) + f, (0.62f * f3) + f4);
        P.moveTo(f, f4);
        P.arcTo(R, -135.0f, 90.0f);
        P.close();
        canvas.drawPath(P, paint);
    }

    public static void signal(Canvas canvas, Paint paint, float f, float f2, float f3, int i) {
        fill(paint, i);
        P.reset();
        P.moveTo((f3 * 0.5f) + f, f2 - (f3 * 0.5f));
        P.lineTo((f3 * 0.5f) + f, (f3 * 0.5f) + f2);
        P.lineTo(f - (f3 * 0.5f), (f3 * 0.5f) + f2);
        P.close();
        canvas.drawPath(P, paint);
    }

    public static void battery(Canvas canvas, Paint paint, float f, float f2, float f3, int i, int i2) {
        fill(paint, i);
        rr(canvas, paint, f - (f3 * 0.22f), f2 - (f3 * 0.52f), f + (f3 * 0.22f), f2 + (f3 * 0.52f), f3 * 0.07f);
        rr(canvas, paint, f - (f3 * 0.09f), f2 - (0.6f * f3), f + (f3 * 0.09f), f2 - (0.5f * f3), f3 * 0.03f);
    }

    public static void fuel(Canvas canvas, Paint paint, float f, float f2, float f3, int i) {
        stroke(paint, i, 0.075f * f3);
        rr(canvas, paint, f - (0.36f * f3), f2 - (0.5f * f3), f + (0.1f * f3), f2 + (0.42f * f3), f3 * 0.06f);
        canvas.drawLine(f - (0.46f * f3), f2 + (0.46f * f3), f + (0.2f * f3), f2 + (0.46f * f3), paint);
        canvas.drawLine(f - (0.3f * f3), f2 - (0.3f * f3), f + (0.04f * f3), f2 - (0.3f * f3), paint);
        P.reset();
        P.moveTo((0.1f * f3) + f, f2 - (0.3f * f3));
        P.lineTo((0.3f * f3) + f, f2 - (0.16f * f3));
        P.lineTo((0.3f * f3) + f, (0.26f * f3) + f2);
        P.quadTo((0.3f * f3) + f, (0.4f * f3) + f2, (0.42f * f3) + f, (0.4f * f3) + f2);
        P.lineTo((0.46f * f3) + f, (0.2f * f3) + f2);
        P.lineTo((0.46f * f3) + f, f2 - (0.18f * f3));
        canvas.drawPath(P, paint);
    }

    public static void road(Canvas canvas, Paint paint, float f, float f2, float f3, int i) {
        stroke(paint, i, 0.075f * f3);
        canvas.drawLine(f - (0.3f * f3), f2 - (0.5f * f3), f - (0.52f * f3), f2 + (0.5f * f3), paint);
        canvas.drawLine(f + (0.3f * f3), f2 - (0.5f * f3), f + (0.52f * f3), f2 + (0.5f * f3), paint);
        canvas.drawLine(f, f2 - (0.48f * f3), f, f2 - (0.28f * f3), paint);
        canvas.drawLine(f, f2 - (0.1f * f3), f, f2 + (0.1f * f3), paint);
        canvas.drawLine(f, f2 + (0.28f * f3), f, f2 + (0.48f * f3), paint);
    }

    public static void thermo(Canvas canvas, Paint paint, float f, float f2, float f3, int i) {
        stroke(paint, i, 0.075f * f3);
        canvas.drawCircle(f - (0.06f * f3), (0.3f * f3) + f2, 0.19f * f3, paint);
        canvas.drawLine(f - (0.06f * f3), f2 - (0.44f * f3), f - (0.06f * f3), f2 + (0.12f * f3), paint);
        R.set(f - (0.17f * f3), f2 - (0.52f * f3), (0.05f * f3) + f, f2 - (0.3f * f3));
        canvas.drawArc(R, 180.0f, 180.0f, false, paint);
        canvas.drawLine(f - (0.17f * f3), f2 - (0.41f * f3), f - (0.17f * f3), f2 + (0.12f * f3), paint);
        canvas.drawLine(f + (0.05f * f3), f2 - (0.41f * f3), f + (0.05f * f3), f2 + (0.12f * f3), paint);
        fill(paint, i);
        canvas.drawCircle(f - (0.06f * f3), (0.3f * f3) + f2, 0.1f * f3, paint);
        stroke(paint, i, 0.05f * f3);
        canvas.drawLine(f + (0.22f * f3), f2 - (0.4f * f3), f + (0.34f * f3), f2 - (0.4f * f3), paint);
        canvas.drawLine(f + (0.22f * f3), f2 - (0.22f * f3), f + (0.34f * f3), f2 - (0.22f * f3), paint);
        canvas.drawLine(f + (0.22f * f3), f2 - (0.04f * f3), f + (0.34f * f3), f2 - (0.04f * f3), paint);
    }

    public static void carBattery(Canvas canvas, Paint paint, float f, float f2, float f3, int i) {
        stroke(paint, i, 0.075f * f3);
        rr(canvas, paint, f - (0.5f * f3), f2 - (0.26f * f3), f + (0.5f * f3), f2 + (0.4f * f3), f3 * 0.07f);
        canvas.drawLine(f - (0.34f * f3), f2 - (0.34f * f3), f - (0.18f * f3), f2 - (0.34f * f3), paint);
        canvas.drawLine(f + (0.18f * f3), f2 - (0.34f * f3), f + (0.34f * f3), f2 - (0.34f * f3), paint);
        canvas.drawLine(f - (0.08f * f3), f2 + (0.07f * f3), f + (0.14f * f3), f2 + (0.07f * f3), paint);
        canvas.drawLine(f + (0.03f * f3), f2 - (0.04f * f3), f + (0.03f * f3), f2 + (0.18f * f3), paint);
    }

    public static void prev(Canvas canvas, Paint paint, float f, float f2, float f3, int i) {
        fill(paint, i);
        canvas.drawRect(f - (f3 * 0.5f), f2 - (f3 * 0.5f), f - (0.32f * f3), f2 + (f3 * 0.5f), paint);
        P.reset();
        P.moveTo((f3 * 0.5f) + f, f2 - (f3 * 0.5f));
        P.lineTo(f - (0.26f * f3), f2);
        P.lineTo((f3 * 0.5f) + f, (f3 * 0.5f) + f2);
        P.close();
        canvas.drawPath(P, paint);
    }

    public static void next(Canvas canvas, Paint paint, float f, float f2, float f3, int i) {
        fill(paint, i);
        canvas.drawRect(f + (0.32f * f3), f2 - (f3 * 0.5f), f + (f3 * 0.5f), f2 + (f3 * 0.5f), paint);
        P.reset();
        P.moveTo(f - (f3 * 0.5f), f2 - (f3 * 0.5f));
        P.lineTo((0.26f * f3) + f, f2);
        P.lineTo(f - (f3 * 0.5f), (f3 * 0.5f) + f2);
        P.close();
        canvas.drawPath(P, paint);
    }

    public static void pause(Canvas canvas, Paint paint, float f, float f2, float f3, int i) {
        fill(paint, i);
        rr(canvas, paint, f - (0.36f * f3), f2 - (0.5f * f3), f - (0.1f * f3), f2 + (0.5f * f3), f3 * 0.05f);
        rr(canvas, paint, f + (0.1f * f3), f2 - (0.5f * f3), f + (0.36f * f3), f2 + (0.5f * f3), f3 * 0.05f);
    }

    public static void play(Canvas canvas, Paint paint, float f, float f2, float f3, int i) {
        fill(paint, i);
        P.reset();
        P.moveTo(f - (f3 * 0.3f), f2 - (f3 * 0.52f));
        P.lineTo((0.5f * f3) + f, f2);
        P.lineTo(f - (f3 * 0.3f), (f3 * 0.52f) + f2);
        P.close();
        canvas.drawPath(P, paint);
    }

    public static void spotifyLogo(Canvas canvas, Paint paint, float f, float f2, float f3, int i) {
        fill(paint, -14756000);
        canvas.drawCircle(f, f2, f3, paint);
        stroke(paint, i, 0.17f * f3);
        for (int i2 = 0; i2 < 3; i2++) {
            float f4 = (0.62f - (i2 * 0.12f)) * f3;
            float f5 = (f2 - (f3 * 0.3f)) + (i2 * f3 * 0.3f);
            R.set(f - f4, f5 - (f4 * 0.55f), f + f4, (f4 * 0.55f) + f5);
            canvas.drawArc(R, 215.0f, 110.0f, false, paint);
        }
    }

    public static void musicNote(Canvas canvas, Paint paint, float f, float f2, float f3, int i) {
        fill(paint, i);
        canvas.drawCircle(f - (0.18f * f3), (0.3f * f3) + f2, f3 * 0.17f, paint);
        canvas.drawCircle((0.28f * f3) + f, (f3 * 0.2f) + f2, f3 * 0.17f, paint);
        canvas.drawRect(f - (f3 * 0.04f), f2 - (f3 * 0.42f), f + (0.02f * f3), f2 + (0.3f * f3), paint);
        canvas.drawRect(f + (f3 * 0.42f), f2 - (0.52f * f3), f + (f3 * 0.48f), f2 + (f3 * 0.2f), paint);
        P.reset();
        P.moveTo(f - (f3 * 0.04f), f2 - (f3 * 0.42f));
        P.lineTo((f3 * 0.48f) + f, f2 - (0.52f * f3));
        P.lineTo((f3 * 0.48f) + f, f2 - (0.34f * f3));
        P.lineTo(f - (f3 * 0.04f), f2 - (0.24f * f3));
        P.close();
        canvas.drawPath(P, paint);
    }

    public static void weather(Canvas canvas, Paint paint, float f, float f2, float f3, int i, int i2) {
        switch (i) {
            case ObdUi.TAB_PANEL /* 0 */:
                sun(canvas, paint, f, f2, f3);
                break;
            case ObdUi.TAB_SENSORS /* 1 */:
                sun(canvas, paint, f - (0.16f * f3), f2 - (0.16f * f3), 0.72f * f3);
                cloud(canvas, paint, f + (0.08f * f3), f2 + (0.12f * f3), f3 * 0.8f, -2564376);
                break;
            case ObdUi.TAB_FAULTS /* 2 */:
            case ObdUi.TAB_CHARTS /* 3 */:
            case ObdUi.TAB_LOG /* 4 */:
            case ObdUi.TAB_CONFIG /* 5 */:
            default:
                cloud(canvas, paint, f, f2 - (0.1f * f3), f3 * 0.92f, i == 4 ? -7432024 : -2564376);
                if (i == 3 || i == 4) {
                    stroke(paint, -11688961, 0.07f * f3);
                    int i3 = 0;
                    while (true) {
                        int i4 = i3;
                        if (i4 < 3) {
                            float f4 = (i4 * f3 * 0.22f) + (f - (0.22f * f3));
                            canvas.drawLine(f4, f2 + (0.24f * f3), f4 - (0.07f * f3), f2 + (0.44f * f3), paint);
                            i3 = i4 + 1;
                        }
                    }
                }
                if (i == 4) {
                    fill(paint, -11725);
                    P.reset();
                    P.moveTo((0.04f * f3) + f, (0.12f * f3) + f2);
                    P.lineTo(f - (0.1f * f3), (0.34f * f3) + f2);
                    P.lineTo(f, (0.34f * f3) + f2);
                    P.lineTo(f - (0.06f * f3), (0.54f * f3) + f2);
                    P.lineTo((0.14f * f3) + f, (0.28f * f3) + f2);
                    P.lineTo((0.04f * f3) + f, (0.28f * f3) + f2);
                    P.close();
                    canvas.drawPath(P, paint);
                }
                if (i == 5) {
                    fill(paint, -1);
                    for (int i5 = 0; i5 < 3; i5++) {
                        canvas.drawCircle((f - (0.22f * f3)) + (i5 * f3 * 0.22f), (0.34f * f3) + f2 + ((i5 % 2) * f3 * 0.06f), 0.05f * f3, paint);
                    }
                    break;
                }
                break;
            case 6:
                stroke(paint, -4800564, 0.08f * f3);
                int i6 = 0;
                while (true) {
                    int i7 = i6;
                    if (i7 >= 4) {
                        break;
                    } else {
                        float f5 = (f2 - (0.3f * f3)) + (i7 * f3 * 0.2f);
                        canvas.drawLine(((i7 % 2) * f3 * 0.08f) + (f - (0.42f * f3)), f5, ((0.42f * f3) + f) - ((((i7 + 1) % 2) * f3) * 0.08f), f5, paint);
                        i6 = i7 + 1;
                    }
                }
            case HomeRenderer.DOCK_SLOTS /* 7 */:
                moon(canvas, paint, f, f2, f3, i2);
                break;
        }
    }

    public static void sun(Canvas canvas, Paint paint, float f, float f2, float f3) {
        fill(paint, -15360);
        canvas.drawCircle(f, f2, 0.24f * f3, paint);
        stroke(paint, -15360, 0.05f * f3);
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 < 8) {
                double d = (i2 * 3.141592653589793d) / 4.0d;
                float cos = (float) Math.cos(d);
                float sin = (float) Math.sin(d);
                float f4 = f3 * 0.36f;
                float f5 = (i2 % 2 == 0 ? 0.5f : 0.44f) * f3;
                canvas.drawLine((cos * f4) + f, (f4 * sin) + f2, (cos * f5) + f, f2 + (f5 * sin), paint);
                i = i2 + 1;
            } else {
                return;
            }
        }
    }

    public static void moon(Canvas canvas, Paint paint, float f, float f2, float f3, int i) {
        fill(paint, -1512203);
        canvas.drawCircle(f, f2, 0.34f * f3, paint);
        fill(paint, i);
        canvas.drawCircle((0.16f * f3) + f, f2 - (0.1f * f3), 0.3f * f3, paint);
    }

    public static void cloud(Canvas canvas, Paint paint, float f, float f2, float f3, int i) {
        fill(paint, i);
        canvas.drawCircle(f - (f3 * 0.2f), (f3 * 0.06f) + f2, f3 * 0.2f, paint);
        canvas.drawCircle((f3 * 0.02f) + f, f2 - (0.1f * f3), f3 * 0.26f, paint);
        canvas.drawCircle((0.24f * f3) + f, (f3 * 0.06f) + f2, f3 * 0.2f, paint);
        rr(canvas, paint, f - (0.4f * f3), f2 + (f3 * 0.02f), f + (0.44f * f3), f2 + (f3 * 0.26f), f3 * 0.12f);
    }

    public static void dockTile(Canvas canvas, Paint paint, int i, float f, float f2, float f3, String str) {
        float f4 = f - (f3 / 2.0f);
        float f5 = f2 - (f3 / 2.0f);
        float f6 = f + (f3 / 2.0f);
        float f7 = f2 + (f3 / 2.0f);
        float f8 = f3 * 0.22f;
        switch (i) {
            case ObdUi.TAB_PANEL /* 0 */:
                fill(paint, -1052172);
                rr(canvas, paint, f4, f5, f6, f7, f8);
                fill(paint, -13326253);
                canvas.drawCircle(f - (0.02f * f3), (0.2f * f3) + f2, 0.05f * f3, paint);
                P.reset();
                P.moveTo(f, (0.36f * f3) + f2);
                P.cubicTo(f - (0.3f * f3), (0.02f * f3) + f2, f - (0.26f * f3), f2 - (0.34f * f3), f, f2 - (0.34f * f3));
                P.cubicTo((0.26f * f3) + f, f2 - (0.34f * f3), (0.3f * f3) + f, (0.02f * f3) + f2, f, f2 + (0.36f * f3));
                P.close();
                fill(paint, -1424587);
                canvas.drawPath(P, paint);
                fill(paint, -279548);
                R.set(f - (0.25f * f3), f2 - (0.3f * f3), (0.25f * f3) + f, (0.2f * f3) + f2);
                canvas.drawArc(R, -20.0f, 48.0f, true, paint);
                fill(paint, -12417548);
                canvas.drawArc(R, 150.0f, 50.0f, true, paint);
                fill(paint, -1052172);
                canvas.drawCircle(f, f2 - (0.1f * f3), 0.085f * f3, paint);
                break;
            case ObdUi.TAB_SENSORS /* 1 */:
                fill(paint, -15460323);
                rr(canvas, paint, f4, f5, f6, f7, f8);
                spotifyLogo(canvas, paint, f, f2, f3 * 0.36f, -15460323);
                break;
            case ObdUi.TAB_FAULTS /* 2 */:
                fill(paint, -1118482);
                rr(canvas, paint, f4, f5, f6, f7, f8);
                fill(paint, -1703936);
                rr(canvas, paint, f - (0.33f * f3), f2 - (0.22f * f3), f + (0.33f * f3), f2 + (0.22f * f3), f3 * 0.1f);
                fill(paint, -1);
                P.reset();
                P.moveTo(f - (0.07f * f3), f2 - (0.11f * f3));
                P.lineTo((0.13f * f3) + f, f2);
                P.lineTo(f - (0.07f * f3), (0.11f * f3) + f2);
                P.close();
                canvas.drawPath(P, paint);
                break;
            case ObdUi.TAB_CHARTS /* 3 */:
                paint.setStyle(Paint.Style.FILL);
                paint.setShader(new LinearGradient(CarRenderer.EXT_T, f5, CarRenderer.EXT_T, f7, -12594598, -15296209, Shader.TileMode.CLAMP));
                rr(canvas, paint, f4, f5, f6, f7, f8);
                paint.setShader(null);
                stroke(paint, -1, 0.13f * f3);
                R.set(((0.1f * f3) + f) - (0.3f * f3), (f2 - (0.12f * f3)) - (0.3f * f3), (0.1f * f3) + f + (0.3f * f3), (f2 - (0.12f * f3)) + (0.3f * f3));
                canvas.drawArc(R, 96.0f, 80.0f, false, paint);
                fill(paint, -1);
                canvas.drawCircle(((0.1f * f3) + f) - (0.03f * f3), (f2 - (0.12f * f3)) + (0.3f * f3), 0.085f * f3, paint);
                canvas.drawCircle(((0.1f * f3) + f) - (0.3f * f3), (f2 - (0.12f * f3)) + (0.02f * f3), 0.085f * f3, paint);
                break;
            case ObdUi.TAB_LOG /* 4 */:
                darkTile(canvas, paint, f4, f5, f6, f7, f8);
                fill(paint, -4603700);
                int i2 = 0;
                while (true) {
                    int i3 = i2;
                    if (i3 >= 3) {
                        break;
                    } else {
                        for (int i4 = 0; i4 < 3; i4++) {
                            canvas.drawCircle(((i4 - 1) * f3 * 0.2f) + f, ((i3 - 1) * f3 * 0.2f) + f2, 0.048f * f3, paint);
                        }
                        i2 = i3 + 1;
                    }
                }
            case ObdUi.TAB_CONFIG /* 5 */:
                darkTile(canvas, paint, f4, f5, f6, f7, f8);
                fill(paint, -4866872);
                rr(canvas, paint, f - (0.3f * f3), f2 - (0.16f * f3), f + (0.3f * f3), f2 + (0.24f * f3), f3 * 0.06f);
                rr(canvas, paint, f - (0.12f * f3), f2 - (0.25f * f3), f + (0.12f * f3), f2 - (0.12f * f3), f3 * 0.03f);
                fill(paint, -15065306);
                canvas.drawCircle(f, (0.04f * f3) + f2, 0.15f * f3, paint);
                fill(paint, -4866872);
                canvas.drawCircle(f, (0.04f * f3) + f2, 0.095f * f3, paint);
                fill(paint, -15065306);
                canvas.drawCircle(f, (0.04f * f3) + f2, 0.05f * f3, paint);
                break;
            case 6:
                darkTile(canvas, paint, f4, f5, f6, f7, f8);
                fill(paint, -6643024);
                canvas.drawCircle(f, f2, 0.21f * f3, paint);
                int i5 = 0;
                while (true) {
                    int i6 = i5;
                    if (i6 < 8) {
                        canvas.save();
                        canvas.rotate(i6 * 45.0f, f, f2);
                        rr(canvas, paint, f - (0.055f * f3), f2 - (0.3f * f3), f + (0.055f * f3), f2 - (0.16f * f3), f3 * 0.02f);
                        canvas.restore();
                        i5 = i6 + 1;
                    } else {
                        fill(paint, -15065306);
                        canvas.drawCircle(f, f2, 0.09f * f3, paint);
                        break;
                    }
                }
            case HomeRenderer.DOCK_SLOTS /* 7 */:
                fill(paint, -14501648);
                rr(canvas, paint, f4, f5, f6, f7, f8);
                fill(paint, -1);
                canvas.drawCircle(f, f2 - (0.03f * f3), 0.27f * f3, paint);
                P.reset();
                P.moveTo(f - (0.2f * f3), (0.16f * f3) + f2);
                P.lineTo(f - (0.3f * f3), (0.34f * f3) + f2);
                P.lineTo(f - (0.08f * f3), (0.26f * f3) + f2);
                P.close();
                canvas.drawPath(P, paint);
                fill(paint, -13946048);
                canvas.drawCircle(f - (0.09f * f3), f2 - (0.08f * f3), 0.035f * f3, paint);
                canvas.drawCircle((0.09f * f3) + f, f2 - (0.08f * f3), 0.035f * f3, paint);
                canvas.drawCircle(f - (0.13f * f3), (0.24f * f3) + f2, 0.055f * f3, paint);
                canvas.drawCircle((0.13f * f3) + f, (0.24f * f3) + f2, 0.055f * f3, paint);
                stroke(paint, -13946048, 0.03f * f3);
                R.set(f - (0.11f * f3), f2 - (0.06f * f3), (0.11f * f3) + f, (0.1f * f3) + f2);
                canvas.drawArc(R, 20.0f, 140.0f, false, paint);
                break;
            default:
                darkTile(canvas, paint, f4, f5, f6, f7, f8);
                fill(paint, -6643024);
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTextSize(0.42f * f3);
                canvas.drawText((str == null || str.length() == 0) ? "?" : str.substring(0, 1).toUpperCase(), f, (0.15f * f3) + f2, paint);
                paint.setTextAlign(Paint.Align.LEFT);
                break;
        }
    }

    private static void darkTile(Canvas canvas, Paint paint, float f, float f2, float f3, float f4, float f5) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(-15591651);
        rr(canvas, paint, f, f2, f3, f4, f5);
        stroke(paint, -14670290, 1.5f);
        rr(canvas, paint, f, f2, f3, f4, f5);
    }

    public static void emblem(Canvas canvas, Paint paint, float f, float f2, float f3, int i) {
        fill(paint, i);
        int i2 = 0;
        while (true) {
            int i3 = i2;
            if (i3 < 3) {
                double radians = Math.toRadians(i3 * 120.0d);
                float[] fArr = {CarRenderer.EXT_T, (-0.5f) * f3, CarRenderer.EXT_T, 0.5f * f3};
                float[] fArr2 = {CarRenderer.EXT_T, (-0.866f) * f3, (-1.732f) * f3, (-0.866f) * f3};
                P.reset();
                for (int i4 = 0; i4 < 4; i4++) {
                    float cos = (float) ((fArr[i4] * Math.cos(radians)) - (fArr2[i4] * Math.sin(radians)));
                    float sin = (float) ((fArr[i4] * Math.sin(radians)) + (fArr2[i4] * Math.cos(radians)));
                    if (i4 == 0) {
                        P.moveTo(cos + f, sin + f2);
                    } else {
                        P.lineTo(cos + f, sin + f2);
                    }
                }
                P.close();
                canvas.drawPath(P, paint);
                i2 = i3 + 1;
            } else {
                return;
            }
        }
    }
}
