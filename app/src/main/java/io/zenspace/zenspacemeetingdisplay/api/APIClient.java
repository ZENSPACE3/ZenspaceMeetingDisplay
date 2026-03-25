package io.zenspace.zenspacemeetingdisplay.api;

import android.content.Context;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class APIClient {
    private static Retrofit retrofit = null;
    private static Context applicationContext = null;

    /**
     * Initialize APIClient with application context
     * Call this in Application class onCreate()
     */
    public static void initialize(Context context) {
        applicationContext = context.getApplicationContext();
    }

    public static Retrofit getClient() {
        return getClient(null);
    }

    /**
     * Get Retrofit client with optional context for AuthInterceptor
     * If context is null, uses applicationContext if initialized
     */
    public static Retrofit getClient(Context context) {
        if (retrofit == null) {
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
            
            OkHttpClient.Builder clientBuilder = new OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .readTimeout(120, TimeUnit.SECONDS)
                    .connectTimeout(120, TimeUnit.SECONDS);
            
            // Add AuthInterceptor if context is available
            Context ctx = context != null ? context : applicationContext;
            if (ctx != null) {
                clientBuilder.addInterceptor(new AuthInterceptor(ctx));
            }
            
            OkHttpClient client = clientBuilder.build();

            retrofit = new Retrofit.Builder()
                    .baseUrl("https://api-automation-spaceos.zenspace.io/api/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }
        return retrofit;
    }

}
