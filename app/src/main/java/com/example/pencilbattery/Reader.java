package com.example.pencilbattery;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.BatteryState;
import android.os.Build;
import android.view.InputDevice;
import java.util.Locale;

class Reader {
    int level = -1;
    final StringBuilder log = new StringBuilder();

    static boolean isPencil(String name) {
        return name != null && name.toLowerCase(Locale.ROOT).contains("pencil");
    }

    static Reader read(Context c) {
        Reader r = new Reader();
        r.log.append("Android API: ").append(Build.VERSION.SDK_INT).append("\n\nInput devices:\n");
        if (Build.VERSION.SDK_INT >= 31) {
            for (int id : InputDevice.getDeviceIds()) {
                InputDevice d = InputDevice.getDevice(id);
                if (d == null) continue;
                BatteryState b = d.getBatteryState();
                float cap = b.getCapacity();
                boolean has = b.isPresent() && !Float.isNaN(cap);
                int p = has ? Math.round(cap * 100) : -1;
                boolean stylus = d.supportsSource(InputDevice.SOURCE_STYLUS);
                r.log.append(d.getName()).append(stylus ? " [stylus]" : "")
                     .append(" -> ").append(has ? p + "%" : "no battery info").append("\n");
                if (has && (stylus || isPencil(d.getName()))) r.level = p;
            }
        } else {
            r.log.append("needs Android 12\n");
        }
        r.log.append("\nBluetooth devices:\n");
        if (Build.VERSION.SDK_INT >= 31 && c.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                != PackageManager.PERMISSION_GRANTED) {
            r.log.append("permission not granted\n");
            return r;
        }
        try {
            BluetoothAdapter a = BluetoothAdapter.getDefaultAdapter();
            if (a == null) return r;
            for (BluetoothDevice d : a.getBondedDevices()) {
                int p = -1;
                try {
                    p = (Integer) BluetoothDevice.class.getMethod("getBatteryLevel").invoke(d);
                } catch (Exception e) {
                    r.log.append("read error: ").append(e.getClass().getSimpleName()).append("\n");
                }
                r.log.append(d.getName()).append(" -> ").append(p >= 0 ? p + "%" : "no battery info").append("\n");
                if (r.level < 0 && p >= 0 && isPencil(d.getName())) r.level = p;
            }
        } catch (Exception e) {
            r.log.append("error: ").append(e).append("\n");
        }
        return r;
    }
}
