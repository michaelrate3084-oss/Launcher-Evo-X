package com.lancerx.launcher;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Navegación: ruta en auto con OSRM (servidor público de OpenStreetMap), avance sobre la ruta,
 * siguiente indicación en español, recálculo si te sales y avisos por voz.
 */
public final class MapRoute {
    private static final String OSRM = "https://routing.openstreetmap.de/routed-car/route/v1/driving/";
    private static final String UA = "EvoXLauncher (github.com/michaelrate3084-oss/Launcher-Evo-X)";

    /** Paso de la ruta: dónde empieza la maniobra y qué hacer. */
    public static final class Step {
        public double lat, lon;
        public double atM;          // distancia desde el inicio de la ruta
        public String text;         // "Gira a la derecha en Av. Juárez"
        public String icon;         // left, right, straight, uturn, arrive, slight-left…
    }

    public static final class Route {
        public double[] lat, lon;
        public double[] cum;        // distancia acumulada por punto
        public final List<Step> steps = new ArrayList<>();
        public double totalM, totalS;
        public String destName;
        public double destLat, destLon;
    }

    // ---- Estado público (lo leen el mapa y el tema)
    public static volatile Route route;
    public static volatile boolean computing;
    public static volatile String error = "";
    public static volatile double remainM, remainS;
    public static volatile double nextM;          // distancia a la siguiente maniobra
    public static volatile Step next;
    public static volatile int progressIdx;       // índice del punto de la ruta más cercano

    private static Context app;
    private static TextToSpeech tts;
    private static boolean ttsOk;
    private static int offCount;
    private static long lastReroute;
    private static Step spokenFar, spokenNear;
    private static final Handler ui = new Handler(Looper.getMainLooper());

    private MapRoute() {
    }

    public static void init(Context c) {
        app = c.getApplicationContext();
    }

    public static boolean active() {
        return route != null;
    }

    public static void clear() {
        route = null;
        next = null;
        error = "";
        spokenFar = spokenNear = null;
        changed();
    }

    private static void changed() {
        Runnable r = MapTiles.onUpdate;
        if (r != null) r.run();
    }

    /** Calcula la ruta desde la posición actual hasta el destino. */
    public static void navigate(final double toLat, final double toLon, final String name) {
        final double la = MapTiles.lat, lo = MapTiles.lon;
        if (Double.isNaN(la)) {
            error = "Aún no hay ubicación";
            changed();
            return;
        }
        computing = true;
        error = "";
        changed();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Route r = fetch(la, lo, toLat, toLon);
                    r.destName = name;
                    r.destLat = toLat;
                    r.destLon = toLon;
                    route = r;
                    progressIdx = 0;
                    offCount = 0;
                    spokenFar = spokenNear = null;
                    update(la, lo);
                    say("Ruta a " + name + ". " + fmtDist(r.totalM) + ", " + fmtTime(r.totalS) + ".");
                } catch (Throwable t) {
                    error = "No se pudo calcular la ruta: " + t.getMessage();
                } finally {
                    computing = false;
                    changed();
                }
            }
        }, "route").start();
    }

    private static Route fetch(double la, double lo, double tla, double tlo) throws Exception {
        String url = String.format(Locale.US, "%s%.6f,%.6f;%.6f,%.6f?overview=full&geometries=geojson&steps=true",
                OSRM, lo, la, tlo, tla);
        java.net.HttpURLConnection con = Tls12.open(url);
        con.setRequestProperty("User-Agent", UA);
        con.setConnectTimeout(10000);
        con.setReadTimeout(20000);
        String body;
        try {
            if (con.getResponseCode() != 200) throw new Exception("HTTP " + con.getResponseCode());
            java.io.InputStream in = con.getInputStream();
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            byte[] b = new byte[8192];
            int n;
            while ((n = in.read(b)) > 0) bo.write(b, 0, n);
            in.close();
            body = bo.toString("UTF-8");
        } finally {
            con.disconnect();
        }
        JSONObject j = new JSONObject(body);
        if (!"Ok".equals(j.optString("code"))) throw new Exception(j.optString("message", j.optString("code")));
        JSONObject rt = j.getJSONArray("routes").getJSONObject(0);
        Route r = new Route();
        r.totalM = rt.getDouble("distance");
        r.totalS = rt.getDouble("duration");
        JSONArray co = rt.getJSONObject("geometry").getJSONArray("coordinates");
        int n = co.length();
        r.lat = new double[n];
        r.lon = new double[n];
        r.cum = new double[n];
        for (int i = 0; i < n; i++) {
            JSONArray p = co.getJSONArray(i);
            r.lon[i] = p.getDouble(0);
            r.lat[i] = p.getDouble(1);
            if (i > 0) r.cum[i] = r.cum[i - 1] + dist(r.lat[i - 1], r.lon[i - 1], r.lat[i], r.lon[i]);
        }
        double at = 0;
        JSONArray legs = rt.getJSONArray("legs");
        for (int l = 0; l < legs.length(); l++) {
            JSONArray steps = legs.getJSONObject(l).getJSONArray("steps");
            for (int s = 0; s < steps.length(); s++) {
                JSONObject st = steps.getJSONObject(s);
                JSONObject m = st.getJSONObject("maneuver");
                JSONArray loc = m.getJSONArray("location");
                Step x = new Step();
                x.lon = loc.getDouble(0);
                x.lat = loc.getDouble(1);
                x.atM = at;
                String type = m.optString("type");
                String mod = m.optString("modifier", "");
                String road = st.optString("name", "");
                if (road.length() == 0) road = st.optString("ref", "");
                x.text = phrase(type, mod, road, m.optInt("exit", 0));
                x.icon = "arrive".equals(type) ? "arrive" : (mod.length() > 0 ? mod : "straight");
                if (!"depart".equals(type)) r.steps.add(x);
                at += st.getDouble("distance");
            }
        }
        return r;
    }

    private static String phrase(String type, String mod, String road, int exit) {
        String dir;
        switch (mod) {
            case "left": dir = "Gira a la izquierda"; break;
            case "right": dir = "Gira a la derecha"; break;
            case "slight left": dir = "Mantente a la izquierda"; break;
            case "slight right": dir = "Mantente a la derecha"; break;
            case "sharp left": dir = "Gira cerrado a la izquierda"; break;
            case "sharp right": dir = "Gira cerrado a la derecha"; break;
            case "uturn": dir = "Da vuelta en U"; break;
            default: dir = "Continúa derecho"; break;
        }
        String en = road.length() > 0 ? " en " + road : "";
        switch (type) {
            case "arrive": return "Llegaste a tu destino";
            case "roundabout":
            case "rotary":
                return "En la glorieta, toma la " + (exit > 0 ? exit + "ª salida" : "salida") + en;
            case "merge": return "Incorpórate" + en;
            case "on ramp": return "Toma la entrada" + en;
            case "off ramp": return "Toma la salida" + en;
            case "fork": return (mod.contains("left") ? "En la bifurcación, mantente a la izquierda" : "En la bifurcación, mantente a la derecha") + en;
            case "end of road": return dir + " al final de la calle" + en;
            case "new name":
            case "continue": return "Continúa" + en;
            default: return dir + en;
        }
    }

    /** Cada fix de ubicación (desde Telemetry). */
    public static void onLocation(double la, double lo) {
        Route r = route;
        if (r == null) return;
        update(la, lo);
        changed();
    }

    private static void update(double la, double lo) {
        Route r = route;
        if (r == null) return;
        // Punto más cercano, buscando cerca del último (la ruta avanza)
        int best = progressIdx;
        double bestD = Double.MAX_VALUE;
        int from = Math.max(0, progressIdx - 5), to = Math.min(r.lat.length - 1, progressIdx + 400);
        for (int i = from; i <= to; i++) {
            double d = dist(la, lo, r.lat[i], r.lon[i]);
            if (d < bestD) { bestD = d; best = i; }
        }
        progressIdx = best;
        double done = r.cum[best];
        remainM = Math.max(0, r.totalM - done);
        remainS = r.totalM > 0 ? r.totalS * remainM / r.totalM : 0;

        Step nx = null;
        for (Step s : r.steps) {
            if (s.atM > done + 5) { nx = s; break; }
        }
        if (nx == null && !r.steps.isEmpty()) nx = r.steps.get(r.steps.size() - 1);
        next = nx;
        nextM = nx == null ? 0 : Math.max(0, nx.atM - done);

        // Llegada
        if (dist(la, lo, r.destLat, r.destLon) < 35) {
            say("Llegaste a " + r.destName);
            route = null;
            next = null;
            return;
        }
        // Avisos por voz
        if (nx != null) {
            if (nextM < 600 && nextM > 150 && spokenFar != nx) {
                spokenFar = nx;
                say("En " + fmtDist(nextM) + ", " + nx.text);
            } else if (nextM <= 70 && spokenNear != nx) {
                spokenNear = nx;
                say(nx.text);
            }
        }
        // Fuera de ruta: recalcular
        if (bestD > 60) {
            if (++offCount >= 3 && SystemClock.elapsedRealtime() - lastReroute > 15000) {
                lastReroute = SystemClock.elapsedRealtime();
                offCount = 0;
                say("Recalculando");
                navigate(r.destLat, r.destLon, r.destName);
            }
        } else {
            offCount = 0;
        }
    }

    // ------------------------------------------------------------- voz

    private static void say(final String s) {
        if (app == null || !Prefs.getb(Prefs.NAV_VOICE, true)) return;
        ui.post(new Runnable() {
            @Override
            public void run() {
                if (tts == null) {
                    tts = new TextToSpeech(app, new TextToSpeech.OnInitListener() {
                        @Override
                        public void onInit(int status) {
                            ttsOk = status == TextToSpeech.SUCCESS;
                            if (ttsOk) {
                                tts.setLanguage(new Locale("es", "MX"));
                                speakNow(s);
                            }
                        }
                    });
                } else if (ttsOk) {
                    speakNow(s);
                }
            }
        });
    }

    @SuppressWarnings("deprecation")
    private static void speakNow(String s) {
        try {
            tts.speak(s, TextToSpeech.QUEUE_FLUSH, null);
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------- util

    public static double dist(double la1, double lo1, double la2, double lo2) {
        double r = 6371000.0;
        double dLa = Math.toRadians(la2 - la1), dLo = Math.toRadians(lo2 - lo1);
        double a = Math.sin(dLa / 2) * Math.sin(dLa / 2)
                + Math.cos(Math.toRadians(la1)) * Math.cos(Math.toRadians(la2)) * Math.sin(dLo / 2) * Math.sin(dLo / 2);
        return 2 * r * Math.asin(Math.min(1, Math.sqrt(a)));
    }

    public static String fmtDist(double m) {
        if (m >= 1000) return String.format(Locale.US, m >= 10000 ? "%.0f km" : "%.1f km", m / 1000.0);
        return (Math.round(m / 10.0) * 10) + " m";
    }

    public static String fmtTime(double s) {
        int min = (int) Math.round(s / 60.0);
        if (min < 60) return Math.max(1, min) + " min";
        return (min / 60) + " h " + (min % 60) + " min";
    }

    /** Hora estimada de llegada, "18:42". */
    public static String eta() {
        long t = System.currentTimeMillis() + (long) (remainS * 1000);
        return new java.text.SimpleDateFormat("HH:mm", Locale.getDefault()).format(new java.util.Date(t));
    }
}
