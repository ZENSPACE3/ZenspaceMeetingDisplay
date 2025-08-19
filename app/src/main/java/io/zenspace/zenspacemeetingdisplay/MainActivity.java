package io.zenspace.zenspacemeetingdisplay;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

import io.zenspace.zenspacemeetingdisplay.fcm.MessageEvent;
import io.zenspace.zenspacemeetingdisplay.utils.Preferences;

public class MainActivity extends AppCompatActivity {

    private TextView currentTime, meetingPodName, availabilityStatus, availabilityDuration;
    private TextView currentDate;
    private TextView currentDateNav;
    private Handler timeHandler;
    private Runnable timeRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        String displayData = Preferences.get(MainActivity.this, Preferences.DISPLAY_DATA);
        try {
            handleMessageEvent(displayData);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
    
    private void initializeViews() {
        currentTime = findViewById(R.id.current_time);
        currentDate = findViewById(R.id.current_date);
        currentDateNav = findViewById(R.id.current_date_nav);
        meetingPodName = findViewById(R.id.meeting_pod_name);
        availabilityStatus = findViewById(R.id.availability_status);
        availabilityDuration = findViewById(R.id.availability_duration);
    }
    
    private void startTimeUpdates() {
        timeHandler = new Handler(Looper.getMainLooper());
        timeRunnable = new Runnable() {
            @Override
            public void run() {
                updateTimeAndDate();
                timeHandler.postDelayed(this, 1000); // Update every second
            }
        };
        timeHandler.post(timeRunnable);
    }
    
    private void updateTimeAndDate() {
        SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a", Locale.getDefault());
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault());
        SimpleDateFormat dateNavFormat = new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault());
        
        Date now = new Date();
        
        if (currentTime != null) {
            currentTime.setText(timeFormat.format(now));
        }
        if (currentDate != null) {
            currentDate.setText(dateFormat.format(now));
        }
        if (currentDateNav != null) {
            currentDateNav.setText(dateNavFormat.format(now));
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timeHandler != null && timeRunnable != null) {
            timeHandler.removeCallbacks(timeRunnable);
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        EventBus.getDefault().register(this); // register subscriber
    }

    @Override
    public void onStop() {
        EventBus.getDefault().unregister(this); // avoid memory leaks
        super.onStop();
    }

    // Subscriber method (name can be anything)
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(MessageEvent event) {
        try{
        if(Preferences.DISPLAY_DATA.equals(event.getType())) {
            handleMessageEvent(event.getMessage());
        }
        }catch (Exception  e){
            e.printStackTrace();
            Toast.makeText(this, "Internal server error!", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleMessageEvent(String message) throws JSONException {
        JSONObject jsonMessage = new JSONObject(message);

        String imageUrl = jsonMessage.optString("display_device_screensaver_url");
        // Choose layout based on flag
        if (!imageUrl.isEmpty()) {
            setContentView(R.layout.activity_main_with_ad);
        } else {
            setContentView(R.layout.activity_main);
        }


        // Initialize views
        initializeViews();

        // Apply window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Start time updates
        startTimeUpdates();

        int orientation = getResources().getConfiguration().orientation;

        if(!imageUrl.isEmpty() && orientation == Configuration.ORIENTATION_LANDSCAPE){
            ImageView imageView = findViewById(R.id.imageViewBanner);
            imageUrl = "https://zpcqtjhegmmsrlfldzen.supabase.co/storage/v1/object/public/meeting-space-videos/"+ imageUrl;
            //load ad image
            Glide.with(this)
                    .load(imageUrl)
                    .centerCrop()
                    .into(imageView);
        }

        meetingPodName.setText(jsonMessage.optString("meeting_space_name"));
        availabilityStatus.setText(getMeetingStateDisplayName(jsonMessage.optString("state")));
        availabilityDuration.setText(String.format("available until %s", formatToLocalTime(jsonMessage.optString("available_until"))));

    }

    private String getMeetingStateDisplayName(String state){
        switch (state) {
            case "disabled": return "Disabled";
            case "in-service": return "In Service";
            case "in-use": return "In Use";
            case "available": return "Available";
            case "not-assigned": return "Not Assigned";
            case "reserved": return "Reserved";
            case "not-available": return "Not Available";
            case "available-now": return "Available Now";
            case "available-at": return "Available At";
        }
        return "";
    }

    public static String formatToLocalTime(String isoDateTime) {
        // Parse the ISO string with timezone
        ZonedDateTime zonedDateTime = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            zonedDateTime = ZonedDateTime.parse(isoDateTime);
            // Convert to device's default timezone
            ZonedDateTime localTime = zonedDateTime.withZoneSameInstant(java.time.ZoneId.systemDefault());
            // Format only the time (e.g., 9:30 AM)
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault());
            return localTime.format(formatter);
        }
        return "";
    }

}