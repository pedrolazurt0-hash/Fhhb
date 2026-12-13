
package com.pedrolazurito.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.Locale;

public class PedroWidget extends AppWidgetProvider {

    private static final String GAME_URL =
        "https://pedrolazurt0-hash.github.io/Fhhb/";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null &&
            AppWidgetManager.ACTION_APPWIDGET_UPDATE.equals(intent.getAction())) {

            int[] ids = intent.getIntArrayExtra(
                AppWidgetManager.EXTRA_APPWIDGET_IDS
            );

            if (ids == null || ids.length == 0) {
                ids = AppWidgetManager.getInstance(context)
                    .getAppWidgetIds(
                        new ComponentName(context, PedroWidget.class)
                    );
            }

            onUpdate(context, AppWidgetManager.getInstance(context), ids);
        } else {
            super.onReceive(context, intent);
        }
    }

    @Override
    public void onUpdate(Context context,
                         AppWidgetManager manager,
                         int[] ids) {

        for (int id : ids) {
            RemoteViews views = new RemoteViews(
                context.getPackageName(),
                R.layout.pedro_widget
            );

            Intent loginIntent = new Intent(context, LoginActivity.class);
            PendingIntent loginPending = PendingIntent.getActivity(
                context, 1, loginIntent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                PendingIntent.FLAG_IMMUTABLE
            );
            views.setOnClickPendingIntent(R.id.status, loginPending);

            Intent gameIntent = new Intent(
                Intent.ACTION_VIEW, Uri.parse(GAME_URL)
            );
            PendingIntent gamePending = PendingIntent.getActivity(
                context, 0, gameIntent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                PendingIntent.FLAG_IMMUTABLE
            );
            views.setOnClickPendingIntent(R.id.open_game, gamePending);

            if (WidgetPrefs.getToken(context).isEmpty()) {
                views.setTextViewText(R.id.status,
                    "Нажми сюда, чтобы войти в аккаунт");
                manager.updateAppWidget(id, views);
                continue;
            }

            views.setTextViewText(R.id.status, "Загружаем данные...");
            manager.updateAppWidget(id, views);

            new Thread(() -> {
                try {
                    JSONArray profileData = SupabaseWidget.get(
                        context, "profiles", "coins"
                    );
                    JSONArray petData = SupabaseWidget.get(
    context, "christmas_pass_items",
    "display_name,pet_lives",
    "is_equipped=eq.true"
);
                    JSONArray petData = SupabaseWidget.get(
                        context, "christmas_pass_items",
                        "display_name,pet_lives"
                    );

                    JSONObject profile = profileData.getJSONObject(0);

                    long coins = profile.optLong("coins", 0);
                    long gems = passData.length() > 0
                        ? passData.getJSONObject(0).optLong("gems", 0)
                        : 0;

                    String petName = "Нет питомца";
                    String lives = "—";

                    if (petData.length() > 0) {
                        JSONObject pet = petData.getJSONObject(0);
                        petName = pet.optString("display_name", "Питомец");
                        lives = pet.isNull("pet_lives")
                            ? "—"
                            : String.valueOf(pet.optInt("pet_lives"));
                    }

                    NumberFormat format =
                        NumberFormat.getIntegerInstance(new Locale("ru", "RU"));

                    views.setTextViewText(R.id.coins,
                        "🪙 Монеты: " + format.format(coins));
                    views.setTextViewText(R.id.gems,
                        "💎 Гемы: " + format.format(gems));
                    views.setTextViewText(R.id.pet,
                        "🐱 Питомец: " + petName);
                    views.setTextViewText(R.id.lives,
                        "❤️ Жизни: " + lives);
                    views.setTextViewText(R.id.status, "Данные обновлены");

                } catch (Exception e) {
                    views.setTextViewText(R.id.status,
                        "Не удалось загрузить данные. Нажми сюда для входа.");
                }

                manager.updateAppWidget(id, views);
            }).start();
        }
    }
}
