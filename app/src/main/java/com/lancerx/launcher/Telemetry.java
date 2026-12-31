package com.lancerx.launcher;

import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;
import com.lancerx.launcher.gfx.CarRenderer;

public final class Telemetry {
    private static Context app;
    public static volatile long gpsAt;
    public static volatile float gpsKmh;
    private static boolean gpsOn;
    private static long lastSave;
    private static long lastT;
    private static LocationManager lm;
    private static ObdClient obd;
    public static volatile long obdAt;
    public static volatile boolean obdConnected;
    private static boolean started;
    public static volatile float tripFuelL;
    public static volatile float tripKm;
    public static volatile float obdKmh = Float.NaN;
    public static volatile float coolantC = Float.NaN;
    public static volatile float batteryV = Float.NaN;
    public static volatile String obdStatus = "OBD desactivado";
    /** Ubicación por red: solo para el mapa, y solo si el GPS no ha dado posición en 10 s. */
    private static final LocationListener netListener = new LocationListener() {
        @Override
        public void onLocationChanged(Location location) {
            if (SystemClock.elapsedRealtime() - Telemetry.gpsAt > 10000) {
                MapTiles.lat = location.getLatitude();
                MapTiles.lon = location.getLongitude();
            }
        }

        @Override
        public void onStatusChanged(String s, int i, android.os.Bundle b) {
        }

        @Override
        public void onProviderEnabled(String s) {
        }

        @Override
        public void onProviderDisabled(String s) {
        }
    };

    private static final LocationListener listener = new LocationListener() { // from class: com.lancerx.launcher.Telemetry.1
        private Location last;

        @Override // android.location.LocationListener
        public void onLocationChanged(Location location) {
            float f = CarRenderer.EXT_T;
            long elapsedRealtime = SystemClock.elapsedRealtime();
            float f2 = -1.0f;
            if (location.hasSpeed()) {
                f2 = location.getSpeed() * 3.6f;
            } else if (this.last != null) {
                float time = (location.getTime() - this.last.getTime()) / 1000.0f;
                if (time > CarRenderer.EXT_T) {
                    f2 = (location.distanceTo(this.last) / time) * 3.6f;
                }
            }
            if (f2 >= 1.5f) {
                f = f2;
            }
            Telemetry.gpsKmh = f;
            MapTiles.lat = location.getLatitude();
            MapTiles.lon = location.getLongitude();
            if (location.hasBearing() && f > 4.0f) {
                MapTiles.bearing = location.getBearing();
            }
            MapRoute.onLocation(location.getLatitude(), location.getLongitude());
            Telemetry.gpsAt = elapsedRealtime;
            if (Telemetry.lastT > 0) {
                float f3 = (elapsedRealtime - Telemetry.lastT) / 1000.0f;
                if (f3 < 5.0f && f > 2.0f) {
                    Telemetry.tripKm = ((f * f3) / 3600.0f) + Telemetry.tripKm;
                }
            }
            long unused = Telemetry.lastT = elapsedRealtime;
            this.last = location;
            if (elapsedRealtime - Telemetry.lastSave > 15000) {
                long unused2 = Telemetry.lastSave = elapsedRealtime;
                Telemetry.save();
            }
        }

        @Override // android.location.LocationListener
        public void onStatusChanged(String str, int i, Bundle bundle) {
        }

        @Override // android.location.LocationListener
        public void onProviderEnabled(String str) {
        }

        @Override // android.location.LocationListener
        public void onProviderDisabled(String str) {
        }
    };

    private Telemetry() {
    }

    public static void start(Context context) {
        app = context.getApplicationContext();
        if (!started) {
            started = true;
            tripKm = Prefs.getf(Prefs.TRIP_KM, CarRenderer.EXT_T);
            tripFuelL = Prefs.getf(Prefs.TRIP_L, CarRenderer.EXT_T);
            startGps();
            startObd();
            return;
        }
        startGps();
    }

    public static void stop() {
        started = false;
        save();
        if (lm != null && gpsOn) {
            try {
                lm.removeUpdates(listener);
            } catch (Throwable th) {
            }
            gpsOn = false;
        }
        if (obd != null) {
            obd.stop();
            obd = null;
        }
    }

    public static boolean hasLocationPermissionFor(Context context) {
        return context.checkCallingOrSelfPermission("android.permission.ACCESS_FINE_LOCATION") == 0;
    }

    public static boolean hasLocationPermission() {
        return app != null && app.checkCallingOrSelfPermission("android.permission.ACCESS_FINE_LOCATION") == 0;
    }

    public static void startGps() {
        if (!gpsOn && app != null && hasLocationPermission()) {
            try {
                lm = (LocationManager) app.getSystemService("location");
                if (lm.getAllProviders().contains("gps")) {
                    lm.requestLocationUpdates("gps", 1000L, CarRenderer.EXT_T, listener, Looper.getMainLooper());
                    gpsOn = true;
                }
                // Para el mapa: ubicación aproximada de inmediato (última conocida / red) mientras llega el GPS.
                for (String pr : new String[]{"gps", "network", "passive"}) {
                    try {
                        android.location.Location l = lm.getLastKnownLocation(pr);
                        if (l != null && Double.isNaN(MapTiles.lat)) {
                            MapTiles.lat = l.getLatitude();
                            MapTiles.lon = l.getLongitude();
                        }
                    } catch (Throwable ignored) {
                    }
                }
                if (lm.getAllProviders().contains("network")) {
                    lm.requestLocationUpdates("network", 5000L, 10.0f, netListener, Looper.getMainLooper());
                }
            } catch (Throwable th) {
                gpsOn = false;
            }
        }
    }

    public static void startObd() {
        if (obd != null) {
            obd.stop();
            obd = null;
        }
        obdConnected = false;
        if (app != null) {
            if (Prefs.getb(Prefs.OBD_ON, false)) {
                String sVar = Prefs.gets(Prefs.OBD_MAC, "");
                if (sVar.length() != 0) {
                    obd = new ObdClient(app, sVar);
                    obd.start();
                    return;
                } else {
                    obdStatus = "OBD: elige un adaptador en Ajustes";
                    return;
                }
            }
            obdStatus = "OBD desactivado";
        }
    }

    public static void stopObd() {
        if (obd != null) {
            obd.stop();
            obd = null;
        }
        obdConnected = false;
    }

    public static void resetTrip() {
        tripKm = CarRenderer.EXT_T;
        tripFuelL = CarRenderer.EXT_T;
        save();
    }

    public static void save() {
        if (Prefs.sp() != null) {
            Prefs.sp().edit().putFloat(Prefs.TRIP_KM, tripKm).putFloat(Prefs.TRIP_L, tripFuelL).apply();
        }
    }

    public static float speedKmh() {
        long elapsedRealtime = SystemClock.elapsedRealtime();
        return elapsedRealtime - gpsAt < 4000 ? gpsKmh : (Float.isNaN(obdKmh) || elapsedRealtime - obdAt >= 4000) ? CarRenderer.EXT_T : obdKmh;
    }

    public static float avgKmpl() {
        if (tripFuelL <= 0.05f || tripKm <= 0.2f) {
            return Float.NaN;
        }
        return tripKm / tripFuelL;
    }

    static void addFuel(float f) {
        tripFuelL += f;
    }
}
