
package com.pedrolazurito.widget;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;

import java.net.HttpURLConnection;
import java.net.URL;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;

public class SupabaseWidget {

    private static final String BASE =
        "https://lefibwyzndykzllqnmko.supabase.co";

    private static final String KEY =
        "sb_publishable_EvqaDGhmnTAxosdS2zZVjA_6QrWss7-";

    public static JSONArray get(
            Context context, String table, String columns)
            throws Exception {
        return get(context, table, columns, "");
    }

    public static JSONArray get(
            Context context, String table,
            String columns, String extraFilter)
            throws Exception {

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

        String fullQuery = query + "&select=" + columns;

        if (extraFilter != null && !extraFilter.isEmpty()) {
            fullQuery += "&" + extraFilter;
        }

        URL url = new URL(
            BASE + "/rest/v1/" + table + "?" + fullQuery
        );

        HttpURLConnection c =
            (HttpURLConnection) url.openConnection();

        c.setRequestMethod("GET");
        c.setConnectTimeout(15000);
        c.setReadTimeout(15000);
        c.setRequestProperty("apikey", KEY);
        c.setRequestProperty("Authorization", "Bearer " + token);
        c.setRequestProperty("Accept", "application/json");

        try {
            int status = c.getResponseCode();

            InputStream in = status >= 200 && status < 300
                ? c.getInputStream()
                : c.getErrorStream();

            ByteArrayOutputStream out =
                new ByteArrayOutputStream();

            byte[] buffer = new byte[4096];
            int n;

            while ((n = in.read(buffer)) != -1) {
                out.write(buffer, 0, n);
            }

            in.close();

            String response =
                new String(out.toByteArray(), "UTF-8");

            if (status < 200 || status >= 300) {
                throw new Exception(
                    "Supabase error " + status + ": " + response
                );
            }

            return new JSONArray(response);

        } finally {
            c.disconnect();
        }
    }
}

