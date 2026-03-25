package io.zenspace.zenspacemeetingdisplay.websocket;

import android.content.Context;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.net.URISyntaxException;

import io.socket.client.IO;
import io.socket.client.Socket;
import io.zenspace.zenspacemeetingdisplay.utils.Preferences;

/**
 * WebSocket Manager for real-time notifications
 * Handles connection, reconnection, and event listening
 */
public class WebSocketManager {
    private static final String TAG = "WebSocketManager";
    private static final String WEBSOCKET_URL = "https://websocket-service.zenspace.io/realtime";
    
    private static WebSocketManager instance;
    private Socket socket;
    private Context context;
    private WebSocketListener listener;
    private boolean isConnected = false;
    
    private WebSocketManager(Context context) {
        this.context = context.getApplicationContext();
    }
    
    public static synchronized WebSocketManager getInstance(Context context) {
        if (instance == null) {
            instance = new WebSocketManager(context);
        }
        return instance;
    }
    
    /**
     * Set listener for WebSocket events
     */
    public void setListener(WebSocketListener listener) {
        this.listener = listener;
    }
    
    /**
     * Connect to WebSocket server
     */
    public void connect() {
        String deviceToken = Preferences.getDeviceToken(context);
        
        if (deviceToken == null || deviceToken.isEmpty()) {
            Log.w(TAG, "Device token not found, cannot connect to WebSocket");
            return;
        }
        
        if (socket != null && socket.connected()) {
            Log.d(TAG, "WebSocket already connected");
            return;
        }
        
        try {
            java.util.Map<String, String> auth = new java.util.HashMap<>();
            auth.put("token", deviceToken);
            
            IO.Options options = IO.Options.builder()
                    .setAuth(auth)
                    .setTransports(new String[]{"websocket"})
                    .setReconnection(true)
                    .setReconnectionAttempts(Integer.MAX_VALUE)
                    .setReconnectionDelay(1000)
                    .setReconnectionDelayMax(5000)
                    .setTimeout(20000)
                    .build();
            
            socket = IO.socket(WEBSOCKET_URL, options);
            setupEventListeners();
            socket.connect();
            
            Log.i(TAG, "WebSocket connection initiated");
        } catch (URISyntaxException e) {
            Log.e(TAG, "Invalid WebSocket URL: " + e.getMessage());
        } catch (Exception e) {
            Log.e(TAG, "Error connecting to WebSocket: " + e.getMessage());
        }
    }
    
    /**
     * Setup event listeners
     */
    private void setupEventListeners() {
        if (socket == null) return;
        
        // Connection events
        socket.on(Socket.EVENT_CONNECT, args -> {
            isConnected = true;
            Log.i(TAG, "WebSocket connected");
            if (listener != null) {
                listener.onConnected();
            }
        });
        
        socket.on(Socket.EVENT_DISCONNECT, args -> {
            isConnected = false;
            Log.w(TAG, "WebSocket disconnected: " + (args.length > 0 ? args[0] : ""));
            if (listener != null) {
                listener.onDisconnected();
            }
        });
        
        socket.on(Socket.EVENT_CONNECT_ERROR, args -> {
            Log.e(TAG, "WebSocket connection error: " + (args.length > 0 ? args[0] : ""));
            if (listener != null) {
                listener.onConnectionError(args.length > 0 ? args[0].toString() : "Connection error");
            }
        });
        
        // Webhook events
        socket.on("mrd:webhook.received", args -> {
            Log.i(TAG, "Webhook received event");
            if (args.length > 0 && args[0] instanceof JSONObject) {
                JSONObject data = (JSONObject) args[0];
                if (listener != null) {
                    listener.onWebhookReceived(data);
                }
            }
        });

        // Webhook events
        socket.on("mrd:display.status.updated", args -> {
            Log.i(TAG, "Webhook received event");
            if (args.length > 0 && args[0] instanceof JSONObject) {
                JSONObject data = (JSONObject) args[0];
                if (listener != null) {
                    listener.onWebhookReceived(data);
                }
            }
        });

        // Webhook events
        socket.on("mrd:display.config.updated", args -> {
            Log.i(TAG, "Webhook received event");
            if (args.length > 0 && args[0] instanceof JSONObject) {
                JSONObject data = (JSONObject) args[0];
                if (listener != null) {
                    listener.onWebhookReceived(data);
                }
            }
        });
        
//        socket.on("webhook.processed", args -> {
//            Log.i(TAG, "Webhook processed event");
//            if (args.length > 0 && args[0] instanceof JSONObject) {
//                JSONObject data = (JSONObject) args[0];
//                if (listener != null) {
//                    listener.onWebhookProcessed(data);
//                }
//            }
//        });
        
        // Screenshot request event
        socket.on("mrd:screenshot.request", args -> {
            Log.i(TAG, "Screenshot request event");
            if (args.length > 0 && args[0] instanceof JSONObject) {
                JSONObject data = (JSONObject) args[0];
                if (listener != null) {
                    listener.onScreenshotRequest(data);
                }
            }
        });
    }
    
    /**
     * Disconnect from WebSocket server
     */
    public void disconnect() {
        if (socket != null) {
            socket.disconnect();
            socket.off();
            socket = null;
            isConnected = false;
            Log.i(TAG, "WebSocket disconnected");
        }
    }
    
    /**
     * Check if WebSocket is connected
     */
    public boolean isConnected() {
        return socket != null && socket.connected() && isConnected;
    }
    
    /**
     * Reconnect to WebSocket
     */
    public void reconnect() {
        disconnect();
        connect();
    }
    
    /**
     * Interface for WebSocket events
     */
    public interface WebSocketListener {
        void onConnected();
        void onDisconnected();
        void onConnectionError(String error);
        void onWebhookReceived(JSONObject data);
        void onWebhookProcessed(JSONObject data);
        void onScreenshotRequest(JSONObject data);
    }
}

