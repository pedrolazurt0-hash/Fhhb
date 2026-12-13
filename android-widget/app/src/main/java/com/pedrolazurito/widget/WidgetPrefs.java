package com.pedrolazurito.widget;

import android.content.Context;
import android.content.SharedPreferences;

public class WidgetPrefs {

    public static void save(Context context,
            String token, String userId) {

        SharedPreferences prefs =
            context.getSharedPreferences("pedro_widget", 0);

        prefs.edit()
            .putString("token", token)
            .putString("user_id", userId)
            .apply();
    }

    public static String getToken(Context context) {
        return context.getSharedPreferences("pedro_widget", 0)
            .getString("token", "");
    }

    public static String getUserId(Context context) {
        return context.getSharedPreferences("pedro_widget", 0)
            .getString("user_id", "");
    }
}
