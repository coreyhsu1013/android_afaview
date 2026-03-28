package com.icatchinc.dvr.Apis;

import java.util.concurrent.TimeUnit;

import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;

public class ApiHandler {
    public static void getLastImageDate(Callback callback) {
        String urlString = ApiMeta.SERVER_IP + ApiMeta.GET_LAST_IMAGE_DATE;

        Request request = new Request.Builder()
                .url(urlString)
                .build();

        final OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
        try {
            client.newCall(request).enqueue(callback);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void getAds(Callback callback) {
        String urlString = ApiMeta.SERVER_IP + ApiMeta.GET_ADS;

        Request request = new Request.Builder()
                .url(urlString)
                .build();

        final OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
        try {
            client.newCall(request).enqueue(callback);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void putClickedCount(String id, final Callback callback) {
        RequestBody formBody = new FormBody.Builder()
                .add(ApiMeta.Parameter.Id.name, id)
                .build();
        Request request = new Request.Builder()
                .url(ApiMeta.SERVER_IP + ApiMeta.PUT_CLICKED_COUNT)
                .post(formBody)
                .build();

        final OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
        try {
            client.newCall(request).enqueue(callback);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}
