package com.lancerx.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import com.lancerx.launcher.gfx.CarRenderer;
import com.lancerx.launcher.gfx.HomeRenderer;
import com.lancerx.launcher.gfx.ObdUi;
import com.lancerx.launcher.gfx.UiState;

public final class HomeView extends View {
    public static final int HIT_SWIPE_LEFT = 200;
    public static final int HIT_SWIPE_RIGHT = 201;
    private int downId;
    private float downX;
    private float downY;
    private final Handler h;
    private Listener listener;
    private boolean longFired;
    private final Runnable longPress;
    private final HomeRenderer rend;
    private final int slop;
    private final UiState state;

    public interface Listener {
        void onHit(int i, boolean z);
    }

    public HomeView(Context context, HomeRenderer homeRenderer, UiState uiState) {
        super(context);
        this.h = new Handler(Looper.getMainLooper());
        this.downId = -1;
        this.longPress = new Runnable() { // from class: com.lancerx.launcher.HomeView.1
            @Override // java.lang.Runnable
            public void run() {
                if (HomeView.this.downId != -1) {
                    HomeView.this.longFired = true;
                    HomeView.this.state.pressed = -1;
                    HomeView.this.invalidate();
                    if (HomeView.this.listener != null) {
                        HomeView.this.listener.onHit(HomeView.this.downId, true);
                    }
                }
            }
        };
        this.rend = homeRenderer;
        this.state = uiState;
        this.slop = ViewConfiguration.get(context).getScaledTouchSlop();
        setBackgroundColor(-16513269);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        this.rend.draw(canvas, getWidth(), getHeight(), this.state);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        switch (motionEvent.getActionMasked()) {
            case ObdUi.TAB_PANEL /* 0 */:
                this.downX = motionEvent.getX();
                this.downY = motionEvent.getY();
                this.downId = this.rend.hit(getWidth(), getHeight(), this.downX, this.downY);
                this.longFired = false;
                this.state.pressed = this.downId;
                invalidate();
                if (this.downId != -1) {
                    this.h.postDelayed(this.longPress, 650L);
                }
                return true;
            case ObdUi.TAB_SENSORS /* 1 */:
                this.h.removeCallbacks(this.longPress);
                float x = motionEvent.getX() - this.downX;
                float y = motionEvent.getY() - this.downY;
                int i = this.downId;
                this.downId = -1;
                this.state.pressed = -1;
                invalidate();
                if (this.longFired) {
                    return true;
                }
                if (Math.abs(x) > getWidth() * 0.12f && Math.abs(y) < Math.abs(x) * 0.6f) {
                    if (this.listener != null) {
                        this.listener.onHit(x < CarRenderer.EXT_T ? HIT_SWIPE_LEFT : HIT_SWIPE_RIGHT, false);
                    }
                } else if (Math.abs(x) < this.slop * 2 && Math.abs(y) < this.slop * 2 && i != -1 && this.listener != null) {
                    this.listener.onHit(i, false);
                }
                return true;
            case ObdUi.TAB_FAULTS /* 2 */:
                if (Math.abs(motionEvent.getX() - this.downX) > this.slop * 2 || Math.abs(motionEvent.getY() - this.downY) > this.slop * 2) {
                    this.h.removeCallbacks(this.longPress);
                    if (this.state.pressed != -1) {
                        this.state.pressed = -1;
                        invalidate();
                    }
                }
                return true;
            case ObdUi.TAB_CHARTS /* 3 */:
                this.h.removeCallbacks(this.longPress);
                this.downId = -1;
                this.state.pressed = -1;
                invalidate();
                return true;
            default:
                return super.onTouchEvent(motionEvent);
        }
    }
}
