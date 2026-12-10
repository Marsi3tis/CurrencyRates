package com.example.currencyrates;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DataLoader {

    private static final String TAG = "DataLoader";

    private static final String API_URL =
            "https://www.ecb.europa.eu/stats/eurofxref/eurofxref-daily.xml";

    public interface DataCallback {
        void onSuccess(String data);
        void onError(String error);
    }

    public void loadData(DataCallback callback) {
        Log.d(TAG, "loadData() called");

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String data = downloadData();

                handler.post(() -> callback.onSuccess(data));

            } catch (Exception e) {
                Log.e(TAG, "Error loading data", e);

                handler.post(() -> callback.onError(e.toString()));
            }
        });

        executor.shutdown();
    }

    private String downloadData() throws Exception {
        Log.d(TAG, "downloadData() called");

        URL url = new URL(API_URL);

        HttpURLConnection connection =
                (HttpURLConnection) url.openConnection();

        connection.setRequestMethod("GET");
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);

        StringBuilder result = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(),
                        StandardCharsets.UTF_8))) {

            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line);
            }

        } finally {
            connection.disconnect();
        }

        return result.toString();
    }
}