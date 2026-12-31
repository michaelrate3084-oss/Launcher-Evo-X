package com.lancerx.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Buscar lugares y empezar una ruta: texto libre (Photon), categorías cercanas (Overpass),
 * Casa / Trabajo, favoritos y recientes. Toca un lugar para ir; mantén presionado para guardarlo.
 */
public final class MapSearchActivity extends Activity {
    private static final String PHOTON = "https://photon.komoot.io/api/?limit=15&q=";
    private static final String OVERPASS = "https://overpass-api.de/api/interpreter?data=";
    private static final String K_HOME = "map_home", K_WORK = "map_work", K_FAV = "map_fav", K_RECENT = "map_recent";

    private static final String[][] CATS = {
            {"Gasolineras", "amenity", "fuel"},
            {"Restaurantes", "amenity", "restaurant"},
            {"Cafés", "amenity", "cafe"},
            {"Estacionamiento", "amenity", "parking"},
            {"Talleres", "shop", "car_repair"},
            {"Autopartes", "shop", "car_parts"},
            {"Cajeros", "amenity", "atm"},
            {"Farmacias", "amenity", "pharmacy"},
            {"Hospitales", "amenity", "hospital"},
            {"Súper", "shop", "supermarket"},
    };

    static final class Place {
        String name, desc;
        double lat, lon;

        JSONObject json() throws Exception {
            return new JSONObject().put("n", name).put("d", desc).put("la", lat).put("lo", lon);
        }

        static Place of(JSONObject o) {
            Place p = new Place();
            p.name = o.optString("n");
            p.desc = o.optString("d");
            p.lat = o.optDouble("la");
            p.lon = o.optDouble("lo");
            return p;
        }
    }

    private final Handler ui = new Handler(Looper.getMainLooper());
    private final List<Object> rows = new ArrayList<>();   // String = encabezado, Place = lugar
    private EditText input;
    private TextView status;
    private Adapter adapter;
    private int searchGen;
    private float dp;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        dp = getResources().getDisplayMetrics().density;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF111318);
        root.setPadding(px(20), px(14), px(20), px(8));

        // Barra de búsqueda
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = chip("‹", false);
        back.setTextSize(26);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        bar.addView(back, new LinearLayout.LayoutParams(px(56), px(52)));
        input = new EditText(this);
        input.setHint("Buscar destino o dirección");
        input.setHintTextColor(0xFF7D8494);
        input.setTextColor(Color.WHITE);
        input.setTextSize(20);
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setBackground(round(0xFF1F232B, 14));
        input.setPadding(px(18), 0, px(18), 0);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(0, px(52), 1);
        ip.leftMargin = px(10);
        bar.addView(input, ip);
        TextView clear = chip("Ruta ✕", false);
        clear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MapRoute.clear();
                toast("Ruta cancelada");
            }
        });
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, px(52));
        cp.leftMargin = px(10);
        bar.addView(clear, cp);
        root.addView(bar);

        // Casa / Trabajo + categorías
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = new LinearLayout(this);
        chips.setPadding(0, px(12), 0, px(6));
        addChip(chips, "⌂ Casa", true, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goSaved(K_HOME, "Casa");
            }
        });
        addChip(chips, "▣ Trabajo", true, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goSaved(K_WORK, "Trabajo");
            }
        });
        for (final String[] c : CATS) {
            addChip(chips, c[0], false, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    hideKeyboard();
                    searchNearby(c);
                }
            });
        }
        hs.addView(chips);
        root.addView(hs);

        status = new TextView(this);
        status.setTextColor(0xFF8D94A3);
        status.setTextSize(14);
        status.setPadding(px(4), px(4), 0, px(4));
        root.addView(status);

        ListView list = new ListView(this);
        list.setDivider(null);
        adapter = new Adapter();
        list.setAdapter(adapter);
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> a, View v, int pos, long id) {
                Object o = rows.get(pos);
                if (o instanceof Place) go((Place) o);
            }
        });
        list.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> a, View v, int pos, long id) {
                Object o = rows.get(pos);
                if (o instanceof Place) save((Place) o);
                return true;
            }
        });
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);

        input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int id, KeyEvent e) {
                hideKeyboard();
                search(input.getText().toString());
                return true;
            }
        });
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b2, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b2, int c) {
            }

            @Override
            public void afterTextChanged(final Editable s) {
                final int g = ++searchGen;
                ui.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (g == searchGen) search(s.toString());
                    }
                }, 600);
            }
        });
        showSaved();
    }

    // ------------------------------------------------------------ búsqueda

    private void search(final String q) {
        if (q.trim().length() < 3) {
            showSaved();
            return;
        }
        final int g = ++searchGen;
        status.setText("Buscando…");
        final double la = MapTiles.lat, lo = MapTiles.lon;
        new Thread(new Runnable() {
            @Override
            public void run() {
                final List<Place> res = new ArrayList<>();
                String err = null;
                try {
                    String url = PHOTON + URLEncoder.encode(q.trim(), "UTF-8")
                            + (Double.isNaN(la) ? "" : String.format(Locale.US, "&lat=%.5f&lon=%.5f", la, lo));
                    JSONArray fs = new JSONObject(Tls12.get(url)).getJSONArray("features");
                    for (int i = 0; i < fs.length(); i++) {
                        JSONObject f = fs.getJSONObject(i);
                        JSONObject pr = f.getJSONObject("properties");
                        JSONArray c = f.getJSONObject("geometry").getJSONArray("coordinates");
                        Place p = new Place();
                        p.lon = c.getDouble(0);
                        p.lat = c.getDouble(1);
                        String street = (pr.optString("street") + " " + pr.optString("housenumber")).trim();
                        p.name = pr.optString("name", street.length() > 0 ? street : q);
                        StringBuilder d = new StringBuilder();
                        for (String k : new String[]{"street", "district", "city", "state"}) {
                            String v = pr.optString(k);
                            if (v.length() > 0 && !v.equals(p.name)) {
                                if (d.length() > 0) d.append(", ");
                                d.append(k.equals("street") ? street : v);
                            }
                        }
                        p.desc = d.toString();
                        res.add(p);
                    }
                } catch (Throwable t) {
                    err = t.getMessage();
                }
                final String e = err;
                ui.post(new Runnable() {
                    @Override
                    public void run() {
                        if (g != searchGen) return;
                        show(res, e != null ? "Sin conexión: " + e : (res.isEmpty() ? "Sin resultados" : res.size() + " resultados"));
                    }
                });
            }
        }, "photon").start();
    }

    private void searchNearby(final String[] cat) {
        final double la = MapTiles.lat, lo = MapTiles.lon;
        if (Double.isNaN(la)) {
            toast("Aún no hay ubicación");
            return;
        }
        final int g = ++searchGen;
        status.setText("Buscando " + cat[0].toLowerCase(Locale.getDefault()) + " cerca…");
        new Thread(new Runnable() {
            @Override
            public void run() {
                final List<Place> res = new ArrayList<>();
                String err = null;
                try {
                    String ql = String.format(Locale.US, "[out:json][timeout:15];nwr[\"%s\"=\"%s\"](around:6000,%.5f,%.5f);out center 40;",
                            cat[1], cat[2], la, lo);
                    JSONArray els = new JSONObject(Tls12.get(OVERPASS + URLEncoder.encode(ql, "UTF-8"))).getJSONArray("elements");
                    for (int i = 0; i < els.length(); i++) {
                        JSONObject e = els.getJSONObject(i);
                        JSONObject tg = e.optJSONObject("tags");
                        Place p = new Place();
                        if (e.has("lat")) {
                            p.lat = e.getDouble("lat");
                            p.lon = e.getDouble("lon");
                        } else if (e.has("center")) {
                            p.lat = e.getJSONObject("center").getDouble("lat");
                            p.lon = e.getJSONObject("center").getDouble("lon");
                        } else {
                            continue;
                        }
                        String brand = tg == null ? "" : tg.optString("brand");
                        p.name = tg == null ? cat[0] : tg.optString("name", brand.length() > 0 ? brand : cat[0]);
                        p.desc = tg == null ? "" : (tg.optString("addr:street") + " " + tg.optString("addr:housenumber")).trim();
                        res.add(p);
                    }
                    Collections.sort(res, new Comparator<Place>() {
                        @Override
                        public int compare(Place a, Place b) {
                            return Double.compare(MapRoute.dist(la, lo, a.lat, a.lon), MapRoute.dist(la, lo, b.lat, b.lon));
                        }
                    });
                } catch (Throwable t) {
                    err = t.getMessage();
                }
                final String e = err;
                ui.post(new Runnable() {
                    @Override
                    public void run() {
                        if (g != searchGen) return;
                        show(res, e != null ? "Sin conexión: " + e : (res.isEmpty() ? "No hay " + cat[0].toLowerCase(Locale.getDefault()) + " a menos de 6 km" : cat[0] + " cerca de ti"));
                    }
                });
            }
        }, "overpass").start();
    }

    private void show(List<Place> res, String msg) {
        rows.clear();
        rows.addAll(res);
        status.setText(msg);
        adapter.notifyDataSetChanged();
    }

    private void showSaved() {
        rows.clear();
        List<Place> fav = load(K_FAV), rec = load(K_RECENT);
        if (!fav.isEmpty()) {
            rows.add("FAVORITOS");
            rows.addAll(fav);
        }
        if (!rec.isEmpty()) {
            rows.add("RECIENTES");
            rows.addAll(rec);
        }
        status.setText(rows.isEmpty() ? "Escribe un destino o elige una categoría. Mantén presionado un lugar para guardarlo." : "");
        adapter.notifyDataSetChanged();
    }

    // ------------------------------------------------------------ acciones

    private void go(Place p) {
        addTo(K_RECENT, p, 12);
        MapRoute.navigate(p.lat, p.lon, p.name);
        toast("Calculando ruta a " + p.name + "…");
        finish();
    }

    private void goSaved(String key, String label) {
        String s = Prefs.gets(key, "");
        if (s.length() == 0) {
            toast("Busca tu " + label.toLowerCase(Locale.getDefault()) + " y mantén presionado el resultado para guardarla");
            return;
        }
        try {
            go(Place.of(new JSONObject(s)));
        } catch (Throwable t) {
            toast("No se pudo leer " + label);
        }
    }

    private void save(final Place p) {
        final boolean isFav = indexOf(load(K_FAV), p) >= 0;
        String[] opts = {"Guardar como Casa", "Guardar como Trabajo", isFav ? "Quitar de favoritos" : "Agregar a favoritos"};
        new AlertDialog.Builder(this).setTitle(p.name).setItems(opts, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface d, int w) {
                try {
                    if (w == 0) { Prefs.put(K_HOME, p.json().toString()); toast("Casa guardada"); }
                    else if (w == 1) { Prefs.put(K_WORK, p.json().toString()); toast("Trabajo guardado"); }
                    else if (isFav) { remove(K_FAV, p); showSavedIfEmpty(); }
                    else { addTo(K_FAV, p, 30); toast("Agregado a favoritos"); }
                } catch (Throwable t) {
                    toast("No se pudo guardar");
                }
            }
        }).show();
    }

    private void showSavedIfEmpty() {
        if (input.getText().length() < 3) showSaved();
    }

    // ------------------------------------------------------------ almacenamiento

    private static List<Place> load(String key) {
        List<Place> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(Prefs.gets(key, "[]"));
            for (int i = 0; i < a.length(); i++) out.add(Place.of(a.getJSONObject(i)));
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void store(String key, List<Place> l) {
        try {
            JSONArray a = new JSONArray();
            for (Place p : l) a.put(p.json());
            Prefs.put(key, a.toString());
        } catch (Throwable ignored) {
        }
    }

    private static int indexOf(List<Place> l, Place p) {
        for (int i = 0; i < l.size(); i++) {
            Place q = l.get(i);
            if (Math.abs(q.lat - p.lat) < 1e-5 && Math.abs(q.lon - p.lon) < 1e-5) return i;
        }
        return -1;
    }

    private static void addTo(String key, Place p, int max) {
        List<Place> l = load(key);
        int i = indexOf(l, p);
        if (i >= 0) l.remove(i);
        l.add(0, p);
        while (l.size() > max) l.remove(l.size() - 1);
        store(key, l);
    }

    private static void remove(String key, Place p) {
        List<Place> l = load(key);
        int i = indexOf(l, p);
        if (i >= 0) l.remove(i);
        store(key, l);
    }

    // ------------------------------------------------------------ UI

    private final class Adapter extends BaseAdapter {
        @Override
        public int getCount() {
            return rows.size();
        }

        @Override
        public Object getItem(int i) {
            return rows.get(i);
        }

        @Override
        public long getItemId(int i) {
            return i;
        }

        @Override
        public boolean isEnabled(int i) {
            return rows.get(i) instanceof Place;
        }

        @Override
        public View getView(int i, View cv, ViewGroup parent) {
            Object o = rows.get(i);
            if (o instanceof String) {
                TextView h = new TextView(MapSearchActivity.this);
                h.setText((String) o);
                h.setTextColor(0xFF8D94A3);
                h.setTextSize(13);
                h.setTypeface(Typeface.DEFAULT_BOLD);
                h.setPadding(px(6), px(16), 0, px(6));
                return h;
            }
            Place p = (Place) o;
            LinearLayout row = new LinearLayout(MapSearchActivity.this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(px(16), px(12), px(16), px(12));
            row.setBackground(round(0xFF1A1E25, 12));
            TextView t = new TextView(MapSearchActivity.this);
            t.setText(p.name);
            t.setTextColor(Color.WHITE);
            t.setTextSize(19);
            t.setSingleLine(true);
            row.addView(t);
            TextView d = new TextView(MapSearchActivity.this);
            String dist = Double.isNaN(MapTiles.lat) ? "" : MapRoute.fmtDist(MapRoute.dist(MapTiles.lat, MapTiles.lon, p.lat, p.lon));
            d.setText(dist + (p.desc.length() > 0 ? (dist.length() > 0 ? " · " : "") + p.desc : ""));
            d.setTextColor(0xFF8D94A3);
            d.setTextSize(14);
            d.setSingleLine(true);
            row.addView(d);
            LinearLayout wrap = new LinearLayout(MapSearchActivity.this);
            wrap.setPadding(0, px(4), 0, px(4));
            wrap.addView(row, new LinearLayout.LayoutParams(-1, -2));
            return wrap;
        }
    }

    private void addChip(LinearLayout parent, String text, boolean accent, View.OnClickListener l) {
        TextView c = chip(text, accent);
        c.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, px(46));
        lp.rightMargin = px(10);
        parent.addView(c, lp);
    }

    private TextView chip(String text, boolean accent) {
        TextView c = new TextView(this);
        c.setText(text);
        c.setTextColor(Color.WHITE);
        c.setTextSize(16);
        c.setGravity(Gravity.CENTER);
        c.setPadding(px(18), 0, px(18), 0);
        c.setBackground(round(accent ? 0xFF2D5FD0 : 0xFF232833, 23));
        return c;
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

    private void hideKeyboard() {
        InputMethodManager im = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (im != null) im.hideSoftInputFromWindow(input.getWindowToken(), 0);
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
