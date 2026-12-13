
package com.pedrolazurito.widget;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.content.Intent;
import android.appwidget.AppWidgetManager;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.OutputStream;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;

public class LoginActivity extends Activity {

    private static final String BASE =
        "https://lefibwyzndykzllqnmko.supabase.co";

    private static final String KEY =
        "sb_publishable_EvqaDGhmnTAxosdS2zZVjA_6QrWss7-";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText email = findViewById(R.id.email);
        EditText password = findViewById(R.id.password);
        Button login = findViewById(R.id.login);
        TextView message = findViewById(R.id.message);

        login.setOnClickListener(v -> {
            String e = email.getText().toString().trim();
            String p = password.getText().toString();

            login.setEnabled(false);
            message.setText("Выполняется вход...");

            new Thread(() -> {
                try {
                    URL url = new URL(
                        BASE + "/auth/v1/token?grant_type=password"
                    );

                    HttpURLConnection c =
                        (HttpURLConnection) url.openConnection();

                    c.setRequestMethod("POST");
                    c.setDoOutput(true);
                    c.setRequestProperty("apikey", KEY);
                    c.setRequestProperty(
                        "Content-Type", "application/json"
                    );

                    JSONObject body = new JSONObject();
                    body.put("email", e);
                    body.put("password", p);

                    OutputStream out = c.getOutputStream();
                    out.write(body.toString().getBytes("UTF-8"));
                    out.close();

                    int code = c.getResponseCode();
                    InputStream in = code < 400
                        ? c.getInputStream()
                        : c.getErrorStream();

                    ByteArrayOutputStream result =
                        new ByteArrayOutputStream();

                    byte[] buffer = new byte[4096];
                    int n;

                    while ((n = in.read(buffer)) != -1) {
                        result.write(buffer, 0, n);
                    }

                    in.close();

                    JSONObject data = new JSONObject(
                        new String(result.toByteArray(), "UTF-8")
                    );

                    if (code >= 400) {
                        throw new Exception(
                            data.optString("msg",
                            data.optString("message", "Ошибка входа"))
                        );
                    }

                    String token = data.getString("access_token");
                    String userId = data.getJSONObject("user")
                        .getString("id");

                    WidgetPrefs.save(
                        this, token, userId
                    );

                    runOnUiThread(() -> {
                        AppWidgetManager manager =
                            AppWidgetManager.getInstance(this);

                        int[] ids = manager.getAppWidgetIds(
                            new android.content.ComponentName(
                                this, PedroWidget.class
                            )
                        );

                        Intent update = new Intent(
                            this, PedroWidget.class
                        );
                        update.setAction(
                            AppWidgetManager.ACTION_APPWIDGET_UPDATE
                        );
                        update.putExtra(
                            AppWidgetManager.EXTRA_APPWIDGET_IDS, ids
                        );
                        sendBroadcast(update);

                        message.setText("Вход выполнен!");
                        finish();
                    });

                } catch (Exception ex) {
                    runOnUiThread(() -> {
                        message.setText(ex.getMessage());
                        login.setEnabled(true);
                    });
                }
            }).start();
        });
    }
}
