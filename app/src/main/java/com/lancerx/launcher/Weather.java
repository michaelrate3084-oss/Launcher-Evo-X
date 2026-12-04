package com.lancerx.launcher;

import android.content.Context;
import android.location.Location;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import com.lancerx.launcher.gfx.ObdUi;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.URLEncoder;
import java.net.UnknownHostException;
import java.security.cert.CertificateException;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import javax.net.ssl.SSLException;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class Weather {
    private static volatile boolean busy;
    public static volatile long updatedAt;
    public static volatile float tempC = Float.NaN;
    public static volatile int code = -1;
    public static volatile boolean isDay = true;
    public static volatile String city = "";
    public static volatile String status = "Todavía no se ha intentado";
    public static volatile String shortErr = "Cargando…";

    public interface Callback {
        void onWeather();
    }

    private Weather() {
    }

    public static void refresh(Context context, final Callback callback) {
        if (!busy) {
            busy = true;
            final Context applicationContext = context.getApplicationContext();
            new Thread(new Runnable() { // from class: com.lancerx.launcher.Weather.1
                @Override // java.lang.Runnable
                public void run() {
                    double fVar;
                    double fVar2;
                    String sVar;
                    String str;
                    try {
                        try {
                            Location lastKnown = Prefs.getb(Prefs.W_MANUAL, false) ? null : Weather.lastKnown(applicationContext);
                            if (lastKnown != null) {
                                fVar = lastKnown.getLatitude();
                                fVar2 = lastKnown.getLongitude();
                                sVar = Weather.reverseName(fVar, fVar2);
                            } else {
                                fVar = Prefs.getf(Prefs.W_LAT, 20.6597f);
                                fVar2 = Prefs.getf(Prefs.W_LON, -103.3496f);
                                sVar = Prefs.gets(Prefs.W_CITY, "Guadalajara");
                            }
                            String format = String.format(Locale.US, "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,weather_code,is_day&timezone=auto", Double.valueOf(fVar), Double.valueOf(fVar2));
                            try {
                                str = Tls12.get(format);
                            } catch (SSLException e) {
                                str = Tls12.get(format.replace("https://", "http://"));
                            }
                            JSONObject jSONObject = new JSONObject(str).getJSONObject("current");
                            Weather.tempC = (float) jSONObject.getDouble("temperature_2m");
                            Weather.code = jSONObject.getInt("weather_code");
                            Weather.isDay = jSONObject.optInt("is_day", 1) == 1;
                            if (sVar == null) {
                                sVar = "";
                            }
                            Weather.city = sVar;
                            Weather.updatedAt = System.currentTimeMillis();
                            Weather.status = "OK · " + Weather.city + " · " + Math.round(Weather.tempC) + "°C · " + new Date();
                            Weather.shortErr = "";
                            boolean unused = Weather.busy = false;
                            if (callback != null) {
                                callback.onWeather();
                            }
                        } catch (Throwable th) {
                            Weather.classify(applicationContext, th);
                            boolean unused2 = Weather.busy = false;
                            if (callback != null) {
                                callback.onWeather();
                            }
                        }
                    } catch (Throwable th2) {
                        boolean unused3 = Weather.busy = false;
                        if (callback != null) {
                            callback.onWeather();
                        }
                        throw th2;
                    }
                }
            }, "weather").start();
        }
    }

    public static void classify(Context context, Throwable th) {
        String str;
        String date = new Date().toString();
        if (th instanceof UnknownHostException) {
            shortErr = "Sin internet";
            status = "Sin internet o DNS: la unidad no resuelve api.open-meteo.com. Conéctala a WiFi/datos.";
        } else if ((th instanceof SSLException) || (th instanceof CertificateException)) {
            shortErr = "Revisa fecha/hora";
            status = "Error de seguridad (TLS). Casi siempre es la fecha/hora de la unidad mal puesta. Hora actual de la unidad: " + date;
        } else if ((th instanceof SocketTimeoutException) || (th instanceof ConnectException)) {
            shortErr = "Sin respuesta";
            status = "La conexión a internet no responde (tiempo agotado). ¿La red tiene salida a internet?";
        } else if (th instanceof JSONException) {
            shortErr = "Respuesta inválida";
            status = "El servidor respondió algo inesperado: " + th.getMessage();
        } else {
            shortErr = "Error de red";
            status = th.getClass().getSimpleName() + ": " + th.getMessage();
        }
        try {
            NetworkInfo activeNetworkInfo = ((ConnectivityManager) context.getSystemService("connectivity")).getActiveNetworkInfo();
            StringBuilder append = new StringBuilder().append(status).append("\nRed activa: ");
            if (activeNetworkInfo == null) {
                str = "NINGUNA";
            } else {
                str = activeNetworkInfo.getTypeName() + (activeNetworkInfo.isConnected() ? " (conectada)" : " (sin conexión)");
            }
            status = append.append(str).toString();
        } catch (Throwable th2) {
        }
    }

    public static Location lastKnown(Context context) {
        if (context.checkCallingOrSelfPermission("android.permission.ACCESS_FINE_LOCATION") != 0 && context.checkCallingOrSelfPermission("android.permission.ACCESS_COARSE_LOCATION") != 0) {
            return null;
        }
        try {
            LocationManager locationManager = (LocationManager) context.getSystemService("location");
            Iterator<String> it = locationManager.getProviders(true).iterator();
            Location location = null;
            while (it.hasNext()) {
                Location lastKnownLocation = locationManager.getLastKnownLocation(it.next());
                if (lastKnownLocation == null || (location != null && lastKnownLocation.getTime() <= location.getTime())) {
                    lastKnownLocation = location;
                }
                location = lastKnownLocation;
            }
            return location;
        } catch (Throwable th) {
            return null;
        }
    }

    public static String reverseName(double d, double d2) {
        String optString = "";
        try {
            JSONObject jSONObject = new JSONObject(Tls12.get(String.format(Locale.US, "https://api.bigdatacloud.net/data/reverse-geocode-client?latitude=%.4f&longitude=%.4f&localityLanguage=es", Double.valueOf(d), Double.valueOf(d2))));
            optString = jSONObject.optString("city", "");
            if (optString.length() == 0) {
                optString = jSONObject.optString("locality", "");
            }
        } catch (Throwable th) {
        }
        return optString.length() > 0 ? optString : "Ubicación actual";
    }

    public static String[] geocode(String str) {
        try {
            JSONArray optJSONArray = new JSONObject(Tls12.get("https://geocoding-api.open-meteo.com/v1/search?count=1&language=es&format=json&name=" + URLEncoder.encode(str, "UTF-8"))).optJSONArray("results");
            if (optJSONArray == null || optJSONArray.length() == 0) {
                return null;
            }
            JSONObject jSONObject = optJSONArray.getJSONObject(0);
            return new String[]{jSONObject.getString("name"), String.valueOf(jSONObject.getDouble("latitude")), String.valueOf(jSONObject.getDouble("longitude"))};
        } catch (Throwable th) {
            return null;
        }
    }

    public static String describe(int i, boolean z) {
        switch (i) {
            case ObdUi.TAB_PANEL /* 0 */:
                return z ? "Soleado" : "Despejado";
            case ObdUi.TAB_SENSORS /* 1 */:
                return z ? "Mayormente soleado" : "Mayormente despejado";
            case ObdUi.TAB_FAULTS /* 2 */:
                return "Parcialmente nublado";
            case ObdUi.TAB_CHARTS /* 3 */:
                return "Nublado";
            case 45:
            case 48:
                return "Niebla";
            case 51:
            case 53:
            case 55:
            case 56:
            case 57:
                return "Llovizna";
            case 61:
            case 63:
            case 65:
            case 66:
            case 67:
                return "Lluvia";
            case 71:
            case 73:
            case 75:
            case 77:
            case 85:
            case 86:
                return "Nieve";
            case 80:
            case 81:
            case 82:
                return "Chubascos";
            case 95:
            case 96:
            case 99:
                return "Tormenta";
            default:
                return "";
        }
    }

    public static int icon(int i, boolean z) {
        switch (i) {
            case ObdUi.TAB_PANEL /* 0 */:
            case ObdUi.TAB_SENSORS /* 1 */:
                if (!z) {
                    break;
                }
                break;
            case ObdUi.TAB_FAULTS /* 2 */:
                break;
            case ObdUi.TAB_CHARTS /* 3 */:
                break;
            case 45:
            case 48:
                break;
            case 51:
            case 53:
            case 55:
            case 56:
            case 57:
            case 61:
            case 63:
            case 65:
            case 66:
            case 67:
            case 80:
            case 81:
            case 82:
                break;
            case 71:
            case 73:
            case 75:
            case 77:
            case 85:
            case 86:
                break;
            case 95:
            case 96:
            case 99:
                break;
            default:
                if (!z) {
                    break;
                }
                break;
        }
        return 0;
    }
}
