
package com.pedrolazurito.widget;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;

public class SupabaseWidget {

    private static final String BASE =
        "https://lefibwyzndykzllqnmko.supabase.co";

    private static final String KEY =
        "sb_publishable_EvqaDGhmnTAxosdS2zZVjA_6QrWss7-";

    public static JSONArray get(Context context, String table,
                                String columns) throws Exception {

        SharedPreferences prefs =
            context.getSharedPreferences("pedro_widget", 0);

        String token = prefs.getString("token", "");
        String userId = prefs.getString("user_id", "");

        if (token.isEmpty() || userId.isEmpty()) {
            throw new Exception("Сначала войди в аккаунт");
        }

        String query;

        if (table.equals("profiles")) {
            query = "id=eq." + userId;
        } else {
            query = "user_id=eq." + userId;
        }

        URL url = new URL(BASE + "/rest/v1/" + table +
            "?" + query + "&select=" + columns);

        HttpURLConnection c =
            (HttpURLConnection) url.openConnection();

        c.setRequestProperty("apikey", KEY);
        c.setRequestProperty("Authorization", "Bearer " + token);
        c.setRequestProperty("Accept", "application/json");

        InputStream in = c.getInputStream();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        byte[] buffer = new byte[4096];
        int n;

        while ((n = in.read(buffer)) != -1) {
            out.write(buffer, 0, n);
        }

        in.close();
        c.disconnect();

        return new JSONArray(
            new String(out.toByteArray(), "UTF-8")
        );
    }
}
