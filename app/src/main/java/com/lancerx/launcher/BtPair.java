package com.lancerx.launcher;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

final class BtPair {
    private static final String EXTRA_VARIANT = "android.bluetooth.device.extra.PAIRING_VARIANT";
    private static final String PAIRING_REQUEST = "android.bluetooth.device.action.PAIRING_REQUEST";
    private static final String[] PINS = {"1234", "0000", "6789", "1111"};
    private final Context ctx;
    private final Listener l;
    private BluetoothDevice pairing;
    private int pinIdx;
    private boolean registered;
    private final BroadcastReceiver rx = new BroadcastReceiver() { // from class: com.lancerx.launcher.BtPair.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            BluetoothDevice bluetoothDevice = (BluetoothDevice) intent.getParcelableExtra("android.bluetooth.device.extra.DEVICE");
            if ("android.bluetooth.device.action.FOUND".equals(action)) {
                if (bluetoothDevice != null) {
                    BtPair.this.l.onFound(bluetoothDevice);
                    return;
                }
                return;
            }
            if ("android.bluetooth.adapter.action.DISCOVERY_FINISHED".equals(action)) {
                BtPair.this.l.onDiscoveryFinished();
                return;
            }
            if (BtPair.PAIRING_REQUEST.equals(action)) {
                int intExtra = intent.getIntExtra(BtPair.EXTRA_VARIANT, -1);
                if (bluetoothDevice != null && intExtra == 0) {
                    try {
                        bluetoothDevice.setPin(BtPair.PINS[Math.min(BtPair.this.pinIdx, BtPair.PINS.length - 1)].getBytes("UTF-8"));
                        abortBroadcast();
                        return;
                    } catch (Throwable th) {
                        BtPair.this.l.onMessage("El sistema no deja poner el PIN solo; introdúcelo en el cuadro que aparece (1234).");
                        return;
                    }
                }
                return;
            }
            if ("android.bluetooth.device.action.BOND_STATE_CHANGED".equals(action)) {
                int intExtra2 = intent.getIntExtra("android.bluetooth.device.extra.BOND_STATE", Integer.MIN_VALUE);
                int intExtra3 = intent.getIntExtra("android.bluetooth.device.extra.PREVIOUS_BOND_STATE", Integer.MIN_VALUE);
                if (bluetoothDevice != null) {
                    if (intExtra2 == 10 && intExtra3 == 11 && BtPair.this.pairing != null && bluetoothDevice.getAddress().equals(BtPair.this.pairing.getAddress()) && BtPair.this.pinIdx + 1 < BtPair.PINS.length) {
                        BtPair.access$208(BtPair.this);
                        BtPair.this.l.onMessage("Falló; probando PIN " + BtPair.PINS[BtPair.this.pinIdx] + "…");
                        try {
                            bluetoothDevice.createBond();
                            return;
                        } catch (Throwable th2) {
                            return;
                        }
                    }
                    if (intExtra2 == 12) {
                        BtPair.this.l.onMessage("✓ Emparejado.");
                    }
                    BtPair.this.l.onBondChanged(bluetoothDevice, intExtra2);
                }
            }
        }
    };

    interface Listener {
        void onBondChanged(BluetoothDevice bluetoothDevice, int i);

        void onDiscoveryFinished();

        void onFound(BluetoothDevice bluetoothDevice);

        void onMessage(String str);
    }

    static /* synthetic */ int access$208(BtPair btPair) {
        int i = btPair.pinIdx;
        btPair.pinIdx = i + 1;
        return i;
    }

    BtPair(Context context, Listener listener) {
        this.ctx = context.getApplicationContext();
        this.l = listener;
    }

    void register() {
        if (!this.registered) {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction("android.bluetooth.device.action.FOUND");
            intentFilter.addAction("android.bluetooth.adapter.action.DISCOVERY_FINISHED");
            intentFilter.addAction("android.bluetooth.device.action.BOND_STATE_CHANGED");
            intentFilter.addAction(PAIRING_REQUEST);
            intentFilter.setPriority(999);
            this.ctx.registerReceiver(this.rx, intentFilter);
            this.registered = true;
        }
    }

    void unregister() {
        if (this.registered) {
            try {
                this.ctx.unregisterReceiver(this.rx);
            } catch (Throwable th) {
            }
            this.registered = false;
            stopDiscovery();
        }
    }

    boolean startDiscovery() {
        BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
        if (defaultAdapter == null || !defaultAdapter.isEnabled()) {
            return false;
        }
        try {
            if (defaultAdapter.isDiscovering()) {
                defaultAdapter.cancelDiscovery();
            }
            return defaultAdapter.startDiscovery();
        } catch (Throwable th) {
            return false;
        }
    }

    void stopDiscovery() {
        try {
            BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
            if (defaultAdapter == null || !defaultAdapter.isDiscovering()) {
                return;
            }
            defaultAdapter.cancelDiscovery();
        } catch (Throwable th) {
        }
    }

    void pair(BluetoothDevice bluetoothDevice) {
        this.pairing = bluetoothDevice;
        this.pinIdx = 0;
        stopDiscovery();
        if (bluetoothDevice.getBondState() != 12) {
            this.l.onMessage("Emparejando con PIN " + PINS[0] + "…");
            try {
                bluetoothDevice.createBond();
                return;
            } catch (Throwable th) {
                this.l.onMessage("No se pudo iniciar el emparejamiento: " + th.getMessage());
                return;
            }
        }
        this.l.onMessage("Ya está emparejado.");
        this.l.onBondChanged(bluetoothDevice, 12);
    }
}
