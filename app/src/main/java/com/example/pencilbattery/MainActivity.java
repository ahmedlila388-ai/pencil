package com.example.pencilbattery;

import android.Manifest;
import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView text;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        text = new TextView(this);
        text.setTextSize(18);
        text.setPadding(40, 40, 40, 40);
        text.setTextIsSelectable(true);
        ScrollView s = new ScrollView(this);
        s.addView(text);
        setContentView(s);
        if (Build.VERSION.SDK_INT >= 31) {
            requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT}, 1);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        show();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] p, int[] r) {
        show();
    }

    private void show() {
        Reader r = Reader.read(this);
        text.setText("Pencil: " + (r.level >= 0 ? r.level + "%" : "--") + "\n\n" + r.log);
        PencilWidget.update(this);
    }
}
