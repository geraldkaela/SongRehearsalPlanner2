package com.example.songrehearsalplanner.api;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Retrofit client for Song Rehearsal Planner API.
 * Configured for IP: 192.168.43.202:8080
 * Singleton pattern to ensure single instance of Retrofit.
 */
public class ApiClient {
    private static final String BASE_URL = "http://192.168.43.202:8080/api/";
    private static Retrofit retrofit = null;
    private static SongRehearsalApiService apiService = null;

    /**
     * Get Retrofit instance with logging and GSON converter
     */
    public static Retrofit getClient() {
        if (retrofit == null) {
            // Create logging interceptor for debugging
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            // Create OkHttpClient with logging
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .build();

            // Create Retrofit instance
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }
        return retrofit;
    }

    /**
     * Get API service instance
     */
    public static SongRehearsalApiService getApiService() {
        if (apiService == null) {
            apiService = getClient().create(SongRehearsalApiService.class);
        }
        return apiService;
    }

    /**
     * Update base URL with a different IP address (backup method)
     * Currently configured for: 192.168.43.202
     * Use this method if you need to change the IP address
     */
    public static void setBaseUrl(String computerIp) {
        // This should be called once to set the correct IP
        // For example: setBaseUrl("192.168.1.100");
        if (computerIp != null && !computerIp.isEmpty()) {
            String newBaseUrl = "http://" + computerIp + ":8080/api/";
            retrofit = new Retrofit.Builder()
                    .baseUrl(newBaseUrl)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(new OkHttpClient.Builder()
                            .addInterceptor(new HttpLoggingInterceptor()
                                    .setLevel(HttpLoggingInterceptor.Level.BODY))
                            .build())
                    .build();
            apiService = retrofit.create(SongRehearsalApiService.class);
        }
    }
}
