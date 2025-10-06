package com.example.organizakids.net;

import androidx.annotation.NonNull;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    // Troque pela sua URL real quando tiver backend
    private static final String BASE_URL = "https://demo.organizakids.example/api/";

    private static ApiService INSTANCE;

    public static ApiService get() {
        if (INSTANCE == null) {
            HttpLoggingInterceptor log = new HttpLoggingInterceptor();
            log.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient ok = new OkHttpClient.Builder()
                    .addInterceptor((Interceptor) chain -> {
                        Request req = chain.request().newBuilder()
                                .header("Accept", "application/json")
                                .build();
                        return chain.proceed(req);
                    })
                    .addInterceptor(log)
                    .build();

            Retrofit r = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(ok)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            INSTANCE = r.create(ApiService.class);
        }
        return INSTANCE;
    }
}