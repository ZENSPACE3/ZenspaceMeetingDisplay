package io.zenspace.zenspacemeetingdisplay.api;

import android.content.Context;
import android.util.Log;

import java.io.IOException;

import io.zenspace.zenspacemeetingdisplay.utils.Preferences;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * OkHttp Interceptor to automatically add Authorization header with device token
 * for authenticated API calls
 */
public class AuthInterceptor implements Interceptor {
    
    private static final String TAG = "AuthInterceptor";
    private final Context context;
    
    public AuthInterceptor(Context context) {
        this.context = context;
    }
    
    @Override
    public Response intercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();
        
        // Get device token from preferences
        String deviceToken = Preferences.getDeviceToken(context);
        
        // Only add Authorization header if token exists and request doesn't already have it
        if (deviceToken != null && !deviceToken.isEmpty() && originalRequest.header("Authorization") == null) {
            // Add Authorization header with Bearer token
            Request.Builder requestBuilder = originalRequest.newBuilder()
                    .header("Authorization", "Bearer " + deviceToken);
            
            Request authenticatedRequest = requestBuilder.build();
            Log.i(TAG, "Added Authorization header to request: " + originalRequest.url()+"deviceToken: "+deviceToken);
            
            return chain.proceed(authenticatedRequest);
        }
        
        // If no token or already has Authorization header, proceed with original request
        return chain.proceed(originalRequest);
    }
}

