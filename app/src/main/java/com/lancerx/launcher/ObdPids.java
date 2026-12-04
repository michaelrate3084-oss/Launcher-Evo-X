package com.lancerx.launcher;

import com.lancerx.launcher.gfx.CarRenderer;
import com.lancerx.launcher.gfx.HomeRenderer;
import com.lancerx.launcher.gfx.ObdUi;
import java.util.Locale;

public final class ObdPids {
    private static final Def[] BY = new Def[256];
    public static final Def[] LIST;

    private ObdPids() {
    }

    public static final class Def {
        public final int dec;
        public final float max;
        public final float min;
        public final int n;
        public final String name;
        public final int pid;
        public final String unit;

        Def(int i, String str, String str2, int i2, float f, float f2, int i3) {
            this.pid = i;
            this.name = str;
            this.unit = str2;
            this.n = i2;
            this.min = f;
            this.max = f2;
            this.dec = i3;
        }
    }

    static {
        int i;
        add(4, "Carga del motor", "%", 1, CarRenderer.EXT_T, 100.0f, 0);
        add(5, "Temp. refrigerante", "°C", 1, 40.0f, 120.0f, 0);
        add(6, "STFT banco 1", "%", 1, -25.0f, 25.0f, 1);
        add(7, "LTFT banco 1", "%", 1, -25.0f, 25.0f, 1);
        add(8, "STFT banco 2", "%", 1, -25.0f, 25.0f, 1);
        add(9, "LTFT banco 2", "%", 1, -25.0f, 25.0f, 1);
        add(10, "Presión de combustible", "kPa", 1, CarRenderer.EXT_T, 765.0f, 0);
        add(11, "MAP (presión admisión)", "kPa", 1, CarRenderer.EXT_T, 255.0f, 0);
        add(12, "RPM", "rpm", 2, CarRenderer.EXT_T, 8000.0f, 0);
        add(13, "Velocidad", "km/h", 1, CarRenderer.EXT_T, 300.0f, 0);
        add(14, "Avance de encendido", "°", 1, CarRenderer.EXT_T, 40.0f, 1);
        add(15, "Temp. aire admisión", "°C", 1, -40.0f, 120.0f, 0);
        add(16, "Flujo de aire (MAF)", "g/s", 2, CarRenderer.EXT_T, 250.0f, 1);
        add(17, "Pos. acelerador", "%", 1, CarRenderer.EXT_T, 100.0f, 0);
        String[] strArr = {"B1S1", "B1S2", "B1S3", "B1S4", "B2S1", "B2S2", "B2S3", "B2S4"};
        for (int i2 = 0; i2 < 8; i2++) {
            add(i2 + 20, "Sensor O2 " + strArr[i2], "V", 2, CarRenderer.EXT_T, 1.2f, 2);
            add(i2 + 36, "O2 ancho " + strArr[i2] + " (λ)", "λ", 4, 0.6f, 1.4f, 3);
            add(i2 + 52, "O2 ancho " + strArr[i2] + " (λ)", "λ", 4, 0.6f, 1.4f, 3);
        }
        add(31, "Tiempo desde arranque", "s", 2, CarRenderer.EXT_T, 3600.0f, 0);
        add(33, "Distancia con MIL", "km", 2, CarRenderer.EXT_T, 1000.0f, 0);
        add(34, "Presión riel (vs. múltiple)", "kPa", 2, CarRenderer.EXT_T, 5178.0f, 0);
        add(35, "Presión riel (directa)", "kPa", 2, CarRenderer.EXT_T, 30000.0f, 0);
        add(44, "EGR comandado", "%", 1, CarRenderer.EXT_T, 100.0f, 0);
        add(45, "Error EGR", "%", 1, -100.0f, 100.0f, 1);
        add(46, "Purga EVAP comandada", "%", 1, CarRenderer.EXT_T, 100.0f, 0);
        add(47, "Nivel de combustible", "%", 1, CarRenderer.EXT_T, 100.0f, 0);
        add(48, "Calentamientos desde borrado", "", 1, CarRenderer.EXT_T, 255.0f, 0);
        add(49, "Distancia desde borrado", "km", 2, CarRenderer.EXT_T, 5000.0f, 0);
        add(50, "Presión vapor EVAP", "Pa", 2, -8192.0f, 8192.0f, 0);
        add(51, "Presión barométrica", "kPa", 1, 60.0f, 110.0f, 0);
        add(60, "Temp. catalizador B1S1", "°C", 2, CarRenderer.EXT_T, 1000.0f, 0);
        add(61, "Temp. catalizador B2S1", "°C", 2, CarRenderer.EXT_T, 1000.0f, 0);
        add(62, "Temp. catalizador B1S2", "°C", 2, CarRenderer.EXT_T, 1000.0f, 0);
        add(63, "Temp. catalizador B2S2", "°C", 2, CarRenderer.EXT_T, 1000.0f, 0);
        add(66, "Voltaje del módulo", "V", 2, 11.0f, 16.0f, 1);
        add(67, "Carga absoluta", "%", 2, CarRenderer.EXT_T, 200.0f, 0);
        add(68, "Relación equiv. comandada", "λ", 2, 0.6f, 1.4f, 3);
        add(69, "Pos. acelerador relativa", "%", 1, CarRenderer.EXT_T, 100.0f, 0);
        add(70, "Temp. ambiente", "°C", 1, -40.0f, 60.0f, 0);
        add(71, "Acelerador absoluto B", "%", 1, CarRenderer.EXT_T, 100.0f, 0);
        add(72, "Acelerador absoluto C", "%", 1, CarRenderer.EXT_T, 100.0f, 0);
        add(73, "Pedal acelerador D", "%", 1, CarRenderer.EXT_T, 100.0f, 0);
        add(74, "Pedal acelerador E", "%", 1, CarRenderer.EXT_T, 100.0f, 0);
        add(75, "Pedal acelerador F", "%", 1, CarRenderer.EXT_T, 100.0f, 0);
        add(76, "Actuador acelerador cmd.", "%", 1, CarRenderer.EXT_T, 100.0f, 0);
        add(77, "Tiempo con MIL encendida", "min", 2, CarRenderer.EXT_T, 600.0f, 0);
        add(78, "Tiempo desde borrado", "min", 2, CarRenderer.EXT_T, 6000.0f, 0);
        add(80, "MAF máximo", "g/s", 4, CarRenderer.EXT_T, 2550.0f, 0);
        add(82, "Etanol en combustible", "%", 1, CarRenderer.EXT_T, 100.0f, 0);
        add(83, "Presión abs. vapor EVAP", "kPa", 2, CarRenderer.EXT_T, 330.0f, 1);
        add(84, "Presión vapor EVAP (2)", "Pa", 2, -32768.0f, 32767.0f, 0);
        add(85, "Ajuste O2 sec. corto B1", "%", 2, -25.0f, 25.0f, 1);
        add(86, "Ajuste O2 sec. largo B1", "%", 2, -25.0f, 25.0f, 1);
        add(87, "Ajuste O2 sec. corto B2", "%", 2, -25.0f, 25.0f, 1);
        add(88, "Ajuste O2 sec. largo B2", "%", 2, -25.0f, 25.0f, 1);
        add(89, "Presión riel absoluta", "kPa", 2, CarRenderer.EXT_T, 65535.0f, 0);
        add(90, "Pedal acelerador relativo", "%", 1, CarRenderer.EXT_T, 100.0f, 0);
        add(91, "Vida batería híbrida", "%", 1, CarRenderer.EXT_T, 100.0f, 0);
        add(92, "Temp. aceite", "°C", 1, 40.0f, 150.0f, 0);
        add(93, "Avance de inyección", "°", 2, -30.0f, 30.0f, 1);
        add(94, "Consumo de combustible", "L/h", 2, CarRenderer.EXT_T, 100.0f, 1);
        add(97, "Torque demandado", "%", 1, -125.0f, 125.0f, 0);
        add(98, "Torque real", "%", 1, -125.0f, 125.0f, 0);
        add(99, "Torque de referencia", "Nm", 2, CarRenderer.EXT_T, 800.0f, 0);
        add(1, "Estado del monitor", "", 4, CarRenderer.EXT_T, CarRenderer.EXT_T, 0);
        add(3, "Estado del sistema de combustible", "", 2, CarRenderer.EXT_T, CarRenderer.EXT_T, 0);
        add(28, "Norma OBD", "", 1, CarRenderer.EXT_T, CarRenderer.EXT_T, 0);
        add(81, "Tipo de combustible", "", 1, CarRenderer.EXT_T, CarRenderer.EXT_T, 0);
        int i3 = 0;
        for (int i4 = 0; i4 < 256; i4++) {
            if (BY[i4] != null && isNumeric(i4)) {
                i3++;
            }
        }
        LIST = new Def[i3];
        int i5 = 0;
        int i6 = 0;
        while (i5 < 256) {
            if (BY[i5] == null || !isNumeric(i5)) {
                i = i6;
            } else {
                i = i6 + 1;
                LIST[i6] = BY[i5];
            }
            i5++;
            i6 = i;
        }
    }

    private static void add(int i, String str, String str2, int i2, float f, float f2, int i3) {
        BY[i] = new Def(i, str, str2, i2, f, f2, i3);
    }

    public static Def get(int i) {
        if (i < 0 || i >= 256) {
            return null;
        }
        return BY[i];
    }

    public static boolean isNumeric(int i) {
        return (i == 1 || i == 3 || i == 28 || i == 81) ? false : true;
    }

    public static boolean hasSecond(int i) {
        return (i >= 20 && i <= 27) || (i >= 36 && i <= 43) || (i >= 52 && i <= 59);
    }

    public static String secondUnit(int i) {
        return (i < 20 || i > 27) ? (i < 36 || i > 43) ? "mA" : "V" : "%";
    }

    private static int w(int[] iArr, int i) {
        return (iArr[i] * 256) + iArr[i + 1];
    }

    public static float decode(int i, int[] iArr) {
        Def def = get(i);
        if (def == null || iArr == null || iArr.length < def.n) {
            return Float.NaN;
        }
        switch (i) {
            case ObdUi.TAB_LOG /* 4 */:
            case 17:
            case 44:
            case 46:
            case 47:
            case 69:
            case 71:
            case 72:
            case 73:
            case 74:
            case 75:
            case 76:
            case 90:
            case 91:
                return (iArr[0] * 100.0f) / 255.0f;
            case ObdUi.TAB_CONFIG /* 5 */:
            case 15:
            case 70:
            case 92:
                return iArr[0] - 40.0f;
            case 6:
            case HomeRenderer.DOCK_SLOTS /* 7 */:
            case 8:
            case 9:
            case 45:
                return ((iArr[0] - 128.0f) * 100.0f) / 128.0f;
            case 10:
                return 3.0f * iArr[0];
            case 11:
            case 51:
                return iArr[0];
            case 12:
                return w(iArr, 0) / 4.0f;
            case 13:
                return iArr[0];
            case 14:
                return (iArr[0] / 2.0f) - 64.0f;
            case 16:
                return w(iArr, 0) / 100.0f;
            case 18:
            case 19:
            case 20:
            case 21:
            case 22:
            case 23:
            case 24:
            case 25:
            case 26:
            case 27:
            case 28:
            case 29:
            case 30:
            case 32:
            case 36:
            case 37:
            case 38:
            case 39:
            case 40:
            case 41:
            case 42:
            case 43:
            case 52:
            case 53:
            case 54:
            case 55:
            case 56:
            case 57:
            case 58:
            case 59:
            case 64:
            case 65:
            case 79:
            case 81:
            case 95:
            case 96:
            default:
                if (i >= 20 && i <= 27) {
                    return iArr[0] / 200.0f;
                }
                if ((i < 36 || i > 43) && (i < 52 || i > 59)) {
                    return Float.NaN;
                }
                return (w(iArr, 0) * 2.0f) / 65536.0f;
            case 31:
            case 33:
            case 49:
            case 77:
            case 78:
                return w(iArr, 0);
            case 34:
                return 0.079f * w(iArr, 0);
            case 35:
                return w(iArr, 0) * 10.0f;
            case 48:
                return iArr[0];
            case 50:
                int w = w(iArr, 0);
                if (w > 32767) {
                    w -= 65536;
                }
                return w / 4.0f;
            case 60:
            case 61:
            case 62:
            case 63:
                return (w(iArr, 0) / 10.0f) - 40.0f;
            case 66:
                return w(iArr, 0) / 1000.0f;
            case 67:
                return (w(iArr, 0) * 100.0f) / 255.0f;
            case 68:
                return (w(iArr, 0) * 2.0f) / 65536.0f;
            case 80:
                return iArr[0] * 10.0f;
            case 82:
                return (iArr[0] * 100.0f) / 255.0f;
            case 83:
                return w(iArr, 0) / 200.0f;
            case 84:
                return w(iArr, 0) - 32767.0f;
            case 85:
            case 86:
            case 87:
            case 88:
                return ((iArr[0] - 128.0f) * 100.0f) / 128.0f;
            case 89:
                return w(iArr, 0) * 10.0f;
            case 93:
                return (w(iArr, 0) / 128.0f) - 210.0f;
            case 94:
                return w(iArr, 0) / 20.0f;
            case 97:
            case 98:
                return iArr[0] - 125.0f;
            case 99:
                return w(iArr, 0);
        }
    }

    public static float decode2(int i, int[] iArr) {
        if (!hasSecond(i) || iArr == null) {
            return Float.NaN;
        }
        if (i < 20 || i > 27) {
            if (iArr.length >= 4) {
                return (i < 36 || i > 43) ? (w(iArr, 2) / 256.0f) - 128.0f : (w(iArr, 2) * 8.0f) / 65536.0f;
            }
            return Float.NaN;
        }
        if (iArr.length < 2 || iArr[1] == 255) {
            return Float.NaN;
        }
        return ((iArr[1] - 128.0f) * 100.0f) / 128.0f;
    }

    public static String text(int i, int[] iArr) {
        if (iArr == null || iArr.length == 0) {
            return "";
        }
        switch (i) {
            case ObdUi.TAB_CHARTS /* 3 */:
                return fuelSystem(iArr[0]) + ((iArr.length <= 1 || iArr[1] == 0) ? "" : " / " + fuelSystem(iArr[1]));
            case 28:
                return obdStd(iArr[0]);
            case 81:
                return fuelType(iArr[0]);
            default:
                return "";
        }
    }

    private static String fuelSystem(int i) {
        switch (i) {
            case ObdUi.TAB_PANEL /* 0 */:
                return "Motor apagado";
            case ObdUi.TAB_SENSORS /* 1 */:
                return "Lazo abierto (motor frío)";
            case ObdUi.TAB_FAULTS /* 2 */:
                return "Lazo cerrado (O2)";
            case ObdUi.TAB_LOG /* 4 */:
                return "Lazo abierto (carga/aceleración)";
            case 8:
                return "Lazo abierto (falla del sistema)";
            case 16:
                return "Lazo cerrado (falla de O2)";
            default:
                return "Código " + i;
        }
    }

    private static String obdStd(int i) {
        switch (i) {
            case ObdUi.TAB_SENSORS /* 1 */:
                return "OBD-II (CARB)";
            case ObdUi.TAB_FAULTS /* 2 */:
                return "OBD (EPA)";
            case ObdUi.TAB_CHARTS /* 3 */:
                return "OBD y OBD-II";
            case ObdUi.TAB_LOG /* 4 */:
            case ObdUi.TAB_CONFIG /* 5 */:
            case 8:
            case 10:
            case 12:
            default:
                return "Estándar " + i;
            case 6:
                return "EOBD (Europa)";
            case HomeRenderer.DOCK_SLOTS /* 7 */:
                return "EOBD y OBD-II";
            case 9:
                return "EOBD, OBD y OBD-II";
            case 11:
                return "JOBD (Japón)";
            case 13:
                return "JOBD y OBD-II";
        }
    }

    private static String fuelType(int i) {
        switch (i) {
            case ObdUi.TAB_SENSORS /* 1 */:
                return "Gasolina";
            case ObdUi.TAB_FAULTS /* 2 */:
                return "Metanol";
            case ObdUi.TAB_CHARTS /* 3 */:
                return "Etanol";
            case ObdUi.TAB_LOG /* 4 */:
                return "Diésel";
            case ObdUi.TAB_CONFIG /* 5 */:
                return "GLP";
            case 6:
                return "GNC";
            case HomeRenderer.DOCK_SLOTS /* 7 */:
            case 9:
            case 10:
            case 11:
            case 12:
            case 13:
            case 14:
            case 15:
            case 16:
            default:
                return "Tipo " + i;
            case 8:
                return "Eléctrico";
            case 17:
                return "Bicombustible gasolina/etanol";
        }
    }

    public static String format(int i, float f) {
        if (Float.isNaN(f)) {
            return "--";
        }
        Def def = get(i);
        int i2 = def == null ? 1 : def.dec;
        return i2 <= 0 ? Integer.toString(Math.round(f)) : String.format(Locale.US, "%." + i2 + "f", Float.valueOf(f));
    }
}
