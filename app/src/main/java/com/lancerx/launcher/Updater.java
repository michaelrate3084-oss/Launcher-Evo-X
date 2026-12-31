package com.lancerx.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Actualización desde GitHub Releases.
 *
 * Solo usa internet cuando el usuario toca "Buscar actualizaciones".
 * Cada release publicado por GitHub Actions trae una etiqueta "v<versionCode>"
 * (p. ej. v18) y un APK adjunto; si el número es mayor que el instalado,
 * se descarga a la caché y se abre el instalador de Android.
 */
final class Updater {
    static final String REPO = "michaelrate3084-oss/Launcher-Evo-X";
    private static final String API = "https://api.github.com/repos/" + REPO + "/releases/latest";

    private Updater() {
    }

    static int installedCode(Context c) {
        try {
            PackageInfo pi = c.getPackageManager().getPackageInfo(c.getPackageName(), 0);
            return pi.versionCode;
        } catch (Throwable t) {
            return 0;
        }
    }

    static String installedName(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (Throwable t) {
            return "?";
        }
    }

    /** "v18" → 18; "v3.9-18" → 18 (toma el último número). */
    static int codeFromTag(String tag) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)(?:\\.(\\d+))?").matcher(tag);
        if (!m.find()) return -1;
        try {
            int major = Integer.parseInt(m.group(1));
            // "v20.1" → 2001 ; "v19" (formato viejo) → 19
            return m.group(2) == null ? major : major * 100 + Integer.parseInt(m.group(2));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static void check(final Activity act) {
        final Handler ui = new Handler(Looper.getMainLooper());
        toast(act, "Buscando actualizaciones…");
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject rel = new JSONObject(Tls12.get(API));
                    final String tag = rel.optString("tag_name", "");
                    final String notes = rel.optString("body", "").trim();
                    final String name = rel.optString("name", tag);
                    String url = null;
                    JSONArray assets = rel.optJSONArray("assets");
                    for (int i = 0; assets != null && i < assets.length(); i++) {
                        JSONObject a = assets.getJSONObject(i);
                        if (a.optString("name").endsWith(".apk")) {
                            url = a.optString("browser_download_url");
                            break;
                        }
                    }
                    final int remote = codeFromTag(tag);
                    final int local = installedCode(act);
                    final String apkUrl = url;
                    ui.post(new Runnable() {
                        @Override
                        public void run() {
                            if (act.isFinishing()) return;
                            if (remote <= local || apkUrl == null) {
                                toast(act, "Ya tienes la versión más reciente (" + installedName(act) + ")");
                                return;
                            }
                            new AlertDialog.Builder(act)
                                    .setTitle("Nueva versión: " + name)
                                    .setMessage(notes.length() > 0 ? notes : "Hay una actualización disponible.")
                                    .setPositiveButton("Actualizar", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface d, int w) {
                                            download(act, apkUrl);
                                        }
                                    })
                                    .setNegativeButton("Ahora no", null)
                                    .show();
                        }
                    });
                } catch (final Throwable t) {
                    ui.post(new Runnable() {
                        @Override
                        public void run() {
                            toast(act, "No se pudo revisar: " + t.getMessage());
                        }
                    });
                }
            }
        }, "updater").start();
    }

    private static void download(final Activity act, final String url) {
        final Handler ui = new Handler(Looper.getMainLooper());
        toast(act, "Descargando actualización…");
        new Thread(new Runnable() {
            @Override
            public void run() {
                final File out = apkFile(act);
                try {
                    String u = url;
                    HttpURLConnection con = null;
                    // GitHub redirige a otro dominio: seguir hasta 5 saltos a mano.
                    for (int i = 0; i < 5; i++) {
                        con = Tls12.open(u);
                        con.setInstanceFollowRedirects(false);
                        con.setReadTimeout(30000);
                        int code = con.getResponseCode();
                        if (code >= 300 && code < 400) {
                            u = con.getHeaderField("Location");
                            con.disconnect();
                            continue;
                        }
                        break;
                    }
                    InputStream in = con.getInputStream();
                    FileOutputStream fo = new FileOutputStream(out);
                    try {
                        byte[] buf = new byte[16384];
                        int n;
                        while ((n = in.read(buf)) > 0) fo.write(buf, 0, n);
                    } finally {
                        fo.close();
                        in.close();
                        con.disconnect();
                    }
                    ui.post(new Runnable() {
                        @Override
                        public void run() {
                            install(act, out);
                        }
                    });
                } catch (final Throwable t) {
                    out.delete();
                    ui.post(new Runnable() {
                        @Override
                        public void run() {
                            toast(act, "Falló la descarga: " + t.getMessage());
                        }
                    });
                }
            }
        }, "updater-dl").start();
    }

    /** Android 7+: caché interna (se comparte con ApkProvider). Antes: caché externa, legible por el instalador. */
    static File apkFile(Context c) {
        File dir = c.getCacheDir();
        if (Build.VERSION.SDK_INT < 24 && c.getExternalCacheDir() != null) {
            dir = c.getExternalCacheDir();
        }
        return new File(dir, "update.apk");
    }

    private static void install(Activity act, File apk) {
        if (Build.VERSION.SDK_INT >= 26 && !act.getPackageManager().canRequestPackageInstalls()) {
            toast(act, "Permite instalar apps de este launcher y vuelve a tocar Actualizar");
            act.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + act.getPackageName())));
            return;
        }
        Uri uri = Build.VERSION.SDK_INT >= 24
                ? Uri.parse("content://" + ApkProvider.AUTHORITY + "/update.apk")
                : Uri.fromFile(apk);
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(uri, "application/vnd.android.package-archive");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        act.startActivity(i);
    }

    private static void toast(Context c, String s) {
        Toast.makeText(c, s, Toast.LENGTH_LONG).show();
    }
}
