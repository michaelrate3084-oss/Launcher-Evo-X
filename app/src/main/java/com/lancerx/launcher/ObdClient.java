package com.lancerx.launcher;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.os.SystemClock;
import com.lancerx.launcher.ObdData;
import com.lancerx.launcher.ObdPids;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class ObdClient implements Runnable {
    private static volatile ObdClient current;
    private final Context ctx;
    private Link link;
    private final String mac;
    private boolean multi = true;
    private int multiFail;
    private volatile boolean running;
    private Thread thread;
    private static final UUID SPP = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private static final Pattern NUM = Pattern.compile("(\\d+(?:\\.\\d+)?)");
    private static final ConcurrentLinkedQueue<Task> TASKS = new ConcurrentLinkedQueue<>();
    // Solo lo esencial, para que todo se actualice seguido y sin cortes:
    // rápido = RPM, velocidad, acelerador, carga y flujo de aire (consumo);
    // medio = refrigerante, aire de admisión, combustible y voltaje.
    private static final int[] FAST = {12, 13, 17, 4, 16};
    private static final int[] MID = {5, 15, 47, 66};

    interface Task {
        void run(Link link) throws Exception;
    }

    ObdClient(Context context, String str) {
        this.ctx = context.getApplicationContext();
        this.mac = str.trim();
    }

    static boolean submit(Task task) {
        if (current == null || !ObdData.connected) {
            return false;
        }
        TASKS.add(task);
        return true;
    }

    void start() {
        this.running = true;
        current = this;
        this.thread = new Thread(this, "obd");
        this.thread.setDaemon(true);
        this.thread.start();
    }

    void stop() {
        this.running = false;
        if (current == this) {
            current = null;
        }
        if (this.link != null) {
            this.link.close();
        }
        this.link = null;
        Telemetry.obdConnected = false;
        ObdData.connected = false;
        if (this.thread != null) {
            this.thread.interrupt();
        }
    }

    static final class Link {
        InputStream in;
        OutputStream out;
        BluetoothSocket sock;

        Link() {
        }

        void close() {
            try {
                if (this.sock != null) {
                    this.sock.close();
                }
            } catch (Throwable th) {
            }
            this.sock = null;
            this.in = null;
            this.out = null;
        }

        String send(String str, int i) throws Exception {
            while (this.in.available() > 0) {
                this.in.read();
            }
            this.out.write((str + "\r").getBytes("US-ASCII"));
            this.out.flush();
            StringBuilder sb = new StringBuilder();
            long elapsedRealtime = SystemClock.elapsedRealtime() + i;
            while (SystemClock.elapsedRealtime() < elapsedRealtime) {
                if (this.in.available() > 0) {
                    int read = this.in.read();
                    if (read == 62) {
                        break;
                    }
                    if (read == 13 || read == 10) {
                        if (sb.length() > 0 && sb.charAt(sb.length() - 1) != '\n') {
                            sb.append('\n');
                        }
                    } else if (read >= 32) {
                        sb.append((char) read);
                    }
                } else {
                    SystemClock.sleep(8L);
                }
            }
            String sb2 = sb.toString();
            ObdData.reqCount++;
            if (sb2.trim().length() == 0) {
                ObdData.blankCount++;
            }
            if (sb2.trim().length() == 0 || sb2.contains("?") || sb2.contains("NO DATA") || sb2.contains("ERROR") || sb2.contains("UNABLE")) {
                ObdData.errCount++;
            } else {
                ObdData.okCount++;
            }
            ObdData.trace(str + "  →  " + sb2.replace("\n", " ¦ ").trim() + "   (" + (SystemClock.elapsedRealtime() - (elapsedRealtime - i)) + " ms)");
            return sb2;
        }
    }

    static Link open(BluetoothAdapter adapter, BluetoothDevice dev, StringBuilder log) {
        String[] names = {"SPP inseguro", "SPP seguro", "canal 1 (oculto)", "canal 1 inseguro (oculto)"};
        for (int i = 0; i < 4; i++) {
            BluetoothSocket sock = null;
            try {
                adapter.cancelDiscovery();
                switch (i) {
                    case 0: sock = dev.createInsecureRfcommSocketToServiceRecord(SPP); break;
                    case 1: sock = dev.createRfcommSocketToServiceRecord(SPP); break;
                    case 2: sock = (BluetoothSocket) dev.getClass().getMethod("createRfcommSocket", Integer.TYPE).invoke(dev, 1); break;
                    default: sock = (BluetoothSocket) dev.getClass().getMethod("createInsecureRfcommSocket", Integer.TYPE).invoke(dev, 1); break;
                }
                sock.connect();
                Link link = new Link();
                link.sock = sock;
                link.in = sock.getInputStream();
                link.out = sock.getOutputStream();
                if (log != null) {
                    log.append("Conectado con método: ").append(names[i]).append('\n');
                }
                return link;
            } catch (Throwable th) {
                if (log != null) {
                    log.append("✗ ").append(names[i]).append(": ").append(String.valueOf(th.getMessage())).append('\n');
                }
                if (sock != null) {
                    try { sock.close(); } catch (Throwable ignored) { }
                }
                SystemClock.sleep(300L);
            }
        }
        return null;
    }

    @Override // java.lang.Runnable
    public void run() {
        while (this.running) {
            try {
                connect();
                scan();
                Telemetry.obdConnected = true;
                Telemetry.obdStatus = "OBD conectado · " + ObdData.supportedNumericCount() + " sensores";
                poll();
            } catch (Throwable th) {
                Telemetry.obdStatus = "OBD: " + String.valueOf(th.getMessage()) + " (reintentando…)";
            }
            if (this.link != null) {
                this.link.close();
            }
            this.link = null;
            Telemetry.obdConnected = false;
            ObdData.connected = false;
            for (int i = 0; i < 50 && this.running; i++) {
                SystemClock.sleep(100L);
            }
        }
        Telemetry.obdStatus = "OBD desactivado";
    }

    private void connect() throws Exception {
        BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
        if (defaultAdapter == null) {
            throw new Exception("esta unidad no expone Bluetooth de Android");
        }
        if (!defaultAdapter.isEnabled()) {
            throw new Exception("Bluetooth de Android apagado");
        }
        BluetoothDevice remoteDevice = defaultAdapter.getRemoteDevice(this.mac);
        Telemetry.obdStatus = "OBD: conectando…";
        StringBuilder sb = new StringBuilder();
        Link open = open(defaultAdapter, remoteDevice, sb);
        if (open == null) {
            throw new Exception(sb.toString().trim().replace('\n', ' '));
        }
        this.link = open;
        ObdData.reset();
        for (String str : new String[]{"ATZ", "ATE0", "ATL0", "ATS0", "ATH0", "ATAT2", "ATSP0"}) {
            String send = open.send(str, str.equals("ATZ") ? 3000 : 1500);
            if (str.equals("ATZ")) {
                ObdData.adapter = send.replace("\n", " ").trim();
            }
        }
        ObdData.connected = true;
    }

    private void scan() throws Exception {
        Telemetry.obdStatus = "OBD: buscando el auto (llave en contacto)…";
        boolean ok = false;
        int base = 0;
        while (base <= 192 && this.running) {
            String resp = this.link.send(String.format("01%02X", base), base == 0 ? 12000 : 4000);
            java.util.List<Integer> sup = ObdDtc.parseSupported(resp, base);
            if (sup == null) {
                if (base == 0) {
                    throw new Exception("el escáner no recibe respuesta del auto (¿llave en contacto?) — " + resp.replace("\n", " ").trim());
                }
                break;
            }
            for (Integer pid : sup) {
                ObdData.supported[pid.intValue()] = true;
            }
            ok = true;
            if (!sup.contains(Integer.valueOf(base + 32))) {
                break;
            }
            base += 32;
        }
        ObdData.supported[1] = true;
        ObdData.protocol = protocolName(this.link.send("ATDPN", 1500).replace("\n", " ").trim());
        if (ObdData.protocol.startsWith("CAN")) {
            ObdDtc.protoKind = 1;
        } else {
            ObdDtc.protoKind = ObdData.protocol.length() > 0 ? 2 : 0;
        }
        readSpecial();
        ObdData.scanned = ok;
        ObdData.sample();
    }

    private static String protocolName(String str) {
        String trim = str.replace("A", "").trim();
        switch (trim.length() > 0 ? trim.charAt(0) : '?') {
            case '1':
                return "SAE J1850 PWM";
            case '2':
                return "SAE J1850 VPW";
            case '3':
                return "ISO 9141-2";
            case '4':
            case '5':
                return "ISO 14230 (KWP2000)";
            case '6':
                return "CAN 11 bit 500 kbps";
            case '7':
                return "CAN 29 bit 500 kbps";
            case '8':
                return "CAN 11 bit 250 kbps";
            case '9':
                return "CAN 29 bit 250 kbps";
            default:
                return str;
        }
    }

    private void readSpecial() throws Exception {
        int[] iArr;
        for (int i : new int[]{1, 3, 28, 81}) {
            if (ObdData.supported[i] && (iArr = ObdDtc.parseMode01(this.link.send(String.format("01%02X", Integer.valueOf(i)), 2500)).get(Integer.valueOf(i))) != null) {
                ObdData.put(i, iArr, SystemClock.elapsedRealtime());
            }
        }
    }

    private int[] pick(int[] iArr) {
        int i = 0;
        ArrayList arrayList = new ArrayList();
        for (int i2 : iArr) {
            if (ObdData.supported[i2] && ObdPids.isNumeric(i2)) {
                arrayList.add(Integer.valueOf(i2));
            }
        }
        int[] iArr2 = new int[arrayList.size()];
        while (true) {
            int i3 = i;
            if (i3 >= iArr2.length) {
                return iArr2;
            }
            iArr2[i3] = ((Integer) arrayList.get(i3)).intValue();
            i = i3 + 1;
        }
    }

    private void poll() throws Exception {
        int i;
        long j;
        int[] pick = pick(FAST);
        int[] pick2 = pick(MID);
        ArrayList arrayList = new ArrayList();
        for (ObdPids.Def def : ObdPids.LIST) {
            int i2 = def.pid;
            if (ObdData.supported[i2]) {
                boolean z = false;
                for (int i3 : pick) {
                    if (i3 == i2) {
                        z = true;
                    }
                }
                for (int i4 : pick2) {
                    if (i4 == i2) {
                        z = true;
                    }
                }
                // Ya no se rotan los demás PIDs: así los esenciales no se interrumpen.
            }
        }
        int[] iArr = new int[arrayList.size()];
        int i5 = 0;
        while (true) {
            int i6 = i5;
            if (i6 >= iArr.length) {
                break;
            }
            iArr[i6] = ((Integer) arrayList.get(i6)).intValue();
            i5 = i6 + 1;
        }
        long elapsedRealtime = SystemClock.elapsedRealtime();
        long j2 = 0;
        int i7 = 0;
        int i8 = 0;
        int i9 = 0;
        int i10 = 0;
        long j3 = ObdData.reqCount;
        long j4 = ObdData.blankCount;
        long j5 = elapsedRealtime;
        long j6 = elapsedRealtime;
        long j7 = elapsedRealtime;
        long j8 = elapsedRealtime;
        while (this.running) {
            while (true) {
                Task poll = TASKS.poll();
                if (poll == null) {
                    break;
                }
                try {
                    poll.run(this.link);
                } catch (Throwable th) {
                    ObdData.dtcStatus = "Error: " + th.getMessage();
                    ObdData.busy = false;
                }
                j8 = SystemClock.elapsedRealtime();
            }
            int request = i9 + request(pick);
            if (pick2.length > 0) {
                int[] iArr2 = new int[Math.min(3, pick2.length)];
                for (int i11 = 0; i11 < iArr2.length; i11++) {
                    iArr2[i11] = pick2[(i7 + i11) % pick2.length];
                }
                i7 = (iArr2.length + i7) % pick2.length;
                i = request(iArr2) + request;
            } else {
                i = request;
            }
            if (iArr.length > 0) {
                int[] iArr3 = new int[Math.min(3, iArr.length)];
                for (int i12 = 0; i12 < iArr3.length; i12++) {
                    iArr3[i12] = iArr[(i8 + i12) % iArr.length];
                }
                i8 = (iArr3.length + i8) % iArr.length;
                i9 = i + request(iArr3);
            } else {
                i9 = i;
            }
            long elapsedRealtime2 = SystemClock.elapsedRealtime();
            ObdData.loopAt = elapsedRealtime2;
            long j9 = ObdData.reqCount - j3;
            long j10 = ObdData.blankCount - j4;
            if (j9 <= 0 || j10 < j9) {
                i10 = 0;
            } else {
                i10++;
                if (i10 >= 6) {
                    throw new Exception("el adaptador dejó de responder");
                }
            }
            j3 = ObdData.reqCount;
            long j11 = ObdData.blankCount;
            if (ObdData.supported[5] && !Float.isNaN(ObdData.v[5])) {
                Telemetry.coolantC = ObdData.v[5];
            }
            if (ObdData.supported[13] && !Float.isNaN(ObdData.v[13])) {
                Telemetry.obdKmh = ObdData.v[13];
                Telemetry.obdAt = elapsedRealtime2;
            }
            if (!Float.isNaN(ObdData.v[66])) {
                Telemetry.batteryV = ObdData.v[66];
            }
            if (ObdData.supported[16] && !Float.isNaN(ObdData.v[16])) {
                float f = (elapsedRealtime2 - j8) / 1000.0f;
                if (f < 10.0f) {
                    Telemetry.addFuel(f * (ObdData.v[16] / 10951.5f));
                }
                j8 = elapsedRealtime2;
            }
            if (elapsedRealtime2 - j2 > 5000) {
                Matcher matcher = NUM.matcher(this.link.send("ATRV", 1200));
                if (matcher.find()) {
                    float parseFloat = Float.parseFloat(matcher.group(1));
                    if (parseFloat > 5.0f && parseFloat < 20.0f) {
                        ObdData.adapterV = parseFloat;
                        if (Float.isNaN(ObdData.v[66])) {
                            Telemetry.batteryV = parseFloat;
                        }
                    }
                }
                j = elapsedRealtime2;
            } else {
                j = j2;
            }
            if (elapsedRealtime2 - j6 > 4000) {
                readSpecial();
                j6 = elapsedRealtime2;
            }
            if (elapsedRealtime2 - j7 >= 1000) {
                ObdData.sample();
                j7 = elapsedRealtime2;
                ObdLogger.row();
            }
            if (elapsedRealtime2 - j5 >= 2000) {
                ObdData.pollsPerSec = Math.round((i9 * 1000.0f) / (elapsedRealtime2 - j5));
                i9 = 0;
                j5 = elapsedRealtime2;
            }
            SystemClock.sleep(15L);
            j4 = j11;
            j2 = j;
        }
    }

    private int request(int[] iArr) throws Exception {
        int i = 0;
        for (int i2 = 0; i2 < iArr.length; i2 += 6) {
            int[] iArr2 = new int[Math.min(6, iArr.length - i2)];
            System.arraycopy(iArr, i2, iArr2, 0, iArr2.length);
            i += requestChunk(iArr2);
        }
        return i;
    }

    private int requestChunk(int[] pids) throws Exception {
        long t = SystemClock.elapsedRealtime();
        int got = 0;
        if (this.multi && pids.length > 1) {
            StringBuilder cmd = new StringBuilder("01");
            for (int pid : pids) {
                cmd.append(String.format("%02X", Integer.valueOf(pid)));
            }
            String resp = this.link.send(cmd.toString(), 2500);
            Map<Integer, int[]> vals = ObdDtc.parseMode01(resp);
            for (int pid : pids) {
                int[] v = vals.get(Integer.valueOf(pid));
                if (v != null) {
                    ObdData.put(pid, v, t);
                    got++;
                }
            }
            if (got == pids.length) {
                this.multiFail = 0;
                return got;
            }
            if (resp.contains("?") || ++this.multiFail >= 3) {
                this.multi = false;
            }
        }
        for (int pid : pids) {
            if (ObdData.at[pid] == t) continue;
            int[] v = ObdDtc.parseMode01(this.link.send(String.format("01%02X", Integer.valueOf(pid)), 1500)).get(Integer.valueOf(pid));
            if (v != null) {
                ObdData.put(pid, v, SystemClock.elapsedRealtime());
                got++;
            }
        }
        return got;
    }

    private static String askDtc(Link link, String str) throws Exception {
        String str2 = "";
        for (int i = 0; i < 3; i++) {
            str2 = link.send(str, 7000);
            String upperCase = str2.toUpperCase();
            if (!(upperCase.contains("BUSY") || upperCase.contains("BUFFER FULL") || upperCase.contains("STOPPED") || upperCase.contains("CAN ERROR") || upperCase.trim().length() == 0 || upperCase.contains("?"))) {
                break;
            }
            try {
                Thread.sleep(400L);
            } catch (InterruptedException e) {
            }
        }
        return str2;
    }

    public static ObdData.Dtcs readAllDtcs(Link link) throws Exception {
        ObdData.Dtcs dtcs = new ObdData.Dtcs();
        dtcs.raw3 = askDtc(link, "03");
        dtcs.stored.addAll(ObdDtc.parseDtcs(dtcs.raw3, "43"));
        dtcs.raw7 = askDtc(link, "07");
        dtcs.pending.addAll(ObdDtc.parseDtcs(dtcs.raw7, "47"));
        dtcs.rawA = askDtc(link, "0A");
        dtcs.permanent.addAll(ObdDtc.parseDtcs(dtcs.rawA, "4A"));
        Map<Integer, int[]> parseMode01 = ObdDtc.parseMode01(link.send("0101", 3000));
        if (parseMode01.get(1) != null) {
            ObdData.put(1, parseMode01.get(1), SystemClock.elapsedRealtime());
            dtcs.milCount = parseMode01.get(1)[0] & 127;
        }
        boolean z = dtcs.stored.isEmpty() && dtcs.pending.isEmpty() && dtcs.permanent.isEmpty();
        if (z && dtcs.milCount != 0) {
            try {
                link.send("ATH1", 1500);
                String askDtc = askDtc(link, "03");
                String askDtc2 = askDtc(link, "07");
                String askDtc3 = askDtc(link, "0A");
                dtcs.stored.addAll(ObdDtc.parseDtcsHeaders(askDtc, "43"));
                dtcs.pending.addAll(ObdDtc.parseDtcsHeaders(askDtc2, "47"));
                dtcs.permanent.addAll(ObdDtc.parseDtcsHeaders(askDtc3, "4A"));
                if (dtcs.stored.isEmpty() && dtcs.pending.isEmpty() && dtcs.permanent.isEmpty()) {
                    dtcs.raw3 += "\n[H1] " + askDtc;
                    dtcs.raw7 += "\n[H1] " + askDtc2;
                }
            } finally {
                link.send("ATH0", 1500);
            }
        }
        if (z && dtcs.milCount > 0 && dtcs.stored.isEmpty() && dtcs.pending.isEmpty() && dtcs.permanent.isEmpty()) {
            dtcs.error = "La computadora indica " + dtcs.milCount + " código(s) pero no se pudo decodificar la lista. Revisa las respuestas crudas abajo.";
        }
        dtcs.at = System.currentTimeMillis();
        return dtcs;
    }

    static boolean readDtcs() {
        return submit(new Task() { // from class: com.lancerx.launcher.ObdClient.1
            @Override // com.lancerx.launcher.ObdClient.Task
            public void run(Link link) throws Exception {
                String str;
                ObdData.busy = true;
                ObdData.dtcStatus = "Leyendo códigos…";
                try {
                    ObdData.Dtcs readAllDtcs = ObdClient.readAllDtcs(link);
                    ObdData.dtcs = readAllDtcs;
                    boolean z = readAllDtcs.stored.isEmpty() && readAllDtcs.pending.isEmpty() && readAllDtcs.permanent.isEmpty();
                    if (readAllDtcs.error.length() > 0) {
                        str = readAllDtcs.error;
                    } else {
                        str = z ? "Sin códigos de falla guardados en este momento" : "Lectura completa";
                    }
                    ObdData.dtcStatus = str;
                } finally {
                    ObdData.busy = false;
                }
            }
        });
    }

    static boolean clearDtcs() {
        return submit(new Task() { // from class: com.lancerx.launcher.ObdClient.2
            @Override // com.lancerx.launcher.ObdClient.Task
            public void run(Link link) throws Exception {
                ObdData.busy = true;
                ObdData.dtcStatus = "Borrando códigos…";
                try {
                    ObdData.Dtcs readAllDtcs = ObdClient.readAllDtcs(link);
                    StringBuilder sb = new StringBuilder();
                    Iterator<String> it = readAllDtcs.stored.iterator();
                    while (it.hasNext()) {
                        sb.append(it.next()).append(' ');
                    }
                    Iterator<String> it2 = readAllDtcs.pending.iterator();
                    while (it2.hasNext()) {
                        sb.append(it2.next()).append("(pend) ");
                    }
                    Iterator<String> it3 = readAllDtcs.permanent.iterator();
                    while (it3.hasNext()) {
                        sb.append(it3.next()).append("(perm) ");
                    }
                    ObdData.lastCleared = sb.length() == 0 ? "" : sb.toString().trim();
                    String send = link.send("04", 8000);
                    ObdData.dtcStatus = send.replace(" ", "").replace("\n", "").contains("44") ? "Códigos borrados. La luz Check Engine debe apagarse." : "El auto no aceptó borrar (apaga el motor, deja la llave en contacto y reintenta): " + send.replace("\n", " ").trim();
                    ObdData.dtcs = ObdClient.readAllDtcs(link);
                } finally {
                    ObdData.busy = false;
                }
            }
        });
    }

    static boolean readFreezeFrame() {
        return submit(new Task() { // from class: com.lancerx.launcher.ObdClient.3
            @Override // com.lancerx.launcher.ObdClient.Task
            public void run(Link link) throws Exception {
                ObdData.busy = true;
                try {
                    StringBuilder sb = new StringBuilder();
                    String str = "";
                    for (String str2 : ObdDtc.dataLines(link.send("020200", 3000))) {
                        int indexOf = str2.indexOf("420200");
                        str = (indexOf < 0 || str2.length() < indexOf + 10) ? str : ObdDtc.decode(Integer.parseInt(str2.substring(indexOf + 6, indexOf + 8), 16), Integer.parseInt(str2.substring(indexOf + 8, indexOf + 10), 16));
                    }
                    if (str.length() == 0 || str.equals("P0000")) {
                        ObdData.freeze = "Sin datos congelados guardados.";
                        return;
                    }
                    sb.append("Falla que los generó: ").append(str).append(" — ").append(ObdDtc.describe(str)).append('\n');
                    for (int i : new int[]{4, 5, 11, 12, 13, 14, 15, 16, 17, 6, 7}) {
                        ObdPids.Def def = ObdPids.get(i);
                        Iterator<String> it = ObdDtc.dataLines(link.send(String.format("02%02X00", Integer.valueOf(i)), 2500)).iterator();
                        while (true) {
                            if (!it.hasNext()) {
                                break;
                            }
                            String next = it.next();
                            int indexOf2 = next.indexOf(String.format("42%02X00", Integer.valueOf(i)));
                            if (indexOf2 >= 0 && next.length() >= indexOf2 + 6 + (def.n * 2)) {
                                int[] iArr = new int[def.n];
                                for (int i2 = 0; i2 < def.n; i2++) {
                                    iArr[i2] = Integer.parseInt(next.substring(indexOf2 + 6 + (i2 * 2), indexOf2 + 8 + (i2 * 2)), 16);
                                }
                                sb.append(def.name).append(": ").append(ObdPids.format(i, ObdPids.decode(i, iArr))).append(' ').append(def.unit).append('\n');
                            }
                        }
                    }
                    ObdData.freeze = sb.toString().trim();
                } finally {
                    ObdData.busy = false;
                }
            }
        });
    }

    static boolean readVin() {
        return submit(new Task() { // from class: com.lancerx.launcher.ObdClient.4
            @Override // com.lancerx.launcher.ObdClient.Task
            public void run(Link link) throws Exception {
                String send = link.send("0902", 5000);
                StringBuilder sb = new StringBuilder();
                Iterator<String> it = ObdDtc.dataLines(send).iterator();
                while (it.hasNext()) {
                    sb.append(it.next());
                }
                int indexOf = sb.indexOf("4902");
                if (indexOf >= 0) {
                    String substring = sb.substring(indexOf + 4);
                    StringBuilder sb2 = new StringBuilder();
                    for (int i = 0; i + 2 <= substring.length(); i += 2) {
                        int parseInt = Integer.parseInt(substring.substring(i, i + 2), 16);
                        if ((parseInt >= 48 && parseInt <= 57) || (parseInt >= 65 && parseInt <= 90)) {
                            sb2.append((char) parseInt);
                        }
                    }
                    String sb3 = sb2.toString();
                    if (sb3.length() > 17) {
                        sb3 = sb3.substring(sb3.length() - 17);
                    }
                    ObdData.vin = sb3;
                }
            }
        });
    }

    static int[] parsePid(String str, String str2, int i) {
        return ObdDtc.parseMode01(str).get(Integer.valueOf(Integer.parseInt(str2.substring(2), 16)));
    }

    static String selfTest(String str) {
        String str2;
        StringBuilder sb = new StringBuilder();
        BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
        if (defaultAdapter == null) {
            return "✗ Esta unidad NO expone el Bluetooth de Android a las apps (su Bluetooth es un módulo aparte, solo para llamadas/música).\nOpciones: usar un adaptador OBD-II por WiFi o USB, o conectar el escáner a un teléfono.";
        }
        sb.append("Bluetooth de Android: ").append(defaultAdapter.isEnabled() ? "encendido" : "APAGADO").append('\n');
        if (!defaultAdapter.isEnabled()) {
            sb.append("→ Pulsa «Encender Bluetooth de Android» y repite la prueba.");
            return sb.toString();
        }
        try {
            BluetoothDevice remoteDevice = defaultAdapter.getRemoteDevice(str.trim().toUpperCase());
            if (remoteDevice.getBondState() == 12) {
                str2 = "emparejado";
            } else {
                str2 = remoteDevice.getBondState() == 11 ? "emparejando…" : "NO emparejado";
            }
            sb.append("Dispositivo ").append(remoteDevice.getName() == null ? "(sin nombre)" : remoteDevice.getName()).append(" ").append(str).append(": ").append(str2).append('\n');
            Link open = open(defaultAdapter, remoteDevice, sb);
            if (open == null) {
                sb.append("\nNo se pudo abrir la conexión. Revisa: 1) el escáner está enchufado y con la llave en ACC/encendido, 2) está emparejado (PIN 1234 o 0000), ").append("3) no está conectado a otro teléfono, 4) la MAC es la correcta.");
                return sb.toString();
            }
            try {
                sb.append("ATZ → ").append(open.send("ATZ", 3000).replace("\n", " ").trim()).append('\n');
                open.send("ATE0", 1500);
                open.send("ATL0", 1500);
                open.send("ATS0", 1500);
                open.send("ATH0", 1500);
                open.send("ATSP0", 1500);
                sb.append("ATRV (voltaje) → ").append(open.send("ATRV", 1500).replace("\n", " ").trim()).append('\n');
                String trim = open.send("0100", 8000).replace("\n", " ").trim();
                sb.append("0100 (PIDs) → ").append(trim).append('\n');
                int[] tempPid = parsePid(open.send("0105", 3000), "0105", 1);
                sb.append("Temp. motor → ").append(tempPid == null ? "sin dato (¿llave en contacto y motor?)" : (tempPid[0] - 40) + " °C").append('\n');
                int[] parsePid = parsePid(open.send("010D", 3000), "010D", 1);
                sb.append("Velocidad → ").append(parsePid == null ? "sin dato" : parsePid[0] + " km/h").append('\n');
                int[] mafPid = parsePid(open.send("0110", 3000), "0110", 2);
                sb.append("Flujo de aire (consumo) → ").append(mafPid == null ? "sin dato (este auto puede no reportarlo)" : ((mafPid[1] + (mafPid[0] * 256)) / 100.0f) + " g/s").append('\n');
                sb.append((trim.contains("UNABLE") || trim.contains("ERROR")) ? "\n⚠ El escáner responde pero no habla con el auto: pon la llave en contacto/arranca." : "\n✓ Conexión correcta.");
            } catch (Throwable th) {
                sb.append("Error durante la prueba: ").append(String.valueOf(th.getMessage()));
            } finally {
                open.close();
            }
            return sb.toString();
        } catch (Throwable th2) {
            return "✗ La dirección «" + str + "» no es una MAC válida (formato AA:BB:CC:DD:EE:FF).";
        }
    }
}
