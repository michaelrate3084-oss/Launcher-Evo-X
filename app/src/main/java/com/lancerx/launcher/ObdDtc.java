package com.lancerx.launcher;

import com.lancerx.launcher.ObdPids;
import com.lancerx.launcher.gfx.HomeRenderer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ObdDtc {
    private static Map<String, String> DB;
    public static volatile int protoKind = 0;
    private static final String[] MORE = {"P0010|Actuador del árbol de levas A de admisión: falla de circuito (banco 1)", "P0013|Actuador del árbol de levas B de escape: falla de circuito (banco 1)", "P0015|Árbol de levas B de escape sobreretrasado (banco 1)", "P0017|Correlación cigüeñal / árbol de levas B (banco 1)", "P0018|Correlación cigüeñal / árbol de levas A (banco 2)", "P0020|Actuador del árbol de levas A de admisión: falla de circuito (banco 2)", "P0021|Árbol de levas A sobreavanzado (banco 2)", "P0022|Árbol de levas A sobreretrasado (banco 2)", "P0031|Calefactor del sensor O2 (B1S1): señal baja", "P0032|Calefactor del sensor O2 (B1S1): señal alta", "P0037|Calefactor del sensor O2 (B1S2): señal baja", "P0038|Calefactor del sensor O2 (B1S2): señal alta", "P0050|Circuito de control del calefactor del sensor O2 (B2S1)", "P0056|Circuito de control del calefactor del sensor O2 (B2S2)", "P0068|Presión de admisión / posición del acelerador: correlación con flujo de aire", "P0069|Presión absoluta del colector vs presión barométrica: correlación", "P0070|Circuito del sensor de temperatura ambiente", "P0071|Sensor de temperatura ambiente: rango / desempeño", "P0072|Sensor de temperatura ambiente: señal baja", "P0073|Sensor de temperatura ambiente: señal alta", "P0087|Presión del riel de combustible demasiado baja", "P0088|Presión del riel de combustible demasiado alta", "P0089|Regulador de presión de combustible: desempeño", "P0090|Circuito del regulador de presión de combustible", "P0091|Regulador de presión de combustible: señal baja", "P0092|Regulador de presión de combustible: señal alta", "P0096|Sensor de temperatura de admisión 2: rango / desempeño", "P0097|Sensor de temperatura de admisión 2: señal baja", "P0098|Sensor de temperatura de admisión 2: señal alta", "P0104|Sensor MAF: circuito intermitente", "P0109|Sensor MAP: circuito intermitente", "P0114|Sensor de temperatura de admisión: circuito intermitente", "P0124|Sensor de posición del acelerador A: circuito intermitente", "P0126|Temperatura del refrigerante insuficiente para operación estable", "P0129|Presión barométrica demasiado baja", "P0140|Sensor O2 (B1S2): sin actividad detectada", "P0142|Circuito del sensor O2 (B1S3)", "P0150|Circuito del sensor O2 (B2S1)", "P0151|Sensor O2 (B2S1): voltaje bajo", "P0152|Sensor O2 (B2S1): voltaje alto", "P0153|Sensor O2 (B2S1): respuesta lenta", "P0154|Sensor O2 (B2S1): sin actividad", "P0155|Calefactor del sensor O2 (B2S1): falla de circuito", "P0156|Circuito del sensor O2 (B2S2)", "P0157|Sensor O2 (B2S2): voltaje bajo", "P0158|Sensor O2 (B2S2): voltaje alto", "P0159|Sensor O2 (B2S2): respuesta lenta", "P0160|Sensor O2 (B2S2): sin actividad", "P0161|Calefactor del sensor O2 (B2S2): falla de circuito", "P0170|Ajuste de combustible: falla (banco 1)", "P0173|Ajuste de combustible: falla (banco 2)", "P0176|Circuito del sensor de composición de combustible", "P0190|Circuito del sensor de presión del riel de combustible", "P0191|Sensor de presión del riel: rango / desempeño", "P0192|Sensor de presión del riel: señal baja", "P0193|Sensor de presión del riel: señal alta", "P0196|Sensor de temperatura del aceite: rango / desempeño", "P0197|Sensor de temperatura del aceite: señal baja", "P0198|Sensor de temperatura del aceite: señal alta", "P0200|Circuito del inyector", "P0219|Sobrerrevolucionado del motor", "P0220|Circuito del sensor de posición del acelerador B", "P0221|Sensor de posición del acelerador B: rango / desempeño", "P0222|Sensor de posición del acelerador B: señal baja", "P0223|Sensor de posición del acelerador B: señal alta", "P0225|Circuito del sensor de posición del acelerador C", "P0230|Circuito primario de la bomba de combustible", "P0231|Circuito secundario de la bomba de combustible: bajo", "P0232|Circuito secundario de la bomba de combustible: alto", "P0234|Condición de sobrepresión del turbo / supercargador", "P0235|Circuito del sensor de presión del turbo A", "P0236|Sensor de presión del turbo A: rango / desempeño", "P0237|Sensor de presión del turbo A: señal baja", "P0238|Sensor de presión del turbo A: señal alta", "P0243|Solenoide de la wastegate A: falla", "P0244|Solenoide de la wastegate A: rango / desempeño", "P0245|Solenoide de la wastegate A: señal baja", "P0246|Solenoide de la wastegate A: señal alta", "P0247|Solenoide de la wastegate B: falla", "P0261|Inyector del cilindro 1: señal baja", "P0262|Inyector del cilindro 1: señal alta", "P0264|Inyector del cilindro 2: señal baja", "P0265|Inyector del cilindro 2: señal alta", "P0267|Inyector del cilindro 3: señal baja", "P0268|Inyector del cilindro 3: señal alta", "P0270|Inyector del cilindro 4: señal baja", "P0271|Inyector del cilindro 4: señal alta", "P0299|Turbo / supercargador A: presión insuficiente", "P0316|Fallo de encendido detectado en los primeros 1000 giros", "P0325|Circuito del sensor de detonación 1 (banco 1)", "P0326|Sensor de detonación 1: rango / desempeño", "P0327|Sensor de detonación 1: señal baja", "P0328|Sensor de detonación 1: señal alta", "P0330|Circuito del sensor de detonación 2 (banco 2)", "P0336|Sensor de posición del cigüeñal: rango / desempeño", "P0337|Sensor de posición del cigüeñal: señal baja", "P0338|Sensor de posición del cigüeñal: señal alta", "P0339|Sensor de posición del cigüeñal: intermitente", "P0341|Sensor de posición del árbol de levas A: rango / desempeño", "P0342|Sensor de posición del árbol de levas A: señal baja", "P0343|Sensor de posición del árbol de levas A: señal alta", "P0344|Sensor de posición del árbol de levas A: intermitente", "P0345|Circuito del sensor de árbol de levas A (banco 2)", "P0365|Circuito del sensor de árbol de levas B (banco 1)", "P0366|Sensor de árbol de levas B: rango / desempeño", "P0367|Sensor de árbol de levas B: señal baja", "P0368|Sensor de árbol de levas B: señal alta", "P0400|Flujo de recirculación de gases EGR", "P0401|Flujo EGR insuficiente", "P0402|Flujo EGR excesivo", "P0403|Circuito del solenoide EGR", "P0404|Circuito EGR: rango / desempeño", "P0405|Sensor EGR A: señal baja", "P0406|Sensor EGR A: señal alta", "P0410|Sistema de aire secundario", "P0411|Sistema de aire secundario: flujo incorrecto", "P0412|Válvula de aire secundario A: falla de circuito", "P0413|Válvula de aire secundario A: circuito abierto", "P0414|Válvula de aire secundario A: cortocircuito", "P0422|Eficiencia del catalizador principal bajo el umbral (banco 1)", "P0423|Eficiencia del catalizador calefactado bajo el umbral (banco 1)", "P0424|Temperatura del catalizador calefactado bajo el umbral (banco 1)", "P0431|Eficiencia del catalizador de calentamiento bajo el umbral (banco 2)", "P0432|Eficiencia del catalizador principal bajo el umbral (banco 2)", "P0457|Fuga en el sistema EVAP (tapón de gasolina flojo o ausente)", "P0458|Válvula de purga EVAP: señal baja", "P0459|Válvula de purga EVAP: señal alta", "P0460|Circuito del sensor de nivel de combustible", "P0461|Sensor de nivel de combustible: rango / desempeño", "P0462|Sensor de nivel de combustible: señal baja", "P0463|Sensor de nivel de combustible: señal alta", "P0464|Sensor de nivel de combustible: intermitente", "P0465|Circuito del sensor de flujo de purga EVAP", "P0466|Sensor de flujo de purga EVAP: rango / desempeño", "P0467|Sensor de flujo de purga EVAP: señal baja", "P0468|Sensor de flujo de purga EVAP: señal alta", "P0469|Sensor de flujo de purga EVAP: intermitente", "P0470|Circuito del sensor de presión de escape", "P0471|Sensor de presión de escape: rango / desempeño", "P0472|Sensor de presión de escape: señal baja", "P0473|Sensor de presión de escape: señal alta", "P0500|Sensor de velocidad del vehículo (VSS)", "P0501|Sensor de velocidad del vehículo: rango / desempeño", "P0502|Sensor de velocidad del vehículo: señal baja", "P0503|Sensor de velocidad del vehículo: intermitente", "P0505|Sistema de control de marcha mínima", "P0506|Control de marcha mínima: RPM más bajas de lo esperado", "P0507|Control de marcha mínima: RPM más altas de lo esperado", "P0508|Control de marcha mínima: señal baja", "P0509|Control de marcha mínima: señal alta", "P0510|Interruptor de posición cerrada del acelerador", "P0520|Circuito del sensor / interruptor de presión de aceite", "P0521|Sensor de presión de aceite: rango / desempeño", "P0522|Sensor de presión de aceite: señal baja", "P0523|Sensor de presión de aceite: señal alta", "P0524|Presión de aceite del motor demasiado baja", "P0530|Circuito del sensor de presión del refrigerante A/C", "P0560|Voltaje del sistema", "P0561|Voltaje del sistema inestable", "P0562|Voltaje del sistema bajo", "P0563|Voltaje del sistema alto", "P0571|Interruptor de freno / control de crucero: falla de circuito", "P0572|Interruptor de freno: señal baja", "P0573|Interruptor de freno: señal alta", "P0580|Circuito de control de crucero: señal baja", "P0600|Falla del enlace de comunicación serial", "P0601|Error de memoria de la computadora (checksum)", "P0602|Error de programación de la computadora", "P0603|Error de memoria KAM de la computadora", "P0604|Error de memoria RAM de la computadora", "P0605|Error de memoria ROM de la computadora", "P0606|Falla del procesador de la computadora", "P0607|Desempeño del módulo de control", "P0615|Circuito del relé de arranque", "P0620|Circuito de control del generador", "P0621|Circuito de la luz del generador (terminal L)", "P0622|Circuito de campo del generador (terminal F)", "P0627|Circuito de control de la bomba de combustible: abierto", "P0628|Circuito de control de la bomba de combustible: bajo", "P0629|Circuito de control de la bomba de combustible: alto", "P0630|VIN no programado o incompatible en la computadora", "P0634|Temperatura interna del módulo de control demasiado alta", "P0641|Voltaje de referencia A del sensor: falla de circuito", "P0642|Voltaje de referencia A del sensor: bajo", "P0643|Voltaje de referencia A del sensor: alto", "P0645|Circuito del relé del embrague del A/C", "P0650|Circuito de la luz indicadora de fallas (MIL)", "P0652|Voltaje de referencia B del sensor: bajo", "P0653|Voltaje de referencia B del sensor: alto", "P0657|Circuito del suministro del actuador: abierto", "P0660|Circuito de la válvula de control del colector de admisión (banco 1)", "P0670|Circuito del módulo de bujías incandescentes", "P0685|Circuito del relé principal de la computadora: abierto", "P0686|Circuito del relé principal de la computadora: bajo", "P0687|Circuito del relé principal de la computadora: alto", "P0691|Circuito del relé del ventilador 1: bajo", "P0692|Circuito del relé del ventilador 1: alto", "P0693|Circuito del relé del ventilador 2: bajo", "P0694|Circuito del relé del ventilador 2: alto", "P0700|Sistema de control de la transmisión", "P0705|Circuito del sensor de rango de la transmisión (PRNDL)", "P0706|Sensor de rango de la transmisión: rango / desempeño", "P0710|Circuito del sensor de temperatura del aceite de la transmisión", "P0711|Sensor de temperatura del aceite de la transmisión: rango / desempeño", "P0712|Sensor de temperatura del aceite de la transmisión: señal baja", "P0713|Sensor de temperatura del aceite de la transmisión: señal alta", "P0715|Circuito del sensor de velocidad de entrada de la transmisión", "P0716|Sensor de velocidad de entrada: rango / desempeño", "P0717|Sensor de velocidad de entrada: sin señal", "P0720|Circuito del sensor de velocidad de salida de la transmisión", "P0721|Sensor de velocidad de salida: rango / desempeño", "P0722|Sensor de velocidad de salida: sin señal", "P0730|Relación de engranes incorrecta", "P0731|Relación incorrecta en 1ª velocidad", "P0732|Relación incorrecta en 2ª velocidad", "P0733|Relación incorrecta en 3ª velocidad", "P0734|Relación incorrecta en 4ª velocidad", "P0735|Relación incorrecta en 5ª velocidad", "P0740|Circuito del embrague del convertidor de par", "P0741|Embrague del convertidor de par: desempeño o atorado apagado", "P0742|Embrague del convertidor de par: atorado encendido", "P0743|Embrague del convertidor de par: falla eléctrica", "P0744|Embrague del convertidor de par: intermitente", "P0746|Solenoide de control de presión A: desempeño o atorado apagado", "P0747|Solenoide de control de presión A: atorado encendido", "P0748|Solenoide de control de presión A: falla eléctrica", "P0750|Solenoide de cambio A: falla", "P0751|Solenoide de cambio A: desempeño o atorado apagado", "P0752|Solenoide de cambio A: atorado encendido", "P0753|Solenoide de cambio A: falla eléctrica", "P0755|Solenoide de cambio B: falla", "P0756|Solenoide de cambio B: desempeño o atorado apagado", "P0757|Solenoide de cambio B: atorado encendido", "P0758|Solenoide de cambio B: falla eléctrica", "P0760|Solenoide de cambio C: falla", "P0765|Solenoide de cambio D: falla", "P0770|Solenoide de cambio E: falla", "P0780|Falla en el cambio de velocidades", "P0781|Falla en el cambio 1-2", "P0782|Falla en el cambio 2-3", "P0783|Falla en el cambio 3-4", "P0784|Falla en el cambio 4-5", "P0785|Circuito del solenoide de sincronización de cambios", "P0790|Circuito del interruptor del modo normal / deportivo", "P2096|Ajuste de combustible posterior al catalizador demasiado pobre (banco 1)", "P2097|Ajuste de combustible posterior al catalizador demasiado rico (banco 1)", "P2098|Ajuste de combustible posterior al catalizador demasiado pobre (banco 2)", "P2099|Ajuste de combustible posterior al catalizador demasiado rico (banco 2)", "P2101|Motor del acelerador electrónico A: falla de circuito", "P2102|Motor del acelerador electrónico A: señal baja", "P2103|Motor del acelerador electrónico A: señal alta", "P2104|Control del acelerador: modo de falla forzado a ralentí", "P2105|Control del acelerador: paro forzado del motor", "P2106|Control del acelerador: potencia limitada", "P2107|Módulo del acelerador: falla del procesador", "P2108|Módulo del acelerador: falla de desempeño del procesador", "P2109|Posición del pedal / acelerador A: mínimo no alcanzado", "P2110|Control del acelerador: RPM limitadas", "P2111|Control del acelerador: atorado abierto", "P2112|Control del acelerador: atorado cerrado", "P2118|Motor del acelerador: corriente fuera de rango", "P2119|Cuerpo de aceleración: rango / desempeño", "P2122|Sensor de posición del pedal D: señal baja", "P2123|Sensor de posición del pedal D: señal alta", "P2127|Sensor de posición del pedal E: señal baja", "P2128|Sensor de posición del pedal E: señal alta", "P2135|Sensores del acelerador A y B: correlación de voltaje", "P2138|Sensores del pedal D y E: correlación de voltaje", "P2176|Sistema del acelerador: posición mínima no aprendida", "P2177|Mezcla demasiado pobre fuera de ralentí (banco 1)", "P2178|Mezcla demasiado rica fuera de ralentí (banco 1)", "P2179|Mezcla demasiado pobre fuera de ralentí (banco 2)", "P2180|Mezcla demasiado rica fuera de ralentí (banco 2)", "P2187|Sistema demasiado pobre en ralentí (banco 1)", "P2188|Sistema demasiado rico en ralentí (banco 1)", "P2189|Sistema demasiado pobre en ralentí (banco 2)", "P2190|Sistema demasiado rico en ralentí (banco 2)", "P2195|Sensor O2 (B1S1): señal atorada en pobre", "P2196|Sensor O2 (B1S1): señal atorada en rico", "P2197|Sensor O2 (B2S1): señal atorada en pobre", "P2198|Sensor O2 (B2S1): señal atorada en rico", "P2227|Presión barométrica: rango / desempeño", "P2228|Sensor de presión barométrica: señal baja", "P2229|Sensor de presión barométrica: señal alta", "P2237|Sensor de relación aire/combustible (B1S1): circuito abierto", "P2238|Sensor de relación aire/combustible (B1S1): señal baja", "P2239|Sensor de relación aire/combustible (B1S1): señal alta", "P2243|Voltaje de referencia del sensor de relación A/F (B1S1): falla", "P2251|Sensor de relación A/F (B1S1): circuito de referencia abierto", "P2270|Sensor O2 (B1S2): señal atorada en pobre", "P2271|Sensor O2 (B1S2): señal atorada en rico", "P2272|Sensor O2 (B2S2): señal atorada en pobre", "P2273|Sensor O2 (B2S2): señal atorada en rico", "P2300|Bobina de ignición A: corriente primaria baja", "P2301|Bobina de ignición A: corriente primaria alta", "P2303|Bobina de ignición B: corriente primaria alta", "P2306|Bobina de ignición C: corriente primaria alta", "P2309|Bobina de ignición D: corriente primaria alta", "P2401|Sistema de diagnóstico de fuga EVAP: control de la bomba, circuito bajo", "P2402|Sistema de diagnóstico de fuga EVAP: control de la bomba, circuito alto", "P2404|Bomba de detección de fuga EVAP: desempeño del sensor", "P2420|Válvula de cierre del vapor EVAP: atorada abierta", "P2422|Válvula de cierre del vapor EVAP: atorada cerrada", "P2440|Válvula de aire secundario 1: atorada abierta", "P2441|Válvula de aire secundario 1: atorada cerrada", "P2442|Válvula de aire secundario 2: atorada abierta", "P2443|Válvula de aire secundario 2: atorada cerrada", "P2500|Circuito de la luz del generador: bajo", "P2503|Salida de carga del generador: bajo", "P2504|Salida de carga del generador: alto", "P2610|Temporizador interno de apagado de la computadora: falla", "P2646|Solenoide de cambio de levas de admisión A: desempeño o atorado apagado", "P2647|Solenoide de cambio de levas de admisión A: atorado encendido", "P2A00|Sensor de relación A/F (B1S1): rango / desempeño", "P2A01|Sensor de relación A/F (B1S1): rango / desempeño alto", "C0110|Circuito del motor de la bomba ABS", "C0121|Circuito de la válvula solenoide ABS", "C0245|Señal de velocidad de rueda: frecuencia errática", "C0265|Relé del motor ABS: falla de circuito", "B0001|Circuito del airbag del conductor: etapa 1", "B0010|Circuito del airbag del pasajero: etapa 1", "B0020|Circuito del airbag lateral izquierdo", "B0030|Circuito del airbag lateral derecho", "U0001|Bus de comunicación CAN de alta velocidad", "U0002|Bus CAN de alta velocidad: desempeño", "U0073|Bus de comunicación del módulo de control apagado", "U0074|Bus de comunicación B del módulo de control apagado", "U0100|Pérdida de comunicación con el módulo del motor (ECM/PCM)", "U0101|Pérdida de comunicación con el módulo de la transmisión (TCM)", "U0102|Pérdida de comunicación con la caja de transferencia", "U0121|Pérdida de comunicación con el módulo ABS", "U0126|Pérdida de comunicación con el sensor de ángulo de dirección", "U0140|Pérdida de comunicación con el módulo de carrocería (BCM)", "U0141|Pérdida de comunicación con el módulo de carrocería A", "U0155|Pérdida de comunicación con el tablero de instrumentos", "U0164|Pérdida de comunicación con el módulo de A/C", "U0184|Pérdida de comunicación con el sistema de audio", "U0199|Pérdida de comunicación con el módulo de puertas", "U0401|Datos no válidos recibidos del ECM/PCM", "U0402|Datos no válidos recibidos del TCM", "U0415|Datos no válidos recibidos del módulo ABS", "P1400|Sensor de presión diferencial del colector (Mitsubishi)", "P1500|Circuito del terminal FR del alternador (Mitsubishi)"};

    private ObdDtc() {
    }

    public static List<String> dataLines(String str) {
        ArrayList arrayList = new ArrayList();
        if (str == null) {
            return arrayList;
        }
        for (String str2 : str.split("[\\r\\n]+")) {
            String upperCase = str2.trim().replace(" ", "").toUpperCase();
            if (upperCase.length() != 0) {
                if (upperCase.length() >= 2 && upperCase.charAt(1) == ':') {
                    upperCase = upperCase.substring(2);
                } else if (upperCase.length() == 3 && upperCase.matches("[0-9A-F]{3}")) {
                }
                if (upperCase.matches("[0-9A-F]+") && upperCase.length() % 2 == 0) {
                    arrayList.add(upperCase);
                }
            }
        }
        return arrayList;
    }

    public static boolean isNoData(String str) {
        String upperCase = str == null ? "" : str.toUpperCase();
        return upperCase.contains("NO DATA") || upperCase.contains("UNABLE") || upperCase.contains("ERROR") || upperCase.contains("CAN ERROR") || upperCase.contains("BUS");
    }

    public static boolean hasFramePrefix(String str) {
        return str != null && str.matches("(?s).*(^|[\\r\\n ])[0-9A-F]:.*");
    }

    private static int hex(String str, int i) {
        return Integer.parseInt(str.substring(i, i + 2), 16);
    }

    public static Map<Integer, int[]> parseMode01(String str) {
        int hex;
        ObdPids.Def def;
        HashMap hashMap = new HashMap();
        boolean hasFramePrefix = hasFramePrefix(str);
        List<String> dataLines = dataLines(str);
        if (hasFramePrefix) {
            StringBuilder sb = new StringBuilder();
            Iterator it = dataLines.iterator();
            while (it.hasNext()) {
                sb.append((String) it.next());
            }
            dataLines = new ArrayList();
            dataLines.add(sb.toString());
        }
        for (String str2 : dataLines) {
            int indexOf = str2.indexOf("41");
            if (indexOf >= 0) {
                int i = indexOf + 2;
                while (i + 2 <= str2.length() && (def = ObdPids.get((hex = hex(str2, i)))) != null && i + 2 + (def.n * 2) <= str2.length()) {
                    int[] iArr = new int[def.n];
                    for (int i2 = 0; i2 < def.n; i2++) {
                        iArr[i2] = hex(str2, i + 2 + (i2 * 2));
                    }
                    if (!hashMap.containsKey(Integer.valueOf(hex))) {
                        hashMap.put(Integer.valueOf(hex), iArr);
                    }
                    i += (def.n * 2) + 2;
                }
            }
        }
        return hashMap;
    }

    public static List<Integer> parseSupported(String str, int i) {
        int[] raw = parseMode01Raw(str, i).get(Integer.valueOf(i));
        if (raw == null) {
            return null;
        }
        ArrayList arrayList = new ArrayList();
        long j = ((long) raw[0] << 24) | ((long) raw[1] << 16) | ((long) raw[2] << 8) | raw[3];
        for (int i2 = 1; i2 <= 32; i2++) {
            if (((1 << (32 - i2)) & j) != 0) {
                arrayList.add(Integer.valueOf(i + i2));
            }
        }
        return arrayList;
    }

    private static Map<Integer, int[]> parseMode01Raw(String str, int i) {
        HashMap hashMap = new HashMap();
        Iterator<String> it = dataLines(str).iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            String next = it.next();
            int indexOf = next.indexOf(String.format("41%02X", Integer.valueOf(i)));
            if (indexOf >= 0 && next.length() >= indexOf + 4 + 8) {
                int[] iArr = new int[4];
                for (int i2 = 0; i2 < 4; i2++) {
                    iArr[i2] = hex(next, indexOf + 4 + (i2 * 2));
                }
                hashMap.put(Integer.valueOf(i), iArr);
            }
        }
        return hashMap;
    }

    public static List<String> parseDtcs(String str, String str2) {
        ArrayList arrayList = new ArrayList();
        boolean hasFramePrefix = hasFramePrefix(str);
        List<String> dataLines = dataLines(str);
        if (hasFramePrefix) {
            StringBuilder sb = new StringBuilder();
            Iterator it = dataLines.iterator();
            while (it.hasNext()) {
                sb.append((String) it.next());
            }
            dataLines = new ArrayList();
            dataLines.add(sb.toString());
        }
        for (String str3 : dataLines) {
            if (str3.startsWith(str2)) {
                addCodes(arrayList, str3.substring(str2.length()));
            }
        }
        return arrayList;
    }

    private static void addCodes(List<String> list, String str) {
        boolean z = true;
        int length = str.length() / 2;
        if (length != 0) {
            if (protoKind != 1 && (protoKind != 0 || length % 2 != 1)) {
                z = false;
            }
            for (int i = z ? 2 : 0; i + 4 <= str.length(); i += 4) {
                int hex = hex(str, i);
                int hex2 = hex(str, i + 2);
                if (hex != 0 || hex2 != 0) {
                    String decode = decode(hex, hex2);
                    if (!list.contains(decode)) {
                        list.add(decode);
                    }
                }
            }
        }
    }

    public static List<String> parseDtcsHeaders(String str, String str2) {
        int i;
        ArrayList arrayList = new ArrayList();
        if (str == null) {
            return arrayList;
        }
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (String str3 : str.split("[\\r\\n]+")) {
            String[] split = str3.trim().toUpperCase().split("\\s+");
            if (split.length >= 3 && split[0].matches("[0-9A-F]{3}|[0-9A-F]{8}")) {
                StringBuilder sb = (StringBuilder) linkedHashMap.get(split[0]);
                if (sb == null) {
                    sb = new StringBuilder();
                    linkedHashMap.put(split[0], sb);
                }
                if (split[1].equals("10")) {
                    i = 3;
                } else if (split[1].matches("2[0-9A-F]")) {
                    i = 2;
                } else {
                    i = split[1].matches("0[1-7]") ? 2 : 1;
                }
                while (i < split.length) {
                    if (split[i].matches("[0-9A-F]{2}")) {
                        sb.append(split[i]);
                    }
                    i++;
                }
            }
        }
        Iterator it = linkedHashMap.values().iterator();
        while (it.hasNext()) {
            String sb2 = ((StringBuilder) it.next()).toString();
            if (sb2.startsWith(str2)) {
                addCodes(arrayList, sb2.substring(str2.length()));
            }
        }
        return arrayList;
    }

    public static String decode(int i, int i2) {
        return "" + new char[]{'P', 'C', 'B', 'U'}[(i >> 6) & 3] + ((i >> 4) & 3) + Integer.toHexString(i & 15).toUpperCase() + String.format("%02X", Integer.valueOf(i2));
    }

    public static String describe(String str) {
        String str2;
        if (DB == null) {
            build();
        }
        String str3 = DB.get(str);
        if (str3 == null) {
            if (str.matches("P030[1-9]|P031[0-2]")) {
                return "Fallo de encendido en el cilindro " + Integer.parseInt(str.substring(4), 10);
            }
            if (str.matches("P020[1-9]|P021[0-2]")) {
                return "Circuito del inyector del cilindro " + Integer.parseInt(str.substring(4), 10);
            }
            if (str.matches("P035[1-8]")) {
                return "Circuito de la bobina de encendido " + ((char) ((str.charAt(4) + 'A') - 49));
            }
            char charAt = str.charAt(0);
            boolean z = str.charAt(1) == '0' || str.charAt(1) == '2';
            if (charAt == 'P') {
                str2 = "tren motriz";
            } else {
                str2 = charAt == 'C' ? "chasis (ABS/suspensión)" : charAt == 'B' ? "carrocería (airbag/confort)" : "red de comunicación";
            }
            return (z ? "Código genérico SAE" : "Código específico del fabricante (Mitsubishi)") + " del sistema de " + str2 + ". Consulta el manual de servicio para el detalle.";
        }
        return str3;
    }

    private static void p(String str, String str2) {
        DB.put(str, str2);
    }

    private static void build() {
        DB = new HashMap();
        p("P0011", "Distribución del árbol de levas A sobreavanzada (banco 1)");
        p("P0012", "Distribución del árbol de levas A sobreretrasada (banco 1)");
        p("P0014", "Distribución del árbol de levas B sobreavanzada (banco 1)");
        p("P0016", "Correlación cigüeñal / árbol de levas A (banco 1)");
        p("P0030", "Circuito de control del calefactor del sensor O2 (B1S1)");
        p("P0036", "Circuito de control del calefactor del sensor O2 (B1S2)");
        p("P0100", "Circuito del sensor de flujo de aire (MAF)");
        p("P0101", "Sensor MAF: rango / desempeño");
        p("P0102", "Sensor MAF: señal baja");
        p("P0103", "Sensor MAF: señal alta");
        p("P0105", "Circuito del sensor de presión de admisión (MAP)");
        p("P0106", "Sensor MAP: rango / desempeño");
        p("P0107", "Sensor MAP: señal baja");
        p("P0108", "Sensor MAP: señal alta");
        p("P0110", "Circuito del sensor de temperatura del aire de admisión");
        p("P0111", "Sensor de temperatura de admisión: rango / desempeño");
        p("P0112", "Sensor de temperatura de admisión: señal baja");
        p("P0113", "Sensor de temperatura de admisión: señal alta");
        p("P0115", "Circuito del sensor de temperatura del refrigerante");
        p("P0116", "Sensor de temperatura del refrigerante: rango / desempeño");
        p("P0117", "Sensor de temperatura del refrigerante: señal baja");
        p("P0118", "Sensor de temperatura del refrigerante: señal alta");
        p("P0119", "Sensor de temperatura del refrigerante: intermitente");
        p("P0120", "Circuito del sensor de posición del acelerador A");
        p("P0121", "Sensor de posición del acelerador A: rango / desempeño");
        p("P0122", "Sensor de posición del acelerador A: señal baja");
        p("P0123", "Sensor de posición del acelerador A: señal alta");
        p("P0125", "Temperatura del refrigerante insuficiente para lazo cerrado");
        p("P0128", "Termostato: temperatura del refrigerante por debajo de la regulada");
        p("P0130", "Circuito del sensor O2 (B1S1)");
        p("P0131", "Sensor O2 (B1S1): voltaje bajo");
        p("P0132", "Sensor O2 (B1S1): voltaje alto");
        p("P0133", "Sensor O2 (B1S1): respuesta lenta");
        p("P0134", "Sensor O2 (B1S1): sin actividad");
        p("P0135", "Calefactor del sensor O2 (B1S1): falla de circuito");
        p("P0136", "Circuito del sensor O2 (B1S2)");
        p("P0137", "Sensor O2 (B1S2): voltaje bajo");
        p("P0138", "Sensor O2 (B1S2): voltaje alto");
        p("P0139", "Sensor O2 (B1S2): respuesta lenta");
        p("P0140", "Sensor O2 (B1S2): sin actividad");
        p("P0141", "Calefactor del sensor O2 (B1S2): falla de circuito");
        p("P0150", "Circuito del sensor O2 (B2S1)");
        p("P0171", "Mezcla demasiado pobre (banco 1)");
        p("P0172", "Mezcla demasiado rica (banco 1)");
        p("P0174", "Mezcla demasiado pobre (banco 2)");
        p("P0175", "Mezcla demasiado rica (banco 2)");
        p("P0200", "Circuito de los inyectores");
        p("P0220", "Circuito del sensor de posición del acelerador B");
        p("P0230", "Circuito primario de la bomba de combustible");
        p("P0234", "Sobrepresión del turbo / sobrealimentación");
        p("P0235", "Circuito del sensor de presión del turbo A");
        p("P0236", "Sensor de presión del turbo A: rango / desempeño");
        p("P0237", "Sensor de presión del turbo A: señal baja");
        p("P0238", "Sensor de presión del turbo A: señal alta");
        p("P0243", "Solenoide de wastegate A: mal funcionamiento");
        p("P0245", "Solenoide de wastegate A: señal baja");
        p("P0246", "Solenoide de wastegate A: señal alta");
        p("P0299", "Turbo: presión insuficiente (underboost)");
        p("P0300", "Fallo de encendido aleatorio / múltiple detectado");
        p("P0315", "Variación del cigüeñal no aprendida");
        p("P0325", "Circuito del sensor de detonación 1 (banco 1)");
        p("P0327", "Sensor de detonación 1: señal baja");
        p("P0328", "Sensor de detonación 1: señal alta");
        p("P0335", "Circuito del sensor de posición del cigüeñal A");
        p("P0336", "Sensor de cigüeñal A: rango / desempeño");
        p("P0337", "Sensor de cigüeñal A: señal baja");
        p("P0338", "Sensor de cigüeñal A: señal alta");
        p("P0340", "Circuito del sensor de posición del árbol de levas A (banco 1)");
        p("P0341", "Sensor de árbol de levas A: rango / desempeño");
        p("P0342", "Sensor de árbol de levas A: señal baja");
        p("P0343", "Sensor de árbol de levas A: señal alta");
        p("P0365", "Circuito del sensor de árbol de levas B (banco 1)");
        p("P0400", "Falla en el flujo de recirculación de gases (EGR)");
        p("P0401", "Flujo de EGR insuficiente");
        p("P0402", "Flujo de EGR excesivo");
        p("P0403", "Circuito de control del EGR");
        p("P0410", "Sistema de aire secundario");
        p("P0420", "Eficiencia del catalizador bajo el umbral (banco 1)");
        p("P0421", "Eficiencia del catalizador en calentamiento bajo el umbral (banco 1)");
        p("P0430", "Eficiencia del catalizador bajo el umbral (banco 2)");
        p("P0440", "Sistema de control de emisiones evaporativas (EVAP)");
        p("P0441", "EVAP: flujo de purga incorrecto");
        p("P0442", "EVAP: fuga pequeña detectada");
        p("P0443", "Circuito de la válvula de purga del EVAP");
        p("P0446", "Circuito de ventilación del EVAP");
        p("P0450", "Sensor de presión del sistema EVAP");
        p("P0455", "EVAP: fuga grande detectada (revisa el tapón de gasolina)");
        p("P0456", "EVAP: fuga muy pequeña detectada");
        p("P0460", "Circuito del sensor de nivel de combustible");
        p("P0480", "Circuito de control del ventilador de enfriamiento 1");
        p("P0500", "Sensor de velocidad del vehículo (VSS)");
        p("P0501", "Sensor de velocidad: rango / desempeño");
        p("P0505", "Sistema de control de ralentí");
        p("P0506", "Ralentí más bajo de lo esperado");
        p("P0507", "Ralentí más alto de lo esperado");
        p("P0520", "Circuito del sensor de presión de aceite");
        p("P0562", "Voltaje del sistema bajo");
        p("P0563", "Voltaje del sistema alto");
        p("P0571", "Circuito del interruptor de freno (control crucero)");
        p("P0600", "Falla de comunicación serial");
        p("P0601", "Memoria del módulo de control (checksum)");
        p("P0606", "Falla del procesador del módulo de control");
        p("P0620", "Circuito de control del alternador");
        p("P0650", "Circuito de la luz indicadora (MIL)");
        p("P0700", "Sistema de control de la transmisión");
        p("P0705", "Circuito del sensor de rango de la transmisión (PRNDL)");
        p("P0710", "Circuito del sensor de temperatura del aceite de la transmisión");
        p("P0715", "Circuito del sensor de velocidad de entrada de la transmisión");
        p("P0720", "Circuito del sensor de velocidad de salida de la transmisión");
        p("P0730", "Relación de engranaje incorrecta");
        p("P0750", "Solenoide de cambio A");
        p("P0755", "Solenoide de cambio B");
        p("P2096", "Ajuste de combustible post-catalizador demasiado pobre (banco 1)");
        p("P2097", "Ajuste de combustible post-catalizador demasiado rico (banco 1)");
        p("P2101", "Actuador del acelerador A: rango / desempeño");
        p("P2119", "Cuerpo de aceleración: rango / desempeño");
        p("P2122", "Sensor de pedal D: señal baja");
        p("P2123", "Sensor de pedal D: señal alta");
        p("P2127", "Sensor de pedal E: señal baja");
        p("P2128", "Sensor de pedal E: señal alta");
        p("P2135", "Sensores del acelerador A/B: correlación de voltaje");
        p("P2138", "Sensores de pedal D/E: correlación de voltaje");
        p("P2187", "Sistema demasiado pobre a ralentí (banco 1)");
        p("P2188", "Sistema demasiado rico a ralentí (banco 1)");
        p("P2195", "Sensor O2 (B1S1): señal atascada en pobre");
        p("P2196", "Sensor O2 (B1S1): señal atascada en rico");
        p("P2279", "Fuga de aire en el sistema de admisión");
        p("P2300", "Circuito primario de bobina A: bajo");
        p("P2301", "Circuito primario de bobina A: alto");
        p("U0001", "Bus CAN de alta velocidad: falla de comunicación");
        p("U0073", "Bus de comunicación de control A apagado");
        p("U0100", "Comunicación perdida con el módulo del motor (ECM/PCM)");
        p("U0101", "Comunicación perdida con el módulo de la transmisión (TCM)");
        p("U0121", "Comunicación perdida con el módulo ABS");
        p("U0140", "Comunicación perdida con el módulo de carrocería (BCM)");
        p("U0155", "Comunicación perdida con el tablero de instrumentos");
        p("C0035", "Circuito del sensor de velocidad de rueda delantera izquierda");
        p("C0040", "Circuito del sensor de velocidad de rueda delantera derecha");
        p("C0045", "Circuito del sensor de velocidad de rueda trasera izquierda");
        p("C0050", "Circuito del sensor de velocidad de rueda trasera derecha");
        p("B0001", "Circuito de despliegue del airbag del conductor");
    }

    private static void q(String str, String str2) {
        if (DB.containsKey(str)) {
            return;
        }
        DB.put(str, str2);
    }

    private static void buildMore() {
        for (String str : MORE) {
            int indexOf = str.indexOf(HomeRenderer.HIT_TITLE);
            q(str.substring(0, indexOf), str.substring(indexOf + 1));
        }
    }
}
