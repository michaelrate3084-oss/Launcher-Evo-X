package com.lancerx.launcher;

import android.content.Context;
import android.widget.FrameLayout;
import com.lancerx.launcher.gfx.HomeRenderer;

public final class DashLayout extends FrameLayout {
    public CarView car;
    public AppDrawerView drawer;
    public HomeView home;
    public ObdView obd;
    public final HomeRenderer renderer;

    public DashLayout(Context context, HomeRenderer homeRenderer) {
        super(context);
        this.renderer = homeRenderer;
        setClipChildren(false);
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        int i5 = i3 - i;
        int i6 = i4 - i2;
        if (i5 > 0 && i6 > 0 && this.car != null) {
            HomeRenderer.Geo geo = this.renderer.geo(i5, i6);
            int round = Math.round(geo.carView.left);
            int round2 = Math.round(geo.carView.top);
            this.car.layout(round, round2, Math.round(geo.carView.right), Math.round(geo.carView.bottom));
            this.car.setGeometry(geo.carUnit, (geo.carView.left - round) + geo.carViewOx, (geo.carView.top - round2) + geo.carViewOy);
        }
    }
}
