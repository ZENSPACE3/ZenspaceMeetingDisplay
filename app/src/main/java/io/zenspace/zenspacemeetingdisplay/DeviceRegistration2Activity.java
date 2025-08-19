package io.zenspace.zenspacemeetingdisplay;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import io.zenspace.zenspacemeetingdisplay.fcm.MessageEvent;
import io.zenspace.zenspacemeetingdisplay.utils.Preferences;

public class DeviceRegistration2Activity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_device_registration2);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        String registrationCode = Preferences.get(DeviceRegistration2Activity.this, Preferences.REGISTRATION_CODE);
        TextView textViewOtp = findViewById(R.id.otp);
        textViewOtp.setText(registrationCode);
        EventBus.getDefault().register(this);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(MessageEvent event) {
        if(Preferences.DISPLAY_DATA.equals(event.getType())) {
            Intent intent = new Intent(DeviceRegistration2Activity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }
}