package com.lancerx.launcher.gfx;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import com.lancerx.launcher.ObdData;
import com.lancerx.launcher.ObdDtc;
import com.lancerx.launcher.ObdPids;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public final class ObdRenderer {
    private static final int BG = -16513269;
    private static final float BOTTOM = 706.0f;
    private static final int CARD = -16184046;
    public static final float DH = 780.0f;
    public static final int HIT_CHIP = 1000;
    public static final int HIT_CLEAR = 111;
    public static final int HIT_FREEZE = 112;
    public static final int HIT_HOME = 100;
    public static final int HIT_LOG = 113;
    public static final int HIT_NONE = -1;
    public static final int HIT_PAGE_NEXT = 121;
    public static final int HIT_PAGE_PREV = 120;
    public static final int HIT_READ = 110;
    public static final int HIT_RECONNECT = 114;
    public static final int HIT_SETTINGS = 115;
    public static final int HIT_WIN = 122;
    private static final int LINE = -14999255;
    private static final int RED = -56284;
    private static final float TOP = 66.0f;
    private static final int TXT = -854535;
    private static final int TXT2 = -7431506;
    private static final int TXT3 = -5655354;
    private boolean connectedNow;
    public float contentH;
    private float dw;
    private int hn;
    private float ox;
    private float oy;
    private float sc;
    public float scrollB;
    public float scrollL;
    public float scrollR;
    public float scrollT;
    public boolean scrollable;
    private static final String[] TAB_NAMES = {"Inicio", "Sensores", "Códigos DTC", "Gráficas", "Registro", "Configuración"};
    private static final Typeface TF = Typeface.create("sans-serif", 0);
    private static final Typeface TF_M = Typeface.create("sans-serif-medium", 0);
    private static final Typeface TF_B = Typeface.create("sans-serif", 1);
    private static final Typeface TF_BI = Typeface.create("sans-serif", 3);
    private static final Typeface MONO = Typeface.create("monospace", 0);
    private static final int[] T_PID = {12, 13, 5, 15, 11, 16, 47, 66, 17, 14, 6, 7};
    private static final String[] T_LBL = {"RPM", "VELOCIDAD", "TEMP. REFRIGERANTE", "TEMP. AIRE ADM.", "MAP (ADMISIÓN)", "FLUJO DE AIRE (MAF)", "COMBUSTIBLE", "VOLTAJE BATERÍA", "POS. ACELERADOR", "AVANCE ENCENDIDO", "STFT (CORTO PLAZO)", "LTFT (LARGO PLAZO)"};
    private static final int C_RED = -50390;
    private static final int C_BLUE = -12805121;
    private static final int C_PURPLE = -6660865;
    private static final int C_GREEN = -12791206;
    private static final int C_ORANGE = -21986;
    private static final int C_CYAN = -14759716;
    private static final int[] T_COL = {C_RED, C_BLUE, C_RED, C_BLUE, C_PURPLE, C_GREEN, C_ORANGE, C_GREEN, C_ORANGE, C_PURPLE, C_BLUE, C_CYAN};
    private static final int[] SERIES_COL = {C_RED, C_BLUE, C_ORANGE, C_GREEN, C_PURPLE, C_CYAN};
    private final Paint p = new Paint(1);
    private final RectF r = new RectF();
    private final Path path = new Path();
    private final float[] hl = new float[160];
    private final float[] ht = new float[160];
    private final float[] hr = new float[160];
    private final float[] hb = new float[160];
    private final int[] hid = new int[160];

    private void geo(int i, int i2) {
        this.dw = Math.max(1180.0f, Math.min(1900.0f, (i * 780.0f) / i2));
        this.sc = Math.min(i / this.dw, i2 / 780.0f);
        this.ox = (i - (this.dw * this.sc)) / 2.0f;
        this.oy = (i2 - (this.sc * 780.0f)) / 2.0f;
    }

    private void hit(float f, float f2, float f3, float f4, int i) {
        if (this.hn < this.hid.length) {
            this.hl[this.hn] = f;
            this.ht[this.hn] = f2;
            this.hr[this.hn] = f3;
            this.hb[this.hn] = f4;
            this.hid[this.hn] = i;
            this.hn++;
        }
    }

    public int hit(int i, int i2, float f, float f2) {
        geo(i, i2);
        float f3 = (f - this.ox) / this.sc;
        float f4 = (f2 - this.oy) / this.sc;
        for (int i3 = this.hn - 1; i3 >= 0; i3--) {
            if (f3 >= this.hl[i3] && f3 <= this.hr[i3] && f4 >= this.ht[i3] && f4 <= this.hb[i3]) {
                return this.hid[i3];
            }
        }
        return -1;
    }

    public boolean inScroll(int i, int i2, float f, float f2) {
        geo(i, i2);
        float f3 = (f - this.ox) / this.sc;
        float f4 = (f2 - this.oy) / this.sc;
        return this.scrollable && f3 >= this.scrollL && f3 <= this.scrollR && f4 >= this.scrollT && f4 <= this.scrollB;
    }

    public float designPerPx(int i, int i2) {
        geo(i, i2);
        return 1.0f / this.sc;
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

    private float tw(String str, float f, Typeface typeface) {
        this.p.setTypeface(typeface);
        this.p.setTextSize(f);
        return this.p.measureText(str);
    }

    private String fit(String str, float f, float f2, Typeface typeface) {
        if (tw(str, f2, typeface) > f) {
            int length = str.length();
            while (length > 1 && tw(str.substring(0, length) + "…", f2, typeface) > f) {
                length--;
            }
            return str.substring(0, length) + "…";
        }
        return str;
    }

    private List<String> wrap(String str, float f, float f2, Typeface typeface) {
        StringBuilder sb;
        ArrayList arrayList = new ArrayList();
        for (String str2 : str.split("\n")) {
            String[] split = str2.split(" ");
            StringBuilder sb2 = new StringBuilder();
            int length = split.length;
            int i = 0;
            StringBuilder sb3 = sb2;
            while (i < length) {
                String str3 = split[i];
                String str4 = sb3.length() == 0 ? str3 : ((Object) sb3) + " " + str3;
                if (tw(str4, f2, typeface) <= f || sb3.length() <= 0) {
                    sb = new StringBuilder(str4);
                } else {
                    arrayList.add(sb3.toString());
                    sb = new StringBuilder(str3);
                }
                i++;
                sb3 = sb;
            }
            arrayList.add(sb3.toString());
        }
        return arrayList;
    }

    private void card(Canvas canvas, float f, float f2, float f3, float f4, float f5) {
        this.r.set(f, f2, f3, f4);
        this.p.setShader(null);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(CARD);
        canvas.drawRoundRect(this.r, f5, f5, this.p);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.4f);
        this.p.setColor(LINE);
        canvas.drawRoundRect(this.r, f5, f5, this.p);
        this.p.setStyle(Paint.Style.FILL);
    }

    private void button(Canvas canvas, float f, float f2, float f3, float f4, String str, int i, boolean z, boolean z2, ObdUi obdUi) {
        int i2;
        int i3;
        this.r.set(f, f2, f3, f4);
        boolean z3 = obdUi.pressed == i;
        this.p.setShader(null);
        this.p.setStyle(Paint.Style.FILL);
        Paint paint = this.p;
        if (z) {
            i2 = z2 ? z3 ? -3139560 : -5041121 : z3 ? -15196118 : -15722979;
        } else {
            i2 = -15986667;
        }
        paint.setColor(i2);
        canvas.drawRoundRect(this.r, 14.0f, 14.0f, this.p);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.6f);
        Paint paint2 = this.p;
        if (z) {
            i3 = z2 ? -46518 : -14011843;
        } else {
            i3 = -15328221;
        }
        paint2.setColor(i3);
        canvas.drawRoundRect(this.r, 14.0f, 14.0f, this.p);
        txt(canvas, str, (f + f3) / 2.0f, ((f2 + f4) / 2.0f) + 7.0f, 20.0f, z ? TXT : -11116432, TF_M, Paint.Align.CENTER);
        if (z) {
            hit(f, f2, f3, f4, i);
        }
    }

    private void arc(Canvas canvas, float f, float f2, float f3, float f4, float f5, float f6, int i) {
        this.r.set(f - f3, f2 - f3, f + f3, f2 + f3);
        this.p.setShader(null);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeCap(Paint.Cap.BUTT);
        this.p.setStrokeWidth(f6);
        this.p.setColor(i);
        canvas.drawArc(this.r, f4, f5, false, this.p);
        this.p.setStyle(Paint.Style.FILL);
    }

    private float frac(int i, float f, float f2, float f3) {
        return (Float.isNaN(f) || f3 <= f2) ? CarRenderer.EXT_T : Math.max(CarRenderer.EXT_T, Math.min(1.0f, (f - f2) / (f3 - f2)));
    }

    private float valueOf(int i) {
        float f = ObdData.v[i];
        return (Float.isNaN(f) && i == 66) ? ObdData.adapterV : f;
    }

    public void draw(Canvas canvas, int i, int i2, ObdUi obdUi) {
        geo(i, i2);
        this.hn = 0;
        this.scrollable = false;
        this.connectedNow = ObdData.connected;
        canvas.drawColor(BG);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setShader(new RadialGradient(i / 2.0f, i2 * 0.45f, Math.max(i, i2) * 0.65f, new int[]{-15855080, -16315889, BG}, new float[]{CarRenderer.EXT_T, 0.6f, 1.0f}, Shader.TileMode.CLAMP));
        canvas.drawRect(CarRenderer.EXT_T, CarRenderer.EXT_T, i, i2, this.p);
        this.p.setShader(null);
        canvas.save();
        canvas.translate(this.ox, this.oy);
        canvas.scale(this.sc, this.sc);
        switch (obdUi.tab) {
            case ObdUi.TAB_SENSORS /* 1 */:
                drawSensors(canvas, obdUi);
                break;
            case ObdUi.TAB_FAULTS /* 2 */:
                drawFaults(canvas, obdUi);
                break;
            case ObdUi.TAB_CHARTS /* 3 */:
                drawCharts(canvas, obdUi);
                break;
            case ObdUi.TAB_LOG /* 4 */:
                drawLog(canvas, obdUi);
                break;
            case ObdUi.TAB_CONFIG /* 5 */:
                drawConfig(canvas, obdUi);
                break;
            default:
                drawPanel(canvas, obdUi);
                break;
        }
        if (!this.connectedNow && obdUi.tab <= 2) {
            drawDisconnected(canvas, obdUi);
        }
        drawHeader(canvas, obdUi);
        drawTabs(canvas, obdUi);
        canvas.restore();
    }

    private void drawHeader(Canvas canvas, ObdUi obdUi) {
        String str;
        int i;
        this.r.set(10.0f, 6.0f, this.dw - 10.0f, 58.0f);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(-16249839);
        canvas.drawRoundRect(this.r, 16.0f, 16.0f, this.p);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.3f);
        this.p.setColor(-15459807);
        canvas.drawRoundRect(this.r, 16.0f, 16.0f, this.p);
        Icons.emblem(canvas, this.p, 44.0f, 36.0f, 9.0f, -1703918);
        txt(canvas, "MITSUBISHI", 78.0f, 28.0f, 15.0f, -3551529, TF_BI, Paint.Align.LEFT);
        txt(canvas, "OBD-II", 78.0f, 46.0f, 14.0f, TXT2, TF_M, Paint.Align.LEFT);
        boolean z = ObdData.connected && ObdData.scanned;
        long j = (obdUi.nowMs <= 0 || ObdData.lastDataAt <= 0) ? 0L : obdUi.nowMs - ObdData.lastDataAt;
        boolean z2 = z && j < 4000;
        float f = this.dw / 2.0f;
        if (z2) {
            str = "En vivo";
        } else {
            str = z ? "Sin datos nuevos (hace " + (j / 1000) + " s)" : ObdData.connected ? "Buscando el auto…" : "Desconectado";
        }
        float tw = tw(str, 22.0f, TF_M);
        this.p.setStyle(Paint.Style.FILL);
        Paint paint = this.p;
        if (z2) {
            i = -13706405;
        } else {
            i = ObdData.connected ? -20448 : -46518;
        }
        paint.setColor(i);
        canvas.drawCircle((f - (tw / 2.0f)) - 10.0f, 32.0f, (z2 && (obdUi.nowMs / 500) % 2 == 0) ? 7.0f : 5.5f, this.p);
        txt(canvas, str, f + 4.0f, 40.0f, 22.0f, TXT, TF_M, Paint.Align.CENTER);
        if (z) {
            txt(canvas, ObdData.protocol + " · " + ObdData.supportedNumericCount() + " sensores · " + ObdData.pollsPerSec + " lecturas/s", f, 54.0f, 11.0f, TXT2, TF, Paint.Align.CENTER);
        }
        txt(canvas, obdUi.time, this.dw - 250.0f, 42.0f, 28.0f, TXT, TF, Paint.Align.RIGHT);
        if (obdUi.outTemp.length() > 0) {
            txt(canvas, obdUi.outTemp, this.dw - 160.0f, 41.0f, 22.0f, TXT3, TF, Paint.Align.RIGHT);
        }
        Icons.home(canvas, this.p, this.dw - 48.0f, 33.0f, 26.0f, obdUi.pressed == 100 ? RED : -1446413);
        hit(this.dw - 90.0f, 6.0f, this.dw - 10.0f, 58.0f, 100);
    }

    private void drawTabs(Canvas canvas, ObdUi obdUi) {
        int i;
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(-16315889);
        canvas.drawRect(CarRenderer.EXT_T, 712.0f, this.dw, 780.0f, this.p);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.2f);
        this.p.setColor(-15328220);
        canvas.drawLine(CarRenderer.EXT_T, 712.0f, this.dw, 712.0f, this.p);
        float f = this.dw / 6.0f;
        int i2 = 0;
        while (true) {
            int i3 = i2;
            if (i3 < 6) {
                boolean z = obdUi.tab == i3;
                boolean z2 = obdUi.pressed == i3;
                float f2 = (i3 * f) + (f / 2.0f);
                if (z) {
                    i = RED;
                } else {
                    i = z2 ? -1 : -4800564;
                }
                if (z) {
                    this.p.setShader(new LinearGradient(CarRenderer.EXT_T, 712.0f, CarRenderer.EXT_T, 780.0f, 1442784292, 16720932, Shader.TileMode.CLAMP));
                    this.p.setStyle(Paint.Style.FILL);
                    canvas.drawRect(f * i3, 712.0f, f * (i3 + 1), 780.0f, this.p);
                    this.p.setShader(null);
                    this.p.setColor(RED);
                    canvas.drawRect(14.0f + (i3 * f), 712.0f, ((i3 + 1) * f) - 14.0f, 715.0f, this.p);
                }
                tabIcon(canvas, i3, f2, 738.0f, 26.0f, i);
                txt(canvas, TAB_NAMES[i3], f2, 772.0f, 17.0f, i, z ? TF_M : TF, Paint.Align.CENTER);
                hit(f * i3, 712.0f, f * (i3 + 1), 780.0f, i3);
                i2 = i3 + 1;
            } else {
                return;
            }
        }
    }

    private void tabIcon(Canvas canvas, int i, float f, float f2, float f3, int i2) {
        Icons.stroke(this.p, i2, 2.4f);
        switch (i) {
            case ObdUi.TAB_PANEL /* 0 */:
                Icons.home(canvas, this.p, f, f2, f3, i2);
                break;
            case ObdUi.TAB_SENSORS /* 1 */:
                this.path.reset();
                this.path.moveTo(f - (0.55f * f3), (0.05f * f3) + f2);
                this.path.lineTo(f - (0.25f * f3), (0.05f * f3) + f2);
                this.path.lineTo(f - (0.1f * f3), f2 - (0.4f * f3));
                this.path.lineTo((0.12f * f3) + f, (0.4f * f3) + f2);
                this.path.lineTo((0.25f * f3) + f, (0.05f * f3) + f2);
                this.path.lineTo((0.55f * f3) + f, (0.05f * f3) + f2);
                canvas.drawPath(this.path, this.p);
                canvas.drawCircle(f, f2, 0.58f * f3, this.p);
                break;
            case ObdUi.TAB_FAULTS /* 2 */:
                this.path.reset();
                this.path.moveTo(f, f2 - (0.5f * f3));
                this.path.lineTo((0.55f * f3) + f, (0.45f * f3) + f2);
                this.path.lineTo(f - (0.55f * f3), (0.45f * f3) + f2);
                this.path.close();
                canvas.drawPath(this.path, this.p);
                canvas.drawLine(f, f2 - (0.12f * f3), f, f2 + (0.18f * f3), this.p);
                this.p.setStyle(Paint.Style.FILL);
                canvas.drawCircle(f, (0.32f * f3) + f2, 1.8f, this.p);
                break;
            case ObdUi.TAB_CHARTS /* 3 */:
                this.p.setStyle(Paint.Style.FILL);
                canvas.drawRect(f - (0.5f * f3), f2 + (0.05f * f3), f - (0.28f * f3), f2 + (0.5f * f3), this.p);
                canvas.drawRect(f - (0.12f * f3), f2 - (0.2f * f3), f + (0.1f * f3), f2 + (0.5f * f3), this.p);
                canvas.drawRect(f + (0.26f * f3), f2 - (0.5f * f3), f + (0.48f * f3), f2 + (0.5f * f3), this.p);
                break;
            case ObdUi.TAB_LOG /* 4 */:
                this.r.set(f - (0.38f * f3), f2 - (0.5f * f3), (0.38f * f3) + f, (0.5f * f3) + f2);
                canvas.drawRoundRect(this.r, 3.0f, 3.0f, this.p);
                canvas.drawLine(f - (0.2f * f3), f2 - (0.15f * f3), f + (0.2f * f3), f2 - (0.15f * f3), this.p);
                canvas.drawLine(f - (0.2f * f3), f2 + (0.08f * f3), f + (0.2f * f3), f2 + (0.08f * f3), this.p);
                canvas.drawLine(f - (0.2f * f3), f2 + (0.3f * f3), f + (0.05f * f3), f2 + (0.3f * f3), this.p);
                break;
            default:
                canvas.drawCircle(f, f2, 0.22f * f3, this.p);
                int i3 = 0;
                while (true) {
                    int i4 = i3;
                    if (i4 < 8) {
                        double d = (i4 * 3.141592653589793d) / 4.0d;
                        canvas.drawLine(f + (((float) Math.cos(d)) * f3 * 0.34f), f2 + (((float) Math.sin(d)) * f3 * 0.34f), f + (((float) Math.cos(d)) * f3 * 0.5f), f2 + (((float) Math.sin(d)) * f3 * 0.5f), this.p);
                        i3 = i4 + 1;
                    } else {
                        canvas.drawCircle(f, f2, 0.4f * f3, this.p);
                        break;
                    }
                }
        }
        this.p.setStyle(Paint.Style.FILL);
    }

    private void drawDisconnected(Canvas canvas, ObdUi obdUi) {
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(-872151285);
        canvas.drawRect(CarRenderer.EXT_T, TOP, this.dw, 712.0f, this.p);
        float f = this.dw / 2.0f;
        card(canvas, f - 330.0f, 360.0f - 110.0f, f + 330.0f, 360.0f + 130.0f, 22.0f);
        txt(canvas, ObdData.connected ? "Buscando el auto…" : "OBD desconectado", f, 360.0f - 55.0f, 34.0f, TXT, TF_M, Paint.Align.CENTER);
        List<String> wrap = wrap(obdUi.statusText.length() == 0 ? "Activa el adaptador en Ajustes → Datos → OBD-II y pon la llave en contacto." : obdUi.statusText, 600.0f, 18.0f, TF);
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 >= Math.min(3, wrap.size())) {
                button(canvas, f - 300.0f, 360.0f + 62.0f, f - 10.0f, 360.0f + 112.0f, "Reconectar", HIT_RECONNECT, true, true, obdUi);
                button(canvas, f + 10.0f, 360.0f + 62.0f, f + 300.0f, 360.0f + 112.0f, "Ajustes OBD", HIT_SETTINGS, true, false, obdUi);
                return;
            } else {
                txt(canvas, wrap.get(i2), f, (360.0f - 15.0f) + (i2 * 24.0f), 18.0f, TXT2, TF, Paint.Align.CENTER);
                i = i2 + 1;
            }
        }
    }

    private void drawPanel(Canvas canvas, ObdUi obdUi) {
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 >= 12) {
                break;
            }
            int i3 = i2 % 6;
            int i4 = i3 / 2;
            float f = i2 / 6 == 0 ? 98.0f + ((i3 % 2) * 164.0f) : ((this.dw - 14.0f) - 84.0f) - ((1 - (i3 % 2)) * 164.0f);
            float f2 = 150.0f + (i4 * 164.0f);
            int i5 = T_PID[i2];
            ObdPids.Def def = ObdPids.get(i5);
            boolean z = ObdData.supported[i5] || (i5 == 66 && !Float.isNaN(ObdData.adapterV));
            float valueOf = valueOf(i5);
            float f3 = def.min;
            float f4 = def.max;
            gauge(canvas, f, f2, 76.0f, T_LBL[i2], z ? ObdPids.format(i5, valueOf) : "N/D", def.unit, z ? frac(i5, valueOf, f3, f4) : CarRenderer.EXT_T, T_COL[i2], fmtLimit(f3), fmtLimit(f4), z && !Float.isNaN(valueOf) && ((obdUi.nowMs > 0L ? 1 : (obdUi.nowMs == 0L ? 0 : -1)) <= 0 || ((i5 == 66 && (ObdData.at[i5] > 0L ? 1 : (ObdData.at[i5] == 0L ? 0 : -1)) == 0) || ((obdUi.nowMs - ObdData.at[i5]) > 6000L ? 1 : ((obdUi.nowMs - ObdData.at[i5]) == 6000L ? 0 : -1)) < 0)));
            i = i2 + 1;
        }
        tach(canvas, this.dw / 2.0f, 316.0f, Math.min(214.0f, ((this.dw - (2.0f * ((14.0f + (2.0f * 164.0f)) + 8.0f))) / 2.0f) - 6.0f), obdUi);
        float f5 = ((this.dw - 28.0f) - (3.0f * 10.0f)) / 4.0f;
        int i6 = 0;
        while (true) {
            int i7 = i6;
            if (i7 >= 4) {
                miniChart(canvas, 14.0f, 564.0f, f5, 704.0f - 564.0f, "TEMPERATURAS", new int[]{5, 15, 60, 92}, new int[]{C_RED, C_BLUE, C_ORANGE, C_GREEN}, new String[]{"Refrig.", "Admisión", "Catal.", "Aceite"});
                miniChart(canvas, 14.0f + f5 + 10.0f, 564.0f, f5, 704.0f - 564.0f, "PRESIÓN Y VACÍO", new int[]{11, 10, 51}, new int[]{C_PURPLE, C_CYAN, C_ORANGE}, new String[]{"MAP", "Comb.", "Baro"});
                o2Panel(canvas, 14.0f + (2.0f * (f5 + 10.0f)), 564.0f, f5, 704.0f - 564.0f);
                fuelPanel(canvas, 14.0f + (3.0f * (f5 + 10.0f)), 564.0f, f5, 704.0f - 564.0f, obdUi);
                return;
            }
            float f6 = 14.0f + (i7 * (f5 + 10.0f));
            card(canvas, f6, 564.0f, f6 + f5, 704.0f, 14.0f);
            i6 = i7 + 1;
        }
    }

    private String fmtLimit(float f) {
        return Math.abs(f) >= 1000.0f ? Math.round(f / 1000.0f) + "k" : ((float) Math.round(f)) == f ? Integer.toString(Math.round(f)) : String.format(Locale.US, "%.1f", Float.valueOf(f));
    }

    private void gauge(Canvas canvas, float f, float f2, float f3, String str, String str2, String str3, float f4, int i, String str4, String str5, boolean z) {
        int i2;
        this.p.setStyle(Paint.Style.FILL);
        this.p.setShader(new RadialGradient(f, f2, f3 + 6.0f, new int[]{-15986666, -16250096, 527120}, new float[]{CarRenderer.EXT_T, 0.85f, 1.0f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(f, f2, 6.0f + f3, this.p);
        this.p.setShader(null);
        Icons.stroke(this.p, -15459807, 2.0f);
        canvas.drawCircle(f, f2, 2.0f + f3, this.p);
        float f5 = f3 - 9.0f;
        arc(canvas, f, f2, f5, 135.0f, 270.0f, 9.0f, -14867926);
        if (z && f4 > 0.004f) {
            arc(canvas, f, f2, f5, 135.0f, 270.0f * f4, 9.0f + 9.0f, (16777215 & i) | 570425344);
            arc(canvas, f, f2, f5, 135.0f, 270.0f * f4, 9.0f + 4.0f, (16777215 & i) | 1140850688);
            arc(canvas, f, f2, f5, 135.0f, 270.0f * f4, 9.0f, i);
        }
        txt(canvas, str, f, f2 - (0.38f * f3), str.length() > 16 ? 11.5f : 13.0f, z ? TXT : TXT2, TF, Paint.Align.CENTER);
        if (str2.length() > 5) {
            i2 = 26;
        } else {
            i2 = str2.length() > 3 ? 32 : 40;
        }
        txt(canvas, str2, f, f2 + (0.2f * f3), i2, z ? TXT : -11116432, TF_M, Paint.Align.CENTER);
        txt(canvas, str3, f, f2 + (0.45f * f3), 14.0f, TXT2, TF, Paint.Align.CENTER);
        txt(canvas, str4, f - (0.62f * f3), f2 + (0.8f * f3), 12.0f, TXT2, TF, Paint.Align.CENTER);
        txt(canvas, str5, f + (0.62f * f3), f2 + (0.8f * f3), 12.0f, TXT2, TF, Paint.Align.CENTER);
    }

    private void tach(Canvas canvas, float f, float f2, float f3, ObdUi obdUi) {
        float f4;
        float f5 = ObdData.v[12];
        boolean z = !Float.isNaN(f5);
        float f6 = !z ? 0.0f : f5;
        float f7 = ObdData.v[13];
        if (Float.isNaN(f7)) {
            f4 = Float.isNaN(obdUi.speedFallback) ? CarRenderer.EXT_T : obdUi.speedFallback;
        } else {
            f4 = f7;
        }
        this.p.setStyle(Paint.Style.FILL);
        this.p.setShader(new RadialGradient(f, f2, f3 + 14.0f, new int[]{-15723493, -16184303, 592913}, new float[]{CarRenderer.EXT_T, 0.88f, 1.0f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(f, f2, 14.0f + f3, this.p);
        this.p.setShader(null);
        Icons.stroke(this.p, -14999254, 3.0f);
        canvas.drawCircle(f, f2, 4.0f + f3, this.p);
        arc(canvas, f, f2, f3 - 12.0f, 336.6667f, 53.333332f, 14.0f, -3139560);
        arc(canvas, f, f2, f3 - 12.0f, 150.0f, 186.66667f, 3.0f, -12959154);
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 > 18) {
                break;
            }
            float radians = (float) Math.toRadians(150.0f + ((240.0f * i2) / 18.0f));
            boolean z2 = i2 % 2 == 0;
            float f8 = f3 - (z2 ? 34.0f : 26.0f);
            float f9 = f3 - 18.0f;
            Icons.stroke(this.p, i2 >= 14 ? -42422 : -1446413, z2 ? 3.0f : 1.6f);
            canvas.drawLine(f + (((float) Math.cos(radians)) * f8), f2 + (((float) Math.sin(radians)) * f8), f + (((float) Math.cos(radians)) * f9), f2 + (((float) Math.sin(radians)) * f9), this.p);
            if (z2) {
                txt(canvas, Integer.toString(i2 / 2), f + (((float) Math.cos(radians)) * (f3 - 58.0f)), (((float) Math.sin(radians)) * (f3 - 58.0f)) + f2 + 10.0f, 28.0f, i2 >= 14 ? -38310 : TXT, TF_M, Paint.Align.CENTER);
            }
            i = i2 + 1;
        }
        txt(canvas, "x1000 RPM", f, f2 - (0.36f * f3), 17.0f, TXT2, TF, Paint.Align.CENTER);
        if (z && f6 < 1.0f && f4 < 1.0f) {
            txt(canvas, "MOTOR APAGADO", f, f2 - (0.22f * f3), 15.0f, -20448, TF_M, Paint.Align.CENTER);
        }
        float max = Math.max(CarRenderer.EXT_T, Math.min(1.0f, f6 / 9000.0f));
        if (z && max > 0.004f) {
            arc(canvas, f, f2, f3 + CarRenderer.EXT_T, 150.0f, 240.0f * max, 5.0f, f6 >= 7000.0f ? -53200 : -38342);
        }
        float radians2 = (float) Math.toRadians(150.0f + (240.0f * max));
        Icons.stroke(this.p, C_RED, 5.0f);
        canvas.drawLine((((float) Math.cos(radians2)) * f3 * 0.12f) + f, (((float) Math.sin(radians2)) * f3 * 0.12f) + f2, (((float) Math.cos(radians2)) * (f3 - 30.0f)) + f, f2 + (((float) Math.sin(radians2)) * (f3 - 30.0f)), this.p);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(-15328477);
        canvas.drawCircle(f, f2, 0.15f * f3, this.p);
        this.p.setColor(C_RED);
        canvas.drawCircle(f, f2, 6.0f, this.p);
        txt(canvas, Integer.toString(Math.round(f4)), f, f2 + (0.58f * f3), 76.0f, TXT, TF_BI, Paint.Align.CENTER);
        txt(canvas, "km/h", f, (0.58f * f3) + f2 + 26.0f, 19.0f, TXT2, TF, Paint.Align.CENTER);
        boolean z3 = ObdData.milOn;
        float f10 = f2 + (0.18f * f3);
        engineIcon(canvas, f - 44.0f, f10, 22.0f, z3 ? -20448 : -12959154);
        txt(canvas, ObdData.dtcCount < 0 ? "DTC --" : "DTC " + ObdData.dtcCount, f - 20.0f, f10 + 7.0f, 19.0f, z3 ? -20448 : TXT2, TF_M, Paint.Align.LEFT);
    }

    private void engineIcon(Canvas canvas, float f, float f2, float f3, int i) {
        Icons.stroke(this.p, i, 2.4f);
        this.r.set(f - (0.45f * f3), f2 - (f3 * 0.32f), (0.35f * f3) + f, (0.38f * f3) + f2);
        canvas.drawRoundRect(this.r, 4.0f, 4.0f, this.p);
        canvas.drawLine(f - (f3 * 0.2f), f2 - (f3 * 0.32f), f - (f3 * 0.2f), f2 - (f3 * 0.55f), this.p);
        canvas.drawLine(f + (f3 * 0.1f), f2 - (f3 * 0.32f), f + (f3 * 0.1f), f2 - (f3 * 0.55f), this.p);
        canvas.drawLine(f - (0.45f * f3), f2, f - (0.62f * f3), f2, this.p);
        canvas.drawLine(f + (0.35f * f3), f2, f + (f3 * 0.55f), f2, this.p);
        canvas.drawLine(f + (f3 * 0.55f), f2 - (f3 * 0.15f), f + (f3 * 0.55f), f2 + (f3 * 0.15f), this.p);
        this.p.setStyle(Paint.Style.FILL);
    }

    private void miniChart(Canvas canvas, float f, float f2, float f3, float f4, String str, int[] iArr, int[] iArr2, String[] strArr) {
        txt(canvas, str, f + 14.0f, f2 + 24.0f, 14.0f, TXT3, TF_M, Paint.Align.LEFT);
        float f5 = f + 12.0f;
        float f6 = f2 + 38.0f;
        float f7 = f3 * 0.5f;
        float f8 = f4 - 52.0f;
        grid(canvas, f5, f6, f7, f8);
        float f9 = f + (0.58f * f3);
        float f10 = f2 + 50.0f;
        for (int i = 0; i < iArr.length; i++) {
            ObdPids.Def def = ObdPids.get(iArr[i]);
            if (ObdData.supported[iArr[i]]) {
                float f11 = def.min;
                float f12 = def.max;
                if (iArr[i] == 60) {
                    f11 = CarRenderer.EXT_T;
                    f12 = 900.0f;
                }
                line(canvas, ObdData.series(iArr[i], 60), f5, f6, f7, f8, f11, f12, iArr2[i], 2.0f);
                this.p.setStyle(Paint.Style.FILL);
                this.p.setColor(iArr2[i]);
                canvas.drawRect(f9, f10 - 9.0f, f9 + 9.0f, f10, this.p);
                txt(canvas, strArr[i], f9 + 15.0f, f10, 13.0f, TXT3, TF, Paint.Align.LEFT);
                txt(canvas, ObdPids.format(iArr[i], ObdData.v[iArr[i]]), (f + f3) - 12.0f, f10, 14.0f, TXT, TF_M, Paint.Align.RIGHT);
                f10 += 24.0f;
            }
        }
    }

    private void grid(Canvas canvas, float f, float f2, float f3, float f4) {
        Icons.stroke(this.p, -15525600, 1.0f);
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 > 3) {
                this.p.setStyle(Paint.Style.FILL);
                return;
            } else {
                canvas.drawLine(f, f2 + ((i2 * f4) / 3.0f), f + f3, f2 + ((i2 * f4) / 3.0f), this.p);
                i = i2 + 1;
            }
        }
    }

    private void line(Canvas canvas, float[] fArr, float f, float f2, float f3, float f4, float f5, float f6, int i, float f7) {
        if (fArr != null && fArr.length >= 2 && f6 > f5) {
            Icons.stroke(this.p, i, f7);
            this.p.setStrokeJoin(Paint.Join.ROUND);
            this.path.reset();
            boolean z = false;
            for (int i2 = 0; i2 < fArr.length; i2++) {
                if (Float.isNaN(fArr[i2])) {
                    z = false;
                } else {
                    float length = ((i2 * f3) / (fArr.length - 1.0f)) + f;
                    float max = (f2 + f4) - (Math.max(CarRenderer.EXT_T, Math.min(1.0f, (fArr[i2] - f5) / (f6 - f5))) * f4);
                    if (z) {
                        this.path.lineTo(length, max);
                    } else {
                        this.path.moveTo(length, max);
                        z = true;
                    }
                }
            }
            canvas.drawPath(this.path, this.p);
            this.p.setStyle(Paint.Style.FILL);
        }
    }

    private void o2Panel(Canvas canvas, float f, float f2, float f3, float f4) {
        txt(canvas, "SENSORES DE OXÍGENO", f + 14.0f, f2 + 22.0f, 14.0f, TXT3, TF_M, Paint.Align.LEFT);
        int[][] iArr = {new int[]{36, 20}, new int[]{37, 21}};
        String[] strArr = {"B1S1", "B1S2"};
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 < 2) {
                int i3 = ObdData.supported[iArr[i2][0]] ? iArr[i2][0] : iArr[i2][1];
                float f5 = f + ((0.27f + (0.46f * i2)) * f3);
                float f6 = f2 + 78.0f;
                boolean z = ObdData.supported[i3];
                ObdPids.Def def = ObdPids.get(i3);
                float f7 = ObdData.v[i3];
                boolean z2 = i3 >= 36;
                arc(canvas, f5, f6, 34.0f, 135.0f, 270.0f, 5.0f, -14867926);
                if (z && !Float.isNaN(f7)) {
                    arc(canvas, f5, f6, 34.0f, 135.0f, 270.0f * frac(i3, f7, def.min, def.max), 5.0f, i2 == 0 ? C_GREEN : C_BLUE);
                }
                txt(canvas, strArr[i2], f5, f6 - 8.0f, 11.0f, TXT2, TF, Paint.Align.CENTER);
                txt(canvas, z ? ObdPids.format(i3, f7) : "N/D", f5, f6 + 10.0f, 17.0f, z ? TXT : -11116432, TF_M, Paint.Align.CENTER);
                txt(canvas, z2 ? "λ" : "V", f5, f6 + 25.0f, 11.0f, TXT2, TF, Paint.Align.CENTER);
                if (z) {
                    line(canvas, ObdData.series(i3, 40), f5 - 28.0f, f6 + 34.0f, 56.0f, 18.0f, def.min, def.max, i2 == 0 ? C_GREEN : C_BLUE, 1.6f);
                }
                i = i2 + 1;
            } else {
                return;
            }
        }
    }

    private void fuelPanel(Canvas canvas, float f, float f2, float f3, float f4, ObdUi obdUi) {
        String str;
        String str2;
        txt(canvas, "CONSUMO DE COMBUSTIBLE", f + 14.0f, f2 + 22.0f, 14.0f, TXT3, TF_M, Paint.Align.LEFT);
        float f5 = ObdData.v[13];
        if (Float.isNaN(f5)) {
            f5 = obdUi.speedFallback;
        }
        float fuelLph = fuelLph();
        if (Float.isNaN(fuelLph)) {
            str = "L/100km";
            str2 = "--";
        } else if (Float.isNaN(f5) || f5 <= 3.0f) {
            str = "L/h";
            str2 = String.format(Locale.US, "%.1f", Float.valueOf(fuelLph));
        } else {
            str = "L/100km";
            str2 = String.format(Locale.US, "%.1f", Float.valueOf((fuelLph / f5) * 100.0f));
        }
        float[] series = ObdData.series(16, 120);
        float f6 = f + 16.0f;
        float f7 = (f2 + f4) - 14.0f;
        float f8 = f4 - 52.0f;
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 >= 12) {
                break;
            }
            float f9 = Float.NaN;
            if (series != null) {
                int i3 = 119 - ((11 - i2) * 10);
                f9 = i3 >= 0 ? series[i3] : Float.NaN;
            }
            float max = Float.isNaN(f9) ? 0.04f : Math.max(0.05f, Math.min(1.0f, f9 / 60.0f));
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(i2 == 11 ? C_GREEN : -14710216);
            canvas.drawRect((i2 * 11.0f) + f6, f7 - (max * f8), 7.0f + (i2 * 11.0f) + f6, f7, this.p);
            i = i2 + 1;
        }
        float f10 = (f + f3) - 14.0f;
        txt(canvas, "Instantáneo", f10 - 100.0f, f2 + 44.0f, 12.0f, TXT2, TF, Paint.Align.RIGHT);
        txt(canvas, str2, f10 - 56.0f, f2 + 72.0f, 28.0f, TXT, TF_M, Paint.Align.RIGHT);
        txt(canvas, str, f10, f2 + 72.0f, 12.0f, TXT2, TF, Paint.Align.RIGHT);
        txt(canvas, "Promedio", f10 - 100.0f, f2 + 88.0f, 12.0f, TXT2, TF, Paint.Align.RIGHT);
        txt(canvas, Float.isNaN(obdUi.avgL100) ? "--" : String.format(Locale.US, "%.1f", Float.valueOf(obdUi.avgL100)), f10 - 56.0f, f2 + 100.0f, 20.0f, TXT3, TF_M, Paint.Align.RIGHT);
    }

    public static float fuelLph() {
        if (!Float.isNaN(ObdData.v[94])) {
            return ObdData.v[94];
        }
        float f = ObdData.v[16];
        if (Float.isNaN(f)) {
            return Float.NaN;
        }
        return (f / 10951.5f) * 3600.0f;
    }

    private void drawSensors(Canvas canvas, ObdUi obdUi) {
        ArrayList arrayList = new ArrayList();
        for (ObdPids.Def def : ObdPids.LIST) {
            if (ObdData.supported[def.pid]) {
                arrayList.add(Integer.valueOf(def.pid));
            }
        }
        float f = ((this.dw - 28.0f) - ((3.0f - 1.0f) * 10.0f)) / 3.0f;
        String[][] strArr = {new String[]{"Norma OBD", ObdData.txt[28]}, new String[]{"Tipo de combustible", ObdData.txt[81]}, new String[]{"Sistema de combustible", ObdData.txt[3]}, new String[]{"Protocolo", ObdData.protocol}, new String[]{"VIN", ObdData.vin}, new String[]{"Adaptador", ObdData.adapter}};
        float size = 38.0f + (2 * (62.0f + 10.0f)) + 34.0f + (((arrayList.size() + 2) / 3) * (62.0f + 10.0f)) + 10.0f;
        this.scrollL = CarRenderer.EXT_T;
        this.scrollT = TOP;
        this.scrollR = this.dw;
        this.scrollB = 710.0f;
        this.scrollable = true;
        this.contentH = size;
        float max = Math.max(CarRenderer.EXT_T, size - 640.0f);
        obdUi.scroll[1] = Math.max(CarRenderer.EXT_T, Math.min(max, obdUi.scroll[1]));
        canvas.save();
        canvas.clipRect(CarRenderer.EXT_T, TOP, this.dw, 710.0f);
        float f2 = TOP - obdUi.scroll[1];
        txt(canvas, "INFORMACIÓN DEL AUTO", 18.0f, f2 + 28.0f, 16.0f, RED, TF_B, Paint.Align.LEFT);
        float f3 = f2 + 38.0f;
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 >= strArr.length) {
                break;
            }
            float f4 = 14.0f + ((i2 % 3) * (f + 10.0f));
            float f5 = f3 + ((i2 / 3) * (62.0f + 10.0f));
            card(canvas, f4, f5, f4 + f, f5 + 62.0f, 12.0f);
            txt(canvas, strArr[i2][0], f4 + 14.0f, f5 + 22.0f, 13.0f, TXT2, TF, Paint.Align.LEFT);
            txt(canvas, fit((strArr[i2][1] == null || strArr[i2][1].length() == 0) ? "—" : strArr[i2][1], f - 28.0f, 17.0f, TF_M), f4 + 14.0f, f5 + 48.0f, 17.0f, TXT, TF_M, Paint.Align.LEFT);
            i = i2 + 1;
        }
        float f6 = f3 + (2 * (62.0f + 10.0f));
        txt(canvas, "SENSORES EN VIVO (" + arrayList.size() + " compatibles)", 18.0f, f6 + 24.0f, 16.0f, RED, TF_B, Paint.Align.LEFT);
        float f7 = f6 + 34.0f;
        int i3 = 0;
        while (true) {
            int i4 = i3;
            if (i4 < arrayList.size()) {
                int intValue = ((Integer) arrayList.get(i4)).intValue();
                ObdPids.Def def2 = ObdPids.get(intValue);
                float f8 = 14.0f + ((i4 % 3) * (f + 10.0f));
                float f9 = f7 + ((i4 / 3) * (62.0f + 10.0f));
                if (f9 + 62.0f >= TOP && f9 <= 710.0f) {
                    card(canvas, f8, f9, f8 + f, f9 + 62.0f, 12.0f);
                    float f10 = ObdData.v[intValue];
                    txt(canvas, fit(def2.name, f - 28.0f, 13.0f, TF), f8 + 14.0f, f9 + 21.0f, 13.0f, TXT2, TF, Paint.Align.LEFT);
                    String format = ObdPids.format(intValue, f10);
                    float tw = tw(def2.unit, 14.0f, TF);
                    txt(canvas, def2.unit, (f8 + f) - 14.0f, f9 + 46.0f, 14.0f, TXT2, TF, Paint.Align.RIGHT);
                    txt(canvas, format, (((f8 + f) - 14.0f) - tw) - 6.0f, f9 + 47.0f, 24.0f, Float.isNaN(f10) ? -11116432 : TXT, TF_M, Paint.Align.RIGHT);
                    if (ObdPids.hasSecond(intValue) && !Float.isNaN(ObdData.v2[intValue])) {
                        txt(canvas, String.format(Locale.US, "%.2f", Float.valueOf(ObdData.v2[intValue])) + " " + ObdPids.secondUnit(intValue), f8 + 14.0f, f9 + 47.0f, 14.0f, TXT3, TF, Paint.Align.LEFT);
                    } else if (!Float.isNaN(f10) && def2.max > def2.min) {
                        float frac = frac(intValue, f10, def2.min, def2.max);
                        this.p.setStyle(Paint.Style.FILL);
                        this.p.setColor(-15065048);
                        canvas.drawRect(f8 + 14.0f, f9 + 40.0f, 14.0f + f8 + (f - 150.0f), f9 + 44.0f, this.p);
                        this.p.setColor(SERIES_COL[i4 % SERIES_COL.length]);
                        canvas.drawRect(14.0f + f8, f9 + 40.0f, f8 + 14.0f + (frac * (f - 150.0f)), f9 + 44.0f, this.p);
                    }
                }
                i3 = i4 + 1;
            } else {
                canvas.restore();
                scrollbar(canvas, obdUi.scroll[1], max);
                return;
            }
        }
    }

    private void scrollbar(Canvas canvas, float f, float f2) {
        if (f2 > CarRenderer.EXT_T) {
            float f3 = 702.0f - 70.0f;
            float max = Math.max(40.0f, (640.0f * f3) / ((BOTTOM + f2) - TOP));
            float f4 = 70.0f + ((f3 - max) * (f / f2));
            this.r.set(this.dw - 8.0f, f4, this.dw - 4.0f, max + f4);
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(1728053247);
            canvas.drawRoundRect(this.r, 2.0f, 2.0f, this.p);
        }
    }

    private void drawFaults(Canvas canvas, ObdUi obdUi) {
        String str;
        ArrayList arrayList;
        float f;
        String str2;
        int i;
        boolean z = ObdData.connected && !ObdData.busy;
        card(canvas, 14.0f, 70.0f, 14.0f + 400.0f, 232.0f, 18.0f);
        boolean z2 = ObdData.milOn;
        engineIcon(canvas, 74.0f, 126.0f, 60.0f, z2 ? -20448 : -12959154);
        txt(canvas, "Luz Check Engine", 130.0f, 102.0f, 15.0f, TXT2, TF, Paint.Align.LEFT);
        if (ObdData.dtcCount < 0) {
            str = "Sin lectura";
        } else {
            str = z2 ? "ENCENDIDA" : "Apagada";
        }
        txt(canvas, str, 130.0f, 134.0f, 30.0f, z2 ? -20448 : TXT, TF_M, Paint.Align.LEFT);
        txt(canvas, ObdData.dtcCount < 0 ? "Pulsa «Leer códigos»" : "Códigos almacenados: " + ObdData.dtcCount, 130.0f, 162.0f, 16.0f, TXT3, TF, Paint.Align.LEFT);
        txt(canvas, ObdData.vin.length() > 0 ? "VIN " + ObdData.vin : "", 34.0f, 200.0f, 14.0f, TXT2, TF, Paint.Align.LEFT);
        button(canvas, 14.0f, 244.0f, 14.0f + 400.0f, 244.0f + 48.0f, ObdData.busy ? "Trabajando…" : "Leer códigos de falla", 110, z, true, obdUi);
        button(canvas, 14.0f, 244.0f + 56.0f, 14.0f + 400.0f, 244.0f + 104.0f, "Borrar códigos y apagar la luz", 111, z, false, obdUi);
        button(canvas, 14.0f, 244.0f + 112.0f, 14.0f + 400.0f, 244.0f + 160.0f, "Datos congelados (freeze frame)", 112, z, false, obdUi);
        card(canvas, 14.0f, 244.0f + 172.0f, 14.0f + 400.0f, BOTTOM, 18.0f);
        txt(canvas, "MONITORES DE PREPARACIÓN", 30.0f, 244.0f + 198.0f, 14.0f, RED, TF_B, Paint.Align.LEFT);
        synchronized (ObdData.monitors) {
            arrayList = new ArrayList(ObdData.monitors);
        }
        if (arrayList.isEmpty()) {
            txt(canvas, "Sin datos todavía", 30.0f, 244.0f + 228.0f, 15.0f, TXT2, TF, Paint.Align.LEFT);
        }
        float f2 = 224.0f + 244.0f;
        float min = Math.min(24.0f, ((BOTTOM - f2) - 8.0f) / Math.max(1, arrayList.size()));
        Iterator it = arrayList.iterator();
        while (true) {
            float f3 = f2;
            if (!it.hasNext()) {
                break;
            }
            ObdData.Monitor monitor = (ObdData.Monitor) it.next();
            txt(canvas, monitor.name, 30.0f, f3 + 14.0f, 15.0f, monitor.supported ? TXT : -11116432, TF, Paint.Align.LEFT);
            if (monitor.supported) {
                str2 = monitor.complete ? "completo" : "incompleto";
            } else {
                str2 = "no soportado";
            }
            float f4 = (14.0f + 400.0f) - 16.0f;
            float f5 = f3 + 14.0f;
            if (monitor.supported) {
                i = monitor.complete ? C_GREEN : -20448;
            } else {
                i = -11116432;
            }
            txt(canvas, str2, f4, f5, 15.0f, i, TF_M, Paint.Align.RIGHT);
            f2 = f3 + min;
        }
        float f6 = 14.0f + 400.0f + 12.0f;
        card(canvas, f6, 70.0f, this.dw - 14.0f, BOTTOM, 18.0f);
        this.scrollL = f6;
        this.scrollT = 70.0f;
        this.scrollR = this.dw - 14.0f;
        this.scrollB = BOTTOM;
        this.scrollable = true;
        List<Object[]> arrayList2 = new ArrayList<>();
        ObdData.Dtcs dtcs = ObdData.dtcs;
        String str3 = ObdData.dtcStatus;
        if (str3 != null && str3.length() > 0) {
            arrayList2.add(new Object[]{"status", str3, null});
        }
        if (dtcs != null) {
            addSection(arrayList2, "ALMACENADOS", dtcs.stored, C_RED);
            addSection(arrayList2, "PENDIENTES", dtcs.pending, C_ORANGE);
            addSection(arrayList2, "PERMANENTES", dtcs.permanent, C_PURPLE);
        } else {
            arrayList2.add(new Object[]{"info", "Pulsa «Leer códigos de falla» para consultar la computadora del auto.", null});
        }
        if (ObdData.lastCleared.length() > 0) {
            arrayList2.add(new Object[]{"info", "Códigos que tenía antes de borrar: " + ObdData.lastCleared, null});
        }
        if (dtcs != null) {
            if (dtcs.error.length() > 0) {
                arrayList2.add(new Object[]{"info", dtcs.error, null});
            }
            if (dtcs.stored.isEmpty() && dtcs.pending.isEmpty() && dtcs.permanent.isEmpty()) {
                arrayList2.add(new Object[]{"info", "Si la luz Check Engine está encendida y no aparece nada, el fallo puede ser intermitente o de monitores (catalizador, EVAP): revisa los monitores incompletos, maneja un ciclo completo y vuelve a leer. No borres antes de leer.", null});
            }
            arrayList2.add(new Object[]{"head", "RESPUESTA CRUDA DEL AUTO", Integer.valueOf(C_CYAN)});
            addRaw(arrayList2, "03", dtcs.raw3);
            addRaw(arrayList2, "07", dtcs.raw7);
            addRaw(arrayList2, "0A", dtcs.rawA);
        }
        String str4 = ObdData.freeze;
        if (str4 != null && str4.length() > 0) {
            arrayList2.add(new Object[]{"head", "DATOS CONGELADOS", Integer.valueOf(C_CYAN)});
            Object[] split = str4.split("\n");
            for (Object obj : split) {
                arrayList2.add(new Object[]{"mono", obj, null});
            }
        }
        float f7 = ((this.dw - 14.0f) - f6) - 40.0f;
        float f8 = 16.0f;
        Iterator<Object[]> it2 = arrayList2.iterator();
        while (true) {
            f = f8;
            if (!it2.hasNext()) {
                break;
            } else {
                f8 = rowHeight(it2.next(), f7) + f;
            }
        }
        this.contentH = f;
        float max = Math.max(CarRenderer.EXT_T, f - 628.0f);
        obdUi.scroll[2] = Math.max(CarRenderer.EXT_T, Math.min(max, obdUi.scroll[2]));
        canvas.save();
        canvas.clipRect(f6, 74.0f, this.dw - 14.0f, 702.0f);
        float f9 = 82.0f - obdUi.scroll[2];
        Iterator<Object[]> it3 = arrayList2.iterator();
        while (it3.hasNext()) {
            f9 += drawRow(canvas, it3.next(), f6 + 18.0f, f9, f7);
        }
        canvas.restore();
        scrollbar(canvas, obdUi.scroll[2], max);
    }

    private void addRaw(List<Object[]> list, String str, String str2) {
        String trim = str2 == null ? "" : str2.replace("\r", "").trim();
        if (trim.length() == 0) {
            trim = "(vacío)";
        }
        for (String str3 : trim.split("\n")) {
            Object[] objArr = new Object[3];
            objArr[0] = "mono";
            StringBuilder append = new StringBuilder().append(str).append(": ");
            if (str3.length() > 46) {
                str3 = str3.substring(0, 46);
            }
            objArr[1] = append.append(str3).toString();
            objArr[2] = null;
            list.add(objArr);
        }
    }

    private void addSection(List<Object[]> list, String str, List<String> list2, int i) {
        list.add(new Object[]{"head", str + " (" + list2.size() + ")", Integer.valueOf(i)});
        if (list2.isEmpty()) {
            list.add(new Object[]{"info", "Ninguno", null});
        }
        Iterator<String> it = list2.iterator();
        while (it.hasNext()) {
            list.add(new Object[]{"code", it.next(), Integer.valueOf(i)});
        }
    }

    private float rowHeight(Object[] objArr, float f) {
        String str = (String) objArr[0];
        if (str.equals("head")) {
            return 40.0f;
        }
        if (str.equals("code")) {
            return Math.max(52.0f, (wrap(ObdDtc.describe((String) objArr[1]), f - 110.0f, 17.0f, TF).size() * 22.0f) + 18.0f) + 8.0f;
        }
        if (str.equals("mono")) {
            return 22.0f;
        }
        return (wrap((String) objArr[1], f, 16.0f, TF).size() * 22.0f) + 8.0f;
    }

    private float drawRow(Canvas canvas, Object[] objArr, float f, float f2, float f3) {
        String str = (String) objArr[0];
        float rowHeight = rowHeight(objArr, f3);
        if (str.equals("head")) {
            txt(canvas, (String) objArr[1], f, f2 + 28.0f, 15.0f, ((Integer) objArr[2]).intValue(), TF_B, Paint.Align.LEFT);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(1.2f);
            this.p.setColor(LINE);
            canvas.drawLine(f, f2 + 34.0f, f + f3, f2 + 34.0f, this.p);
        } else if (str.equals("code")) {
            int intValue = ((Integer) objArr[2]).intValue();
            this.r.set(f, 6.0f + f2, 92.0f + f, (f2 + rowHeight) - 6.0f);
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor((16777215 & intValue) | 855638016);
            canvas.drawRoundRect(this.r, 12.0f, 12.0f, this.p);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(1.5f);
            this.p.setColor(intValue);
            canvas.drawRoundRect(this.r, 12.0f, 12.0f, this.p);
            txt(canvas, (String) objArr[1], f + 46.0f, (rowHeight / 2.0f) + f2 + 8.0f, 21.0f, TXT, TF_B, Paint.Align.CENTER);
            List<String> descLines = wrap(ObdDtc.describe((String) objArr[1]), f3 - 110.0f, 17.0f, TF);
            float size = (((rowHeight / 2.0f) + f2) - ((descLines.size() - 1) * 11.0f)) + 6.0f;
            Iterator<String> it = descLines.iterator();
            while (it.hasNext()) {
                txt(canvas, it.next(), f + 108.0f, size, 17.0f, TXT, TF, Paint.Align.LEFT);
                size += 22.0f;
            }
        } else if (str.equals("mono")) {
            txt(canvas, (String) objArr[1], f + 4.0f, f2 + 16.0f, 15.0f, TXT3, MONO, Paint.Align.LEFT);
        } else {
            float f4 = f2 + 24.0f;
            Iterator<String> it2 = wrap((String) objArr[1], f3, 16.0f, TF).iterator();
            while (it2.hasNext()) {
                txt(canvas, it2.next(), f, f4, 16.0f, str.equals("status") ? -11654 : TXT2, TF, Paint.Align.LEFT);
                f4 += 22.0f;
            }
        }
        return rowHeight;
    }

    private void drawCharts(Canvas canvas, ObdUi obdUi) {
        int i;
        float f;
        float f2;
        ArrayList arrayList = new ArrayList();
        for (ObdPids.Def def : ObdPids.LIST) {
            if (ObdData.supported[def.pid]) {
                arrayList.add(Integer.valueOf(def.pid));
            }
        }
        int max = Math.max(1, ((arrayList.size() + 14) - 1) / 14);
        obdUi.chartPage = Math.max(0, Math.min(max - 1, obdUi.chartPage));
        txt(canvas, "Elige hasta 4 sensores", 14.0f, 70.0f + 18.0f, 14.0f, TXT2, TF, Paint.Align.LEFT);
        button(canvas, this.dw - 300.0f, 70.0f, this.dw - 170.0f, 70.0f + 30.0f, "< Anterior", 120, obdUi.chartPage > 0, false, obdUi);
        button(canvas, this.dw - 162.0f, 70.0f, this.dw - 10.0f, 70.0f + 30.0f, "Siguiente > " + (obdUi.chartPage + 1) + "/" + max, 121, obdUi.chartPage < max + (-1), false, obdUi);
        float f3 = 70.0f + 40.0f;
        float f4 = 14.0f;
        int i2 = obdUi.chartPage * 14;
        while (i2 < Math.min(arrayList.size(), (obdUi.chartPage + 1) * 14)) {
            int intValue = ((Integer) arrayList.get(i2)).intValue();
            ObdPids.Def def2 = ObdPids.get(intValue);
            int i3 = -1;
            int i4 = 0;
            while (true) {
                i = i3;
                if (i4 >= obdUi.chartPids.length) {
                    break;
                }
                i3 = obdUi.chartPids[i4] == intValue ? i4 : i;
                i4++;
            }
            float tw = tw(def2.name, 15.0f, TF) + 26.0f;
            if (f4 + tw > this.dw - 14.0f) {
                f2 = f3 + 38.0f;
                f = 14.0f;
            } else {
                f = f4;
                f2 = f3;
            }
            this.r.set(f, f2, f + tw, 32.0f + f2);
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(i >= 0 ? (SERIES_COL[i % SERIES_COL.length] & 16777215) | 1140850688 : -15986666);
            canvas.drawRoundRect(this.r, 16.0f, 16.0f, this.p);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(1.5f);
            this.p.setColor(i >= 0 ? SERIES_COL[i % SERIES_COL.length] : -14340808);
            canvas.drawRoundRect(this.r, 16.0f, 16.0f, this.p);
            txt(canvas, def2.name, f + (tw / 2.0f), f2 + 22.0f, 15.0f, i >= 0 ? TXT : TXT3, TF, Paint.Align.CENTER);
            hit(f, f2, f + tw, f2 + 32.0f, intValue + HIT_CHIP);
            f4 = f + 8.0f + tw;
            i2++;
            f3 = f2;
        }
        float f5 = f3 + 44.0f;
        float f6 = (this.dw - 28.0f) - 250.0f;
        float f7 = (BOTTOM - f5) - 8.0f;
        card(canvas, 14.0f, f5, 14.0f + f6, f5 + f7, 16.0f);
        float f8 = 14.0f + 14.0f;
        float f9 = f5 + 16.0f;
        float f10 = f6 - 28.0f;
        float f11 = f7 - 52.0f;
        Icons.stroke(this.p, -15459807, 1.0f);
        for (int i5 = 0; i5 <= 4; i5++) {
            canvas.drawLine(f8, f9 + ((i5 * f11) / 4.0f), f8 + f10, f9 + ((i5 * f11) / 4.0f), this.p);
        }
        for (int i6 = 0; i6 <= 6; i6++) {
            canvas.drawLine(f8 + ((i6 * f10) / 6.0f), f9, f8 + ((i6 * f10) / 6.0f), f9 + f11, this.p);
        }
        this.p.setStyle(Paint.Style.FILL);
        int i7 = 0;
        while (i7 <= 6) {
            txt(canvas, "-" + Math.round((obdUi.chartWindow * (6 - i7)) / 6.0f) + "s", f8 + ((i7 * f10) / 6.0f), f9 + f11 + 22.0f, 12.0f, TXT2, TF, i7 == 0 ? Paint.Align.LEFT : i7 == 6 ? Paint.Align.RIGHT : Paint.Align.CENTER);
            i7++;
        }
        for (int i8 = 0; i8 < obdUi.chartPids.length; i8++) {
            int i9 = obdUi.chartPids[i8];
            ObdPids.Def def3 = ObdPids.get(i9);
            if (i9 != 0 && def3 != null && ObdData.supported[i9]) {
                line(canvas, ObdData.series(i9, obdUi.chartWindow), f8, f9, f10, f11, def3.min, def3.max, SERIES_COL[i8 % SERIES_COL.length], 2.6f);
            }
        }
        int[] iArr = {60, 120, ObdData.HN};
        int i10 = 0;
        while (true) {
            int i11 = i10;
            if (i11 >= 3) {
                break;
            }
            float f12 = ((14.0f + f6) - 252.0f) + (i11 * 84.0f);
            this.r.set(f12, (f5 + f7) - 36.0f, 76.0f + f12, (f5 + f7) - 8.0f);
            boolean z = obdUi.chartWindow == iArr[i11];
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(z ? -12972012 : -15986666);
            canvas.drawRoundRect(this.r, 12.0f, 12.0f, this.p);
            txt(canvas, iArr[i11] + " s", f12 + 38.0f, (f5 + f7) - 15.0f, 14.0f, z ? TXT : TXT2, TF_M, Paint.Align.CENTER);
            hit(f12, (f5 + f7) - 36.0f, f12 + 76.0f, (f5 + f7) - 8.0f, i11 + 122);
            i10 = i11 + 1;
        }
        float f13 = 14.0f + f6 + 12.0f;
        card(canvas, f13, f5, this.dw - 14.0f, f5 + f7, 16.0f);
        float f14 = f5 + 28.0f;
        for (int i12 = 0; i12 < obdUi.chartPids.length; i12++) {
            int i13 = obdUi.chartPids[i12];
            ObdPids.Def def4 = ObdPids.get(i13);
            if (i13 != 0 && def4 != null) {
                int i14 = SERIES_COL[i12 % SERIES_COL.length];
                this.p.setStyle(Paint.Style.FILL);
                this.p.setColor(i14);
                canvas.drawRect(f13 + 14.0f, f14 - 11.0f, f13 + 24.0f, f14 - 1.0f, this.p);
                txt(canvas, fit(def4.name, 200.0f, 14.0f, TF), f13 + 32.0f, f14, 14.0f, TXT3, TF, Paint.Align.LEFT);
                txt(canvas, ObdPids.format(i13, ObdData.v[i13]) + " " + def4.unit, f13 + 32.0f, f14 + 30.0f, 26.0f, TXT, TF_M, Paint.Align.LEFT);
                txt(canvas, "rango " + fmtLimit(def4.min) + " … " + fmtLimit(def4.max), f13 + 32.0f, f14 + 50.0f, 12.0f, TXT2, TF, Paint.Align.LEFT);
                f14 += 92.0f;
            }
        }
        if (arrayList.isEmpty()) {
            txt(canvas, "Sin sensores todavía", f13 + 20.0f, f5 + 40.0f, 16.0f, TXT2, TF, Paint.Align.LEFT);
        }
    }

    private void drawLog(Canvas canvas, ObdUi obdUi) {
        float f = this.dw / 2.0f;
        card(canvas, 14.0f, 70.0f, this.dw - 14.0f, BOTTOM, 20.0f);
        txt(canvas, "REGISTRO DE DATOS", 40.0f, 110.0f, 18.0f, RED, TF_B, Paint.Align.LEFT);
        List<String> wrap = wrap("Guarda cada segundo todos los sensores que reporta tu auto en un archivo CSV (se abre en Excel o Google Sheets). Los archivos quedan en la carpeta Android/data/com.lancerx.launcher/files/obd_logs de la unidad.", this.dw - 120.0f, 16.0f, TF);
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 >= wrap.size()) {
                break;
            }
            txt(canvas, wrap.get(i2), 40.0f, 142.0f + (i2 * 22.0f), 16.0f, TXT2, TF, Paint.Align.LEFT);
            i = i2 + 1;
        }
        float size = 142.0f + (wrap.size() * 22.0f) + 14.0f;
        boolean z = ObdData.connected && ObdData.scanned;
        button(canvas, 40.0f, size, 440.0f, size + 56.0f, obdUi.logOn ? "Detener registro" : "Iniciar registro", 113, z || obdUi.logOn, !obdUi.logOn, obdUi);
        if (obdUi.logOn) {
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(-54742);
            canvas.drawCircle(480.0f, 28.0f + size, 7.0f, this.p);
            txt(canvas, "Grabando · " + obdUi.logRows + " filas", 498.0f, size + 36.0f, 20.0f, TXT, TF_M, Paint.Align.LEFT);
            txt(canvas, obdUi.logPath, 40.0f, size + 84.0f, 13.0f, TXT3, MONO, Paint.Align.LEFT);
        } else if (!z) {
            txt(canvas, "Conecta el OBD para poder grabar.", 470.0f, size + 36.0f, 18.0f, TXT2, TF, Paint.Align.LEFT);
        }
        float f2 = size + 118.0f;
        txt(canvas, "ARCHIVOS GUARDADOS", 40.0f, f2, 15.0f, RED, TF_B, Paint.Align.LEFT);
        float f3 = f2 + 14.0f;
        if (obdUi.logFiles.isEmpty()) {
            txt(canvas, "Todavía no hay registros.", 40.0f, f3 + 26.0f, 16.0f, TXT2, TF, Paint.Align.LEFT);
        }
        int i3 = 0;
        while (true) {
            int i4 = i3;
            if (i4 < Math.min(6, obdUi.logFiles.size())) {
                txt(canvas, obdUi.logFiles.get(i4), 40.0f, 28.0f + f3 + (i4 * 26.0f), 15.0f, TXT3, MONO, Paint.Align.LEFT);
                i3 = i4 + 1;
            } else {
                return;
            }
        }
    }

    private void drawConfig(Canvas canvas, ObdUi obdUi) {
        String str;
        card(canvas, 14.0f, 70.0f, this.dw - 14.0f, BOTTOM, 20.0f);
        txt(canvas, "CONEXIÓN OBD-II", 40.0f, 106.0f, 18.0f, RED, TF_B, Paint.Align.LEFT);
        long j = (obdUi.nowMs <= 0 || ObdData.lastDataAt <= 0) ? -1L : obdUi.nowMs - ObdData.lastDataAt;
        String[][] strArr = new String[9][];
        String[] strArr2 = new String[2];
        strArr2[0] = "Estado";
        if (ObdData.connected) {
            str = ObdData.scanned ? "Conectado" : "Conectado, buscando el auto";
        } else {
            str = "Desconectado";
        }
        strArr2[1] = str;
        strArr[0] = strArr2;
        String[] strArr3 = new String[2];
        strArr3[0] = "Adaptador";
        strArr3[1] = ObdData.adapter.length() == 0 ? "—" : ObdData.adapter;
        strArr[1] = strArr3;
        String[] strArr4 = new String[2];
        strArr4[0] = "Dirección (MAC)";
        strArr4[1] = obdUi.mac.length() == 0 ? "sin configurar" : obdUi.mac;
        strArr[2] = strArr4;
        String[] strArr5 = new String[2];
        strArr5[0] = "Protocolo del auto";
        strArr5[1] = ObdData.protocol.length() == 0 ? "—" : ObdData.protocol;
        strArr[3] = strArr5;
        String[] strArr6 = new String[2];
        strArr6[0] = "Sensores compatibles";
        strArr6[1] = ObdData.scanned ? Integer.toString(ObdData.supportedNumericCount()) : "—";
        strArr[4] = strArr6;
        String[] strArr7 = new String[2];
        strArr7[0] = "Último dato nuevo";
        strArr7[1] = j < 0 ? "—" : j < 1500 ? "ahora mismo" : "hace " + (j / 1000) + " s";
        strArr[5] = strArr7;
        strArr[6] = new String[]{"Velocidad de lectura", ObdData.pollsPerSec + " valores/s"};
        strArr[7] = new String[]{"Peticiones / válidas / con error", ObdData.reqCount + " / " + ObdData.okCount + " / " + ObdData.errCount};
        String[] strArr8 = new String[2];
        strArr8[0] = "Voltaje del adaptador";
        strArr8[1] = Float.isNaN(ObdData.adapterV) ? "—" : String.format(Locale.US, "%.1f V", Float.valueOf(ObdData.adapterV));
        strArr[8] = strArr8;
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 >= strArr.length) {
                break;
            }
            float f = 142.0f + (i2 * 30.0f);
            txt(canvas, strArr[i2][0], 40.0f, f, 16.0f, TXT2, TF, Paint.Align.LEFT);
            txt(canvas, fit(strArr[i2][1], this.dw - 520.0f, 17.0f, TF_M), 330.0f, f, 17.0f, TXT, TF_M, Paint.Align.LEFT);
            i = i2 + 1;
        }
        float length = 142.0f + (strArr.length * 30.0f) + 4.0f;
        button(canvas, 40.0f, length, 380.0f, length + 46.0f, "Reconectar / volver a escanear", HIT_RECONNECT, true, true, obdUi);
        button(canvas, 400.0f, length, 760.0f, length + 46.0f, "Ajustes del launcher y OBD", HIT_SETTINGS, true, false, obdUi);
        float f2 = length + 74.0f;
        txt(canvas, "ÚLTIMOS INTERCAMBIOS CON EL ADAPTADOR (para diagnóstico)", 40.0f, f2, 14.0f, RED, TF_B, Paint.Align.LEFT);
        List<String> traceLines = ObdData.traceLines();
        int max = Math.max(0, traceLines.size() - ((int) (((BOTTOM - f2) - 16.0f) / 17.0f)));
        int i3 = 0;
        while (true) {
            int i4 = i3;
            if (max >= traceLines.size()) {
                break;
            }
            txt(canvas, fit(traceLines.get(max), this.dw - 100.0f, 13.0f, MONO), 40.0f, 22.0f + f2 + (i4 * 17.0f), 13.0f, TXT3, MONO, Paint.Align.LEFT);
            max++;
            i3 = i4 + 1;
        }
        if (traceLines.isEmpty()) {
            txt(canvas, "Sin intercambios todavía.", 40.0f, f2 + 22.0f, 14.0f, TXT2, TF, Paint.Align.LEFT);
        }
    }
}
