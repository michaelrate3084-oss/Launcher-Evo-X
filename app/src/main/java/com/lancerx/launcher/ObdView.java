package com.lancerx.launcher;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Canvas;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.format.DateFormat;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.Toast;
import com.lancerx.launcher.gfx.CarRenderer;
import com.lancerx.launcher.gfx.ObdRenderer;
import com.lancerx.launcher.gfx.ObdUi;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class ObdView extends View {
    private static final long TICK_MS = 250;
    private boolean active;
    private int downId;
    private float downX;
    private float downY;
    private final Handler h;
    private Host host;
    private long lastFilesT;
    private float lastY;
    private boolean moved;
    private final ObdRenderer rend;
    private boolean scrolling;
    private final int slop;
    private final Runnable tick;
    private final ObdUi ui;

    public interface Host {
        void onObdHome();

        void onObdSettings();
    }

    public ObdView(Context context) {
        super(context);
        this.rend = new ObdRenderer();
        this.ui = new ObdUi();
        this.h = new Handler(Looper.getMainLooper());
        this.downId = -1;
        this.tick = new Runnable() { // from class: com.lancerx.launcher.ObdView.1
            @Override // java.lang.Runnable
            public void run() {
                if (ObdView.this.active) {
                    ObdView.this.refreshState();
                    ObdView.this.invalidate();
                    ObdView.this.h.postDelayed(this, ObdView.TICK_MS);
                }
            }
        };
        this.slop = ViewConfiguration.get(context).getScaledTouchSlop();
        setBackgroundColor(-16513269);
        setClickable(true);
    }

    public void setHost(Host host) {
        this.host = host;
    }

    public void setActive(boolean z) {
        this.active = z;
        this.h.removeCallbacks(this.tick);
        if (z) {
            refreshState();
            this.h.post(this.tick);
        }
    }

    public void refreshState() {
        this.ui.nowMs = SystemClock.elapsedRealtime();
        this.ui.time = new SimpleDateFormat(DateFormat.is24HourFormat(getContext()) ? "HH:mm" : "h:mm", Locale.getDefault()).format(new Date());
        this.ui.outTemp = Float.isNaN(Weather.tempC) ? "" : Math.round(Weather.tempC) + "°C";
        this.ui.statusText = Telemetry.obdStatus;
        this.ui.speedFallback = Telemetry.speedKmh();
        float avgKmpl = Telemetry.avgKmpl();
        this.ui.avgL100 = (Float.isNaN(avgKmpl) || avgKmpl <= CarRenderer.EXT_T) ? Float.NaN : 100.0f / avgKmpl;
        this.ui.mac = Prefs.gets(Prefs.OBD_MAC, "");
        this.ui.logOn = ObdLogger.on;
        this.ui.logPath = ObdLogger.path;
        this.ui.logRows = ObdLogger.rows;
        long currentTimeMillis = System.currentTimeMillis();
        if (this.ui.tab == 4 && currentTimeMillis - this.lastFilesT > 3000) {
            this.lastFilesT = currentTimeMillis;
            this.ui.logFiles.clear();
            for (File file : ObdLogger.files(getContext())) {
                this.ui.logFiles.add(file.getName() + "   " + Math.max(1L, file.length() / 1024) + " KB");
            }
        }
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.h.removeCallbacks(this.tick);
        if (this.active) {
            this.h.post(this.tick);
        }
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.h.removeCallbacks(this.tick);
    }

    @Override // android.view.View
    protected void onVisibilityChanged(View view, int i) {
        super.onVisibilityChanged(view, i);
        this.h.removeCallbacks(this.tick);
        if (i != 0 || !this.active) {
            return;
        }
        this.h.post(this.tick);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        this.rend.draw(canvas, getWidth(), getHeight(), this.ui);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int width = getWidth();
        int height = getHeight();
        switch (motionEvent.getActionMasked()) {
            case ObdUi.TAB_PANEL /* 0 */:
                this.downX = motionEvent.getX();
                float y = motionEvent.getY();
                this.downY = y;
                this.lastY = y;
                this.downId = this.rend.hit(width, height, this.downX, this.downY);
                this.scrolling = this.rend.inScroll(width, height, this.downX, this.downY);
                this.moved = false;
                this.ui.pressed = this.downId;
                invalidate();
                return true;
            case ObdUi.TAB_SENSORS /* 1 */:
                float x = motionEvent.getX() - this.downX;
                float y2 = motionEvent.getY() - this.downY;
                int i = this.downId;
                this.downId = -1;
                this.ui.pressed = -1;
                if (!this.moved && i != -1) {
                    onAction(i);
                } else if (Math.abs(x) > width * 0.22f && Math.abs(y2) < Math.abs(x) * 0.5f && x > CarRenderer.EXT_T && this.host != null) {
                    this.host.onObdHome();
                }
                invalidate();
                return true;
            case ObdUi.TAB_FAULTS /* 2 */:
                float y3 = motionEvent.getY() - this.lastY;
                if (Math.abs(motionEvent.getX() - this.downX) > this.slop * 2 || Math.abs(motionEvent.getY() - this.downY) > this.slop * 2) {
                    this.moved = true;
                    if (this.ui.pressed != -1) {
                        this.ui.pressed = -1;
                    }
                }
                if (this.scrolling && this.moved) {
                    float[] fArr = this.ui.scroll;
                    int i2 = this.ui.tab;
                    fArr[i2] = fArr[i2] - (this.rend.designPerPx(width, height) * y3);
                    if (this.ui.scroll[this.ui.tab] < CarRenderer.EXT_T) {
                        this.ui.scroll[this.ui.tab] = 0.0f;
                    }
                    invalidate();
                }
                this.lastY = motionEvent.getY();
                return true;
            case ObdUi.TAB_CHARTS /* 3 */:
                this.ui.pressed = -1;
                this.downId = -1;
                invalidate();
                return true;
            default:
                return super.onTouchEvent(motionEvent);
        }
    }

    public void toast(String str) {
        Toast.makeText(getContext(), str, 0).show();
    }

    private void onAction(int i) {
        if (i < 0 || i >= 6) {
            if (i < 1000) {
                switch (i) {
                    case 100:
                        if (this.host != null) {
                            this.host.onObdHome();
                            break;
                        }
                        break;
                    case 110:
                        if (!ObdClient.readDtcs()) {
                            toast("OBD no conectado");
                            break;
                        } else if (ObdData.vin.length() == 0) {
                            ObdClient.readVin();
                            break;
                        }
                        break;
                    case 111:
                        confirmClear();
                        break;
                    case 112:
                        if (!ObdClient.readFreezeFrame()) {
                            toast("OBD no conectado");
                            break;
                        }
                        break;
                    case 113:
                        if (!ObdLogger.on) {
                            if (!ObdLogger.start(getContext())) {
                                toast("No se pudo iniciar: conecta el OBD primero");
                                break;
                            }
                        } else {
                            ObdLogger.stop();
                            toast("Registro guardado");
                            break;
                        }
                        break;
                    case ObdRenderer.HIT_RECONNECT /* 114 */:
                        ObdData.reset();
                        Telemetry.startObd();
                        toast("Reconectando…");
                        break;
                    case ObdRenderer.HIT_SETTINGS /* 115 */:
                        if (this.host != null) {
                            this.host.onObdSettings();
                            break;
                        }
                        break;
                    case 120:
                        ObdUi obdUi = this.ui;
                        obdUi.chartPage--;
                        break;
                    case 121:
                        this.ui.chartPage++;
                        break;
                    default:
                        if (i >= 122 && i < 125) {
                            this.ui.chartWindow = new int[]{60, 120, ObdData.HN}[i - 122];
                            break;
                        }
                        break;
                }
                invalidate();
                return;
            }
            toggleChip(i - 1000);
            invalidate();
            return;
        }
        this.ui.tab = i;
        invalidate();
    }

    private void toggleChip(int i) {
        for (int i2 = 0; i2 < this.ui.chartPids.length; i2++) {
            if (this.ui.chartPids[i2] == i) {
                this.ui.chartPids[i2] = 0;
                return;
            }
        }
        for (int i3 = 0; i3 < this.ui.chartPids.length; i3++) {
            if (this.ui.chartPids[i3] == 0) {
                this.ui.chartPids[i3] = i;
                return;
            }
        }
        for (int i4 = 0; i4 < this.ui.chartPids.length - 1; i4++) {
            this.ui.chartPids[i4] = this.ui.chartPids[i4 + 1];
        }
        this.ui.chartPids[this.ui.chartPids.length - 1] = i;
    }

    private void confirmClear() {
        if (ObdData.connected) {
            new AlertDialog.Builder(getContext()).setTitle("¿Borrar los códigos de falla?").setMessage("Se apagará la luz Check Engine y se borrarán los datos congelados y el estado de los monitores de preparación.\n\nSi el problema sigue ahí, la luz volverá a encenderse. Hazlo con el auto detenido y la llave en contacto.").setPositiveButton("Borrar", new DialogInterface.OnClickListener() { // from class: com.lancerx.launcher.ObdView.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    if (!ObdClient.clearDtcs()) {
                        ObdView.this.toast("OBD no conectado");
                    }
                }
            }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
        } else {
            toast("OBD no conectado");
        }
    }
}
