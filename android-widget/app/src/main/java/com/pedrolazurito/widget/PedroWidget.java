package com.pedrolazurito.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;

public class PedroWidget extends AppWidgetProvider {

    private static final String GAME_URL =
        "https://pedrolazurt0-hash.github.io/Fhhb/";

    @Override
    public void onUpdate(Context context,
            AppWidgetManager manager, int[] ids) {

        for (int id : ids) {
            RemoteViews views = new RemoteViews(
                context.getPackageName(),
                com.pedrolazurito.widget.R.layout.pedro_widget
            );

            Intent intent = new Intent(
                Intent.ACTION_VIEW,
                Uri.parse(GAME_URL)
            );

            PendingIntent pending = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                PendingIntent.FLAG_IMMUTABLE
            );

            views.setOnClickPendingIntent(
                R.id.open_game, pending
            );

            manager.updateAppWidget(id, views);
        }
    }
}
