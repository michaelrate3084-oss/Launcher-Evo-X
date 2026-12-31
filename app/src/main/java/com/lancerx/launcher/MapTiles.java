package com.lancerx.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.LruCache;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.zip.GZIPInputStream;
import org.json.JSONObject;

/**
 * Mapa ligero propio (sin librerías): mosaicos vectoriales de OpenFreeMap (datos © OpenStreetMap),
 * decodificados (formato Mapbox Vector Tile) y dibujados en un Canvas con estilo oscuro.
 *
 * - Descarga en un solo hilo, solo lo que se ve; caché en memoria (24 mosaicos ya convertidos a Path)
 *   y en disco (hasta ~600 archivos .pbf en la caché de la app).
 * - Se dibuja girado hacia donde va el auto (rumbo del GPS).
 */
public final class MapTiles {
    private static final String TILEJSON = "https://tiles.openfreemap.org/planet";
    private static final int SRC_MAX_Z = 14;
    private static final int MAX_DISK = 600;

    private static MapTiles inst;

    /** La instancia ya creada (o null si MainActivity aún no la creó). */
    public static MapTiles peek() {
        return inst;
    }

    public static synchronized MapTiles get(Context c) {
        if (inst == null) inst = new MapTiles(c.getApplicationContext());
        return inst;
    }

    /** Se llama (en cualquier hilo) cuando llega un mosaico nuevo, para redibujar. */
    public static volatile Runnable onUpdate;

    // ---- Posición (la actualiza Telemetry)
    public static volatile double lat = Double.NaN, lon = Double.NaN;
    public static volatile float bearing;

    private final File dir;
    private volatile String urlTemplate;
    private final LruCache<Long, Tile> mem = new LruCache<>(72);
    private final Set<Long> queued = new HashSet<>();
    private final LinkedList<Long> queue = new LinkedList<>();
    private final java.util.Map<Long, Long> failed = new java.util.HashMap<>();
    /** Estado visible en el mapa (vacío = todo bien). */
    private volatile String status = "Cargando mapa…";
    private Thread worker;

    // ---- Pinturas
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arrow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path tmp = new Path();
    private float shownBearing;

    private static final int BG = 0xFF1A1D23;
    private static final int WATER = 0xFF1B3047;
    private static final int PARK = 0xFF1D2820;
    private static final int BUILDING = 0xFF252931;
    private static final int[] ROAD_COL = {0xFF343944, 0xFF4A505C, 0xFF656C7A, 0xFF8A93A3, 0xFFC08445};
    private static final float[] ROAD_W = {1.6f, 2.4f, 3.6f, 4.8f, 6.0f};

    /** Mosaico ya convertido: Paths en coordenadas 0..extent. */
    private static final class Tile {
        float extent = 4096f;
        int z = 14;
        final Path water = new Path();
        final Path park = new Path();
        final Path building = new Path();
        final Path[] roads = {new Path(), new Path(), new Path(), new Path(), new Path()};
        // Nombres de calles: posición (coordenadas del mosaico), ángulo en grados y texto
        final List<float[]> labelPos = new ArrayList<>();
        final List<String> labelText = new ArrayList<>();
    }

    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint halo = new Paint(Paint.ANTI_ALIAS_FLAG);

    private MapTiles(Context c) {
        dir = new File(c.getCacheDir(), "map");
        dir.mkdirs();
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        fill.setStyle(Paint.Style.FILL);
        text.setColor(0xCCFFFFFF);
        text.setTextAlign(Paint.Align.RIGHT);
    }

    private static long key(int z, int x, int y) {
        return ((long) z << 50) | ((long) x << 25) | y;
    }

    // ------------------------------------------------------------------ dibujo

    // ---- Conversión lon/lat <-> mundo (0..1) en Mercator
    public static double mx(double lon) {
        return (lon + 180.0) / 360.0;
    }

    public static double my(double lat) {
        double rl = Math.toRadians(Math.max(-85.0, Math.min(85.0, lat)));
        return (1 - Math.log(Math.tan(rl) + 1 / Math.cos(rl)) / Math.PI) / 2;
    }

    public static double lonOf(double x) {
        return x * 360.0 - 180.0;
    }

    public static double latOf(double y) {
        return Math.toDegrees(Math.atan(Math.sinh(Math.PI * (1 - 2 * y))));
    }

    /** Mapa siguiendo al auto, girado hacia donde va (tema del launcher). */
    public void draw(Canvas c, RectF box, float zoom, float tilePx) {
        drawView(c, box, zoom, tilePx, Double.NaN, Double.NaN);
    }

    /**
     * @param cLat/cLon centro libre (norte arriba) o NaN para seguir al auto girando con el rumbo
     */
    public void drawView(Canvas c, RectF box, float zoom, float tilePx, double cLat, double cLon) {
        c.drawColor(BG);
        boolean follow = Double.isNaN(cLat);
        double la = lat, lo = lon;
        if (follow && Double.isNaN(la)) {
            text.setTextAlign(Paint.Align.CENTER);
            text.setTextSize(tilePx * 0.07f);
            c.drawText(Telemetry.hasLocationPermission() ? "Esperando ubicación…" : "Falta el permiso de ubicación", box.centerX(), box.centerY(), text);
            text.setTextAlign(Paint.Align.RIGHT);
            return;
        }
        double centerLat = follow ? la : cLat, centerLon = follow ? lo : cLon;
        int z = Math.max(1, Math.min(SRC_MAX_Z, (int) Math.floor(zoom)));
        float scale = (float) Math.pow(2, zoom - z) * tilePx;
        double n = Math.pow(2, z);
        double wx = mx(centerLon) * n;
        double wy = my(centerLat) * n;

        float d = ((bearing - shownBearing + 540f) % 360f) - 180f;
        shownBearing = (shownBearing + d * 0.35f + 360f) % 360f;
        float rot = follow ? shownBearing : 0f;

        float ax = box.centerX();
        float ay = follow ? box.top + box.height() * 0.62f : box.centerY();
        int tx0, tx1, ty0, ty1;
        if (rot == 0f) {
            tx0 = (int) Math.floor(wx + (box.left - ax) / scale);
            tx1 = (int) Math.floor(wx + (box.right - ax) / scale);
            ty0 = (int) Math.floor(wy + (box.top - ay) / scale);
            ty1 = (int) Math.floor(wy + (box.bottom - ay) / scale);
        } else {
            // Girado: radio hasta la esquina más lejana del ancla
            float dx = Math.max(ax - box.left, box.right - ax), dy = Math.max(ay - box.top, box.bottom - ay);
            float reach = (float) Math.hypot(dx, dy) / scale;
            tx0 = (int) Math.floor(wx - reach); tx1 = (int) Math.floor(wx + reach);
            ty0 = (int) Math.floor(wy - reach); ty1 = (int) Math.floor(wy + reach);
        }

        c.save();
        c.rotate(-rot, ax, ay);
        boolean missing = false;
        for (int pass = 0; pass < 3; pass++) {
            for (int ty = ty0; ty <= ty1; ty++) {
                for (int tx = tx0; tx <= tx1; tx++) {
                    if (ty < 0 || ty >= n) continue;
                    int x = (int) (((tx % (int) n) + n) % n);
                    float sxp = ax + (float) ((tx - wx) * scale);
                    float syp = ay + (float) ((ty - wy) * scale);
                    Tile t = pass == 0 ? tile(z, x, ty) : mem.get(key(z, x, ty));
                    if (t != null) {
                        drawTile(c, t, sxp, syp, scale, pass, zoom, tilePx, null);
                        continue;
                    }
                    if (pass == 0) missing = true;
                    // Mientras llega: dibujar un pedazo del mosaico de un nivel menor (más lejano) si ya está
                    for (int up = 1; up <= 4 && z - up >= 0; up++) {
                        Tile pt = mem.get(key(z - up, x >> up, ty >> up));
                        if (pt == null) continue;
                        int m = (1 << up) - 1;
                        float ps = scale * (1 << up);
                        clipR.set(sxp, syp, sxp + scale, syp + scale);
                        drawTile(c, pt, sxp - (x & m) * scale, syp - (ty & m) * scale, ps, pass, zoom, tilePx, clipR);
                        break;
                    }
                }
            }
        }
        float carX = ax, carY = ay;
        if (!Double.isNaN(la)) {
            carX = sx(lo, n, wx, ax, scale);
            carY = sy(la, n, wy, ay, scale);
        }
        if (zoom >= 14.5f) {
            label.setTextAlign(Paint.Align.CENTER);
            label.setColor(0xFFD7DBE3);
            label.setTextSize(tilePx * 0.047f);
            halo.setTextAlign(Paint.Align.CENTER);
            halo.setStyle(Paint.Style.STROKE);
            halo.setStrokeWidth(tilePx * 0.014f);
            halo.setColor(0xE6111317);
            halo.setTextSize(label.getTextSize());
            for (int ty = ty0; ty <= ty1; ty++) {
                for (int tx = tx0; tx <= tx1; tx++) {
                    if (ty < 0 || ty >= n) continue;
                    int x = (int) (((tx % (int) n) + n) % n);
                    Tile t = mem.get(key(z, x, ty));
                    if (t == null) continue;
                    float sxp = ax + (float) ((tx - wx) * scale);
                    float syp = ay + (float) ((ty - wy) * scale);
                    float k = scale / t.extent;
                    for (int i = 0; i < t.labelText.size(); i++) {
                        float[] lp = t.labelPos.get(i);
                        String nm = t.labelText.get(i);
                        float lenPx = lp[3] * k;
                        if (lenPx < label.measureText(nm) * 0.9f) continue;   // no cabe en el tramo
                        float lx = sxp + lp[0] * k, ly = syp + lp[1] * k;
                        // Mantener el texto derecho respecto a la pantalla
                        float a = lp[2] - rot;
                        while (a > 90f) a -= 180f;
                        while (a < -90f) a += 180f;
                        c.save();
                        c.translate(lx, ly);
                        c.rotate(a + rot);
                        float base = label.getTextSize() * 0.35f;
                        c.drawText(nm, 0, base, halo);
                        c.drawText(nm, 0, base, label);
                        c.restore();
                    }
                }
            }
        }
        drawRoute(c, carX, carY, wx, wy, n, scale, tilePx, ax, ay);
        c.restore();

        // Flecha del auto
        if (!Double.isNaN(la)) {
            float s = tilePx * 0.075f;
            c.save();
            c.rotate(follow ? 0f : shownBearing, carX, carY);
            tmp.reset();
            tmp.moveTo(carX, carY - s);
            tmp.lineTo(carX + s * 0.72f, carY + s * 0.75f);
            tmp.lineTo(carX, carY + s * 0.38f);
            tmp.lineTo(carX - s * 0.72f, carY + s * 0.75f);
            tmp.close();
            arrow.setStyle(Paint.Style.FILL);
            arrow.setColor(0x553D8BFF);
            c.drawCircle(carX, carY + s * 0.1f, s * 1.9f, arrow);
            arrow.setColor(0xFF3D8BFF);
            c.drawPath(tmp, arrow);
            arrow.setStyle(Paint.Style.STROKE);
            arrow.setStrokeWidth(s * 0.16f);
            arrow.setStrokeJoin(Paint.Join.ROUND);
            arrow.setColor(Color.WHITE);
            c.drawPath(tmp, arrow);
            c.restore();
        }

        text.setTextSize(tilePx * 0.04f);
        c.drawText("© OpenStreetMap · OpenFreeMap", box.right - tilePx * 0.05f, box.bottom - tilePx * 0.04f, text);
        String st = status;
        if (missing && st.length() > 0) {
            text.setTextAlign(Paint.Align.LEFT);
            c.drawText(st, box.left + tilePx * 0.08f, box.bottom - tilePx * 0.06f, text);
            text.setTextAlign(Paint.Align.RIGHT);
        }
        if (missing) kick();
    }

    private final RectF clipR = new RectF();

    /** Dibuja una pasada de un mosaico: 0 = áreas, 1 = borde de calles, 2 = calles. clip opcional. */
    private void drawTile(Canvas c, Tile t, float sxp, float syp, float size, int pass, float zoom, float tilePx, RectF clip) {
        float k = size / t.extent;
        c.save();
        if (clip != null) c.clipRect(clip);
        c.translate(sxp, syp);
        c.scale(k, k);
        if (pass == 0) {
            fill.setColor(WATER); c.drawPath(t.water, fill);
            fill.setColor(PARK); c.drawPath(t.park, fill);
            if (zoom >= 15.5f) { fill.setColor(BUILDING); c.drawPath(t.building, fill); }
        } else {
            float zw = zoom >= 16 ? 1.3f : (zoom < 13 ? 0.7f : 1f);
            for (int r = 0; r < 5; r++) {
                if (t.roads[r].isEmpty()) continue;
                float w = ROAD_W[r] * tilePx / 256f * zw;
                stroke.setStrokeWidth((pass == 1 ? w + 1.6f * tilePx / 256f : w) / k);
                stroke.setColor(pass == 1 ? 0xFF111317 : ROAD_COL[r]);
                c.drawPath(t.roads[r], stroke);
            }
        }
        c.restore();
    }

    private final Paint routePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path routePath = new Path();

    private float sx(double lon, double n, double wx, float ax, float scale) {
        return ax + (float) (((lon + 180.0) / 360.0 * n - wx) * scale);
    }

    private float sy(double lat, double n, double wy, float ay, float scale) {
        double rl = Math.toRadians(lat);
        return ay + (float) (((1 - Math.log(Math.tan(rl) + 1 / Math.cos(rl)) / Math.PI) / 2 * n - wy) * scale);
    }

    /** Ruta restante (azul con borde) y bandera de destino; se dibuja girada junto con el mapa. */
    private void drawRoute(Canvas c, float carX, float carY, double wx, double wy, double n, float scale, float tilePx, float ax, float ay) {
        MapRoute.Route r = MapRoute.route;
        if (r == null) return;
        routePath.reset();
        int from = Math.max(0, MapRoute.progressIdx);
        routePath.moveTo(carX, carY);
        for (int i = from; i < r.lat.length; i++) {
            routePath.lineTo(sx(r.lon[i], n, wx, ax, scale), sy(r.lat[i], n, wy, ay, scale));
        }
        routePaint.setStyle(Paint.Style.STROKE);
        routePaint.setStrokeCap(Paint.Cap.ROUND);
        routePaint.setStrokeJoin(Paint.Join.ROUND);
        routePaint.setStrokeWidth(tilePx * 0.055f);
        routePaint.setColor(0xFF12305E);
        c.drawPath(routePath, routePaint);
        routePaint.setStrokeWidth(tilePx * 0.036f);
        routePaint.setColor(0xFF3D8BFF);
        c.drawPath(routePath, routePaint);
        // Destino
        float dx = sx(r.destLon, n, wx, ax, scale), dy = sy(r.destLat, n, wy, ay, scale);
        routePaint.setStyle(Paint.Style.FILL);
        routePaint.setColor(0xFFE5393B);
        c.drawCircle(dx, dy, tilePx * 0.045f, routePaint);
        routePaint.setColor(Color.WHITE);
        c.drawCircle(dx, dy, tilePx * 0.018f, routePaint);
    }

    // ------------------------------------------------------------- mosaicos

    private Tile tile(int z, int x, int y) {
        long k = key(z, x, y);
        Tile t = mem.get(k);
        if (t != null) return t;
        synchronized (queue) {
            Long fAt = failed.get(k);
            if (fAt != null && SystemClock.elapsedRealtime() - fAt > 15000) { failed.remove(k); fAt = null; }
            if (!queued.contains(k) && fAt == null) {
                queued.add(k);
                queue.addFirst(k);   // lo más reciente primero
                while (queue.size() > 60) queued.remove(queue.removeLast());
            }
        }
        // Mientras llega: usar el padre (un nivel menos) si está en memoria
        return null;
    }

    private synchronized void kick() {
        if (worker != null && worker.isAlive()) {
            synchronized (queue) { queue.notifyAll(); }
            return;
        }
        worker = new Thread(new Runnable() {
            @Override
            public void run() {
                loop();
            }
        }, "map-tiles");
        worker.setPriority(Thread.MIN_PRIORITY);
        worker.start();
    }

    private void loop() {
        long idleSince = SystemClock.elapsedRealtime();
        while (true) {
            Long k;
            synchronized (queue) {
                k = queue.poll();
                if (k == null) {
                    if (SystemClock.elapsedRealtime() - idleSince > 20000) return; // se duerme sin trabajo
                    try { queue.wait(2000); } catch (InterruptedException e) { return; }
                    continue;
                }
            }
            idleSince = SystemClock.elapsedRealtime();
            int z = (int) (k >> 50), x = (int) ((k >> 25) & 0x1FFFFFF), y = (int) (k & 0x1FFFFFF);
            try {
                byte[] data = load(z, x, y);
                Tile t = parse(data, z);
                mem.put(k, t);
                status = "";
                Runnable r = onUpdate;
                if (r != null) r.run();
            } catch (Throwable e) {
                synchronized (queue) { failed.put(k, SystemClock.elapsedRealtime()); }
                status = "Sin mapa: " + e.getMessage() + " (reintentando)";
                SystemClock.sleep(500);
            } finally {
                synchronized (queue) { queued.remove(k); }
            }
        }
    }

    private byte[] load(int z, int x, int y) throws Exception {
        File f = new File(dir, z + "_" + x + "_" + y + ".pbf");
        if (f.exists() && f.length() > 0) {
            return unzip(readAll(new FileInputStream(f)));
        }
        if (urlTemplate == null) {
            JSONObject j = new JSONObject(Tls12.get(TILEJSON));
            urlTemplate = j.getJSONArray("tiles").getString(0);
        }
        String u = urlTemplate.replace("{z}", String.valueOf(z)).replace("{x}", String.valueOf(x)).replace("{y}", String.valueOf(y));
        HttpURLConnection con = Tls12.open(u);
        con.setRequestProperty("User-Agent", "EvoXLauncher (github.com/michaelrate3084-oss/Launcher-Evo-X)");
        con.setConnectTimeout(8000);
        con.setReadTimeout(15000);
        byte[] raw;
        try {
            if (con.getResponseCode() != 200) throw new Exception("HTTP " + con.getResponseCode());
            raw = readAll(con.getInputStream());
        } finally {
            con.disconnect();
        }
        FileOutputStream fo = new FileOutputStream(f);
        try { fo.write(raw); } finally { fo.close(); }
        prune();
        return unzip(raw);
    }

    private void prune() {
        File[] fs = dir.listFiles();
        if (fs == null || fs.length <= MAX_DISK) return;
        java.util.Arrays.sort(fs, new java.util.Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                return Long.compare(a.lastModified(), b.lastModified());
            }
        });
        for (int i = 0; i < fs.length - MAX_DISK; i++) fs[i].delete();
    }

    private static byte[] readAll(InputStream in) throws Exception {
        try {
            ByteArrayOutputStream bo = new ByteArrayOutputStream(32768);
            byte[] b = new byte[16384];
            int r;
            while ((r = in.read(b)) > 0) bo.write(b, 0, r);
            return bo.toByteArray();
        } finally {
            in.close();
        }
    }

    /** Los .pbf pueden venir comprimidos con gzip. */
    private static byte[] unzip(byte[] b) throws Exception {
        if (b.length > 2 && (b[0] & 0xFF) == 0x1F && (b[1] & 0xFF) == 0x8B) {
            return readAll(new GZIPInputStream(new java.io.ByteArrayInputStream(b)));
        }
        return b;
    }

    // --------------------------------------------- Mapbox Vector Tile (protobuf)

    private static final class Pb {
        final byte[] b;
        int p;
        final int end;

        Pb(byte[] b, int p, int end) { this.b = b; this.p = p; this.end = end; }

        boolean more() { return p < end; }

        long varint() {
            long r = 0;
            int s = 0;
            while (true) {
                int x = b[p++] & 0xFF;
                r |= (long) (x & 0x7F) << s;
                if (x < 0x80) return r;
                s += 7;
            }
        }

        void skip(int wire) {
            switch (wire) {
                case 0: varint(); break;
                case 1: p += 8; break;
                case 2: p += (int) varint(); break;
                case 5: p += 4; break;
                default: throw new IllegalStateException("wire " + wire);
            }
        }

        Pb sub() {
            int len = (int) varint();
            Pb s = new Pb(b, p, p + len);
            p += len;
            return s;
        }

        String str() {
            int len = (int) varint();
            String s = new String(b, p, len, java.nio.charset.Charset.forName("UTF-8"));
            p += len;
            return s;
        }
    }

    private static Tile parse(byte[] data, int z) {
        Tile t = new Tile();
        t.z = z;
        Pb pb = new Pb(data, 0, data.length);
        while (pb.more()) {
            long tag = pb.varint();
            if ((tag >> 3) == 3 && (tag & 7) == 2) {
                parseLayer(pb.sub(), t);
            } else {
                pb.skip((int) (tag & 7));
            }
        }
        return t;
    }

    private static void parseLayer(Pb pb, Tile t) {
        String name = null;
        List<String> keys = new ArrayList<>();
        List<String> vals = new ArrayList<>();
        List<Pb> feats = new ArrayList<>();
        int extent = 4096;
        while (pb.more()) {
            long tag = pb.varint();
            int f = (int) (tag >> 3), w = (int) (tag & 7);
            if (f == 1 && w == 2) name = pb.str();
            else if (f == 2 && w == 2) feats.add(pb.sub());
            else if (f == 3 && w == 2) keys.add(pb.str());
            else if (f == 4 && w == 2) vals.add(value(pb.sub()));
            else if (f == 5 && w == 0) extent = (int) pb.varint();
            else pb.skip(w);
        }
        if (name == null) return;
        t.extent = extent;
        int kind;
        switch (name) {
            case "water": kind = 0; break;
            case "park": kind = 1; break;
            case "landcover": kind = 2; break;   // solo bosque/pasto como parque
            case "building": kind = 3; break;
            case "transportation": kind = 4; break;
            case "transportation_name": kind = 5; break;
            default: return;
        }
        int classKey = keys.indexOf("class");
        int nameKey = keys.indexOf("name:es") >= 0 ? keys.indexOf("name:es") : keys.indexOf("name");
        int nameKey2 = keys.indexOf("name");
        for (Pb fe : feats) {
            String cls = null;
            String nm = null, nm2 = null;
            Pb geom = null;
            while (fe.more()) {
                long tag = fe.varint();
                int f = (int) (tag >> 3), w = (int) (tag & 7);
                if (f == 2 && w == 2) {
                    Pb tg = fe.sub();
                    while (tg.more()) {
                        int kk = (int) tg.varint();
                        int vv = (int) tg.varint();
                        if (kk == classKey && vv < vals.size()) cls = vals.get(vv);
                        if (kk == nameKey && vv < vals.size()) nm = vals.get(vv);
                        if (kk == nameKey2 && vv < vals.size()) nm2 = vals.get(vv);
                    }
                } else if (f == 4 && w == 2) {
                    geom = fe.sub();
                } else {
                    fe.skip(w);
                }
            }
            if (geom == null) continue;
            if (kind == 5) {
                String n = nm != null && nm.length() > 0 ? nm : nm2;
                if (n != null && n.length() > 0 && t.labelText.size() < 40 && !t.labelText.contains(n)) {
                    float[] lp = labelSpot(geom);
                    if (lp != null) {
                        t.labelPos.add(lp);
                        t.labelText.add(n);
                    }
                }
                continue;
            }
            Path target;
            boolean close = true;
            switch (kind) {
                case 0: target = t.water; break;
                case 1: target = t.park; break;
                case 2:
                    if (!"wood".equals(cls) && !"grass".equals(cls)) continue;
                    target = t.park;
                    break;
                case 3:
                    if (t.z < 14) continue;   // edificios solo de cerca
                    target = t.building;
                    break;
                default:
                    close = false;
                    int rank = roadRank(cls);
                    // De lejos, solo las calles importantes (más ligero y legible)
                    if ((t.z <= 12 && rank == 0) || (t.z <= 10 && rank <= 1)) continue;
                    target = t.roads[rank];
                    if (target == null) continue;
                    break;
            }
            geometry(geom, target, close);
        }
    }

    private static int roadRank(String cls) {
        if (cls == null) return 0;
        switch (cls) {
            case "motorway": return 4;
            case "trunk": case "primary": return 3;
            case "secondary": case "tertiary": return 2;
            case "minor": return 1;
            default: return 0;   // service, track, path…
        }
    }

    private static String value(Pb pb) {
        String s = "";
        while (pb.more()) {
            long tag = pb.varint();
            if ((tag >> 3) == 1 && (tag & 7) == 2) s = pb.str();
            else pb.skip((int) (tag & 7));
        }
        return s;
    }

    /** Punto medio y ángulo del tramo más largo de una línea (donde cabe mejor el nombre). */
    private static float[] labelSpot(Pb g) {
        int x = 0, y = 0, px = 0, py = 0;
        boolean has = false;
        float best = 0;
        float[] out = null;
        while (g.more()) {
            int ci = (int) g.varint();
            int cmd = ci & 7, cnt = ci >> 3;
            if (cmd == 7) continue;
            for (int i = 0; i < cnt; i++) {
                int dx = (int) g.varint(), dy = (int) g.varint();
                x += (dx >>> 1) ^ -(dx & 1);
                y += (dy >>> 1) ^ -(dy & 1);
                if (cmd == 2 && has) {
                    float len = (float) Math.hypot(x - px, y - py);
                    if (len > best) {
                        best = len;
                        out = new float[]{(x + px) / 2f, (y + py) / 2f, (float) Math.toDegrees(Math.atan2(y - py, x - px)), len};
                    }
                }
                px = x;
                py = y;
                has = true;
            }
        }
        return out;
    }

    private static void geometry(Pb g, Path out, boolean polygon) {
        int x = 0, y = 0;
        while (g.more()) {
            int ci = (int) g.varint();
            int cmd = ci & 7, cnt = ci >> 3;
            if (cmd == 7) {
                if (polygon) out.close();
                continue;
            }
            for (int i = 0; i < cnt; i++) {
                int dx = (int) g.varint(), dy = (int) g.varint();
                x += (dx >>> 1) ^ -(dx & 1);
                y += (dy >>> 1) ^ -(dy & 1);
                if (cmd == 1) out.moveTo(x, y);
                else out.lineTo(x, y);
            }
        }
    }
}
