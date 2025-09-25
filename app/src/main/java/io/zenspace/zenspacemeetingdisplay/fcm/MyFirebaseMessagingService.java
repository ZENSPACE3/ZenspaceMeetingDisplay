package io.zenspace.zenspacemeetingdisplay.fcm;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import org.greenrobot.eventbus.EventBus;
import org.json.JSONObject;

import io.zenspace.zenspacemeetingdisplay.utils.Preferences;

public class MyFirebaseMessagingService extends FirebaseMessagingService {
    private static final String TAG = "FCMService";


    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d(TAG, "Refreshed token: " + token);
        // Send the token to your server if needed
    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        if (remoteMessage != null) {
            Log.i(TAG, "Message received: 2" + remoteMessage.getData());
            try {
                String title = remoteMessage.getData().get("title");
                if("display state".equals(title)){
                    String zdataString = remoteMessage.getData().get("zdata");
                    if (zdataString != null && zdataString.contains("display_device_screensaver_url")) {
                        Preferences.save(this,Preferences.DISPLAY_DATA,zdataString);
                        EventBus.getDefault().post(new MessageEvent(Preferences.DISPLAY_DATA,zdataString));
                    } else {
                        Log.d(TAG, "Zdata is missing in notification payload");
                    }
                }else if ("admin codes".equals(title)) {
                    String zdataString = remoteMessage.getData().get("zdata");
                    JSONObject jsonMessage = new JSONObject(zdataString);
                    String codes = jsonMessage.optString("admin_codes");
                    Preferences.save(this,Preferences.KEY_ADMIN_CODES,codes);
                    EventBus.getDefault().post(new MessageEvent(Preferences.KEY_ADMIN_CODES,zdataString));
                }else if ("screenshot".equalsIgnoreCase(title)) {
                    String zdataString = remoteMessage.getData().get("zdata");
                    EventBus.getDefault().post(new MessageEvent(Preferences.SCREENSHOT, zdataString));
                }

            } catch (Exception e) {
                Log.d(TAG, "Message received: BODY" + e.getMessage());
            }
        }
    }

}
