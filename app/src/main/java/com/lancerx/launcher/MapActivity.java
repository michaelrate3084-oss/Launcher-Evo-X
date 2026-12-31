package com.lancerx.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

/**
 * Mapa a pantalla completa: arrastrar con un dedo, acercar con dos dedos o doble toque,
 * mantener presionado un punto para ir ahí. "◎" vuelve a seguir al auto.
 */
public final class MapActivity extends Activity {
    private final Handler h = new Handler(Looper.getMainLooper());
    private MapViewFull map;
    private TextView turnText, turnDist, barText, follow;
    private LinearLayout turnCard, bar;
    private Runnable prevUpdate;
    private float dp;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            refresh();
            h.postDelayed(this, 700);
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        dp = getResources().getDisplayMetrics().density;
        FrameLayout root = new FrameLayout(this);
        map = new MapViewFull(this);
        root.addView(map, new FrameLayout.LayoutParams(-1, -1));

        // Columna de botones (derecha)
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(btn("✕", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        }));
        col.addView(btn("🔍", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MapActivity.this, MapSearchActivity.class));
            }
        }));
        col.addView(btn("+", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                map.zoomBy(1f);
            }
        }));
        col.addView(btn("−", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                map.zoomBy(-1f);
            }
        }));
        follow = btn("◎", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                map.setFollow(true);
                refresh();
            }
        });
        col.addView(follow);
        FrameLayout.LayoutParams cl = new FrameLayout.LayoutParams(-2, -2, Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        cl.rightMargin = px(16);
        root.addView(col, cl);

        // Tarjeta de maniobra (arriba a la izquierda)
        turnCard = new LinearLayout(this);
        turnCard.setOrientation(LinearLayout.VERTICAL);
        turnCard.setPadding(px(20), px(14), px(20), px(14));
        turnCard.setBackground(round(0xE61B1F27, 20));
        turnDist = label(30, Color.WHITE);
        turnText = label(18, 0xFFDDDDDD);
        turnCard.addView(turnDist);
        turnCard.addView(turnText);
        FrameLayout.LayoutParams tl = new FrameLayout.LayoutParams(px(420), -2, Gravity.LEFT | Gravity.TOP);
        tl.leftMargin = px(16);
        tl.topMargin = px(16);
        root.addView(turnCard, tl);

        // Barra de ruta (abajo)
        bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(px(20), px(10), px(10), px(10));
        bar.setBackground(round(0xE61B1F27, 20));
        barText = label(18, Color.WHITE);
        bar.addView(barText, new LinearLayout.LayoutParams(0, -2, 1));
        TextView cancel = btn("✕", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MapRoute.clear();
                refresh();
            }
        });
        cancel.setBackground(round(0xFFE5393B, 26));
        bar.addView(cancel);
        FrameLayout.LayoutParams bl = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        bl.leftMargin = px(16);
        bl.rightMargin = px(96);
        bl.bottomMargin = px(16);
        root.addView(bar, bl);

        setContentView(root);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | 4096 /* IMMERSIVE_STICKY */);
    }

    @Override
    protected void onResume() {
        super.onResume();
        prevUpdate = MapTiles.onUpdate;
        final Runnable prev = prevUpdate;
        MapTiles.onUpdate = new Runnable() {
            @Override
            public void run() {
                map.postInvalidate();
                if (prev != null) prev.run();
            }
        };
        h.post(tick);
    }

    @Override
    protected void onPause() {
        super.onPause();
        MapTiles.onUpdate = prevUpdate;
        h.removeCallbacks(tick);
    }

    private void refresh() {
        map.invalidate();
        follow.setAlpha(map.follow ? 0.45f : 1f);
        MapRoute.Route r = MapRoute.route;
        if (r == null) {
            turnCard.setVisibility(MapRoute.computing || MapRoute.error.length() > 0 ? View.VISIBLE : View.GONE);
            turnDist.setText(MapRoute.computing ? "Calculando ruta…" : "");
            turnText.setText(MapRoute.computing ? "" : MapRoute.error);
            bar.setVisibility(View.GONE);
            return;
        }
        turnCard.setVisibility(View.VISIBLE);
        bar.setVisibility(View.VISIBLE);
        MapRoute.Step nx = MapRoute.next;
        turnDist.setText(arrowFor(nx) + "  " + MapRoute.fmtDist(MapRoute.nextM));
        turnText.setText(nx == null ? "Sigue la ruta" : nx.text);
        barText.setText("Llegada " + MapRoute.eta() + "  ·  " + MapRoute.fmtTime(MapRoute.remainS)
                + "  ·  " + MapRoute.fmtDist(MapRoute.remainM) + "\n" + r.destName);
    }

    private static String arrowFor(MapRoute.Step s) {
        if (s == null) return "↑";
        String i = s.icon;
        if ("arrive".equals(i)) return "⚑";
        if (i.contains("uturn")) return "↶";
        if (i.contains("slight left")) return "↖";
        if (i.contains("slight right")) return "↗";
        if (i.contains("left")) return "←";
        if (i.contains("right")) return "→";
        return "↑";
    }

    // ------------------------------------------------------------ vista del mapa

    private final class MapViewFull extends View {
        boolean follow = true;
        double cLat, cLon;
        float zoom = 16f;
        final RectF box = new RectF();
        final float tilePx;
        final ScaleGestureDetector scaler;
        final GestureDetector gestures;

        MapViewFull(Context c) {
            super(c);
            tilePx = 256f * dp;
            scaler = new ScaleGestureDetector(c, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override
                public boolean onScale(ScaleGestureDetector d) {
                    zoomBy((float) (Math.log(d.getScaleFactor()) / Math.log(2)));
                    return true;
                }
            });
            gestures = new GestureDetector(c, new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onDown(MotionEvent e) {
                    return true;
                }

                @Override
                public boolean onScroll(MotionEvent e1, MotionEvent e2, float dx, float dy) {
                    pan(dx, dy);
                    return true;
                }

                @Override
                public boolean onDoubleTap(MotionEvent e) {
                    zoomBy(1f);
                    return true;
                }

                @Override
                public void onLongPress(MotionEvent e) {
                    askGoTo(e.getX(), e.getY());
                }
            });
        }

        private double worldSize() {
            return Math.pow(2, zoom) * tilePx;
        }

        void ensureCenter() {
            if (follow) {
                if (Double.isNaN(MapTiles.lat)) return;
                // El modo seguir pone al auto al 62% de alto; al soltarlo, dejar el centro de pantalla
                double W = worldSize();
                double y = MapTiles.my(MapTiles.lat) * W - (getHeight() * 0.12);
                cLat = MapTiles.latOf(y / W);
                cLon = MapTiles.lon;
                follow = false;
            }
        }

        void pan(float dx, float dy) {
            ensureCenter();
            if (follow) return;
            double W = worldSize();
            double x = MapTiles.mx(cLon) * W + dx;
            double y = MapTiles.my(cLat) * W + dy;
            cLon = MapTiles.lonOf(((x / W) % 1 + 1) % 1);
            cLat = MapTiles.latOf(Math.max(0, Math.min(1, y / W)));
            refresh();
        }

        void zoomBy(float dz) {
            zoom = Math.max(3f, Math.min(19f, zoom + dz));
            invalidate();
        }

        void setFollow(boolean f) {
            follow = f;
            invalidate();
        }

        void askGoTo(float px, float py) {
            ensureCenter();
            if (follow) return;
            double W = worldSize();
            double x = MapTiles.mx(cLon) * W + (px - getWidth() / 2f);
            double y = MapTiles.my(cLat) * W + (py - getHeight() / 2f);
            final double la = MapTiles.latOf(y / W), lo = MapTiles.lonOf(x / W);
            final String name = String.format(Locale.US, "Punto %.5f, %.5f", la, lo);
            new AlertDialog.Builder(MapActivity.this)
                    .setTitle("¿Ir a este punto?")
                    .setMessage(Double.isNaN(MapTiles.lat) ? name
                            : name + "\n" + MapRoute.fmtDist(MapRoute.dist(MapTiles.lat, MapTiles.lon, la, lo)) + " en línea recta")
                    .setPositiveButton("Ir aquí", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            MapRoute.navigate(la, lo, "el punto marcado");
                            setFollow(true);
                            refresh();
                        }
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            scaler.onTouchEvent(e);
            if (!scaler.isInProgress()) gestures.onTouchEvent(e);
            return true;
        }

        @Override
        protected void onDraw(Canvas c) {
            MapTiles m = MapTiles.peek();
            if (m == null) return;
            box.set(0, 0, getWidth(), getHeight());
            if (follow) {
                float z = zoom - Math.min(2.2f, Math.max(0f, Telemetry.gpsKmh) / 45f);
                m.drawView(c, box, z, tilePx, Double.NaN, Double.NaN);
            } else {
                m.drawView(c, box, zoom, tilePx, cLat, cLon);
            }
        }
    }

    // ------------------------------------------------------------ UI

    private TextView btn(String t, View.OnClickListener l) {
        TextView v = new TextView(this);
        v.setText(t);
        v.setTextColor(Color.WHITE);
        v.setTextSize(24);
        v.setGravity(Gravity.CENTER);
        v.setBackground(round(0xE61B1F27, 28));
        v.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(px(56), px(56));
        lp.topMargin = px(10);
        v.setLayoutParams(lp);
        return v;
    }

    private TextView label(int sp, int color) {
        TextView v = new TextView(this);
        v.setTextSize(sp);
        v.setTextColor(color);
        return v;
    }

    private GradientDrawable round(int color, int r) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(px(r));
        return g;
    }

    private int px(float v) {
        return (int) (v * dp + 0.5f);
    }
}
