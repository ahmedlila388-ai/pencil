package com.example.pencilbattery;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PencilWidget extends AppWidgetProvider {
    private static final String REFRESH = "com.example.pencilbattery.REFRESH";

    @Override
    public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (REFRESH.equals(i.getAction())) update(c);
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        update(c);
    }

    static void update(Context c) {
        int level = Reader.read(c).level;
        String time = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
        v.setTextViewText(R.id.text, "القلم " + (level >= 0 ? level + "%" : "--") + "\n" + time);
        Intent i = new Intent(c, PencilWidget.class).setAction(REFRESH);
        v.setOnClickPendingIntent(R.id.text, PendingIntent.getBroadcast(c, 0, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        AppWidgetManager.getInstance(c).updateAppWidget(new ComponentName(c, PencilWidget.class), v);
    }
}
