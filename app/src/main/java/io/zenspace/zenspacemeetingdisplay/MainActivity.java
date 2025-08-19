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
import io.zenspace.zenspacemeetingdisplay.utils.CommonUtils;
import io.zenspace.zenspacemeetingdisplay.utils.Preferences;

public class MainActivity extends AppCompatActivity {

    private TextView currentTime, meetingPodName, availabilityStatus, availabilityDuration;
    private TextView currentDate;
    private TextView currentDateNav;
    private Handler timeHandler;
    private Runnable timeRunnable;
    private ImageView qrCode;

    String TAG = "MainActivity";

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
        qrCode = findViewById(R.id.qr_code);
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

        //handle device not registered
        String customerId = jsonMessage.optString("customer_id");
        Log.i(TAG, "handleMessageEvent: "+customerId);
        if(customerId.isEmpty() || "None".equalsIgnoreCase(customerId)){
            handleRemoveDevice();
        }

        // Start time updates
        startTimeUpdates();

        populateDataToScreen(imageUrl, jsonMessage);

    }

    private void populateDataToScreen(String imageUrl, JSONObject jsonMessage) {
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

        String logo = jsonMessage.optString("logo");
        if(!logo.isEmpty()){
            ImageView imageView = findViewById(R.id.logo);
            //load ad image
            Glide.with(this)
                    .load(logo)
                    .centerCrop()
                    .into(imageView);
        }



        String bookingAppUrl = jsonMessage.optString("booking_app_url");
        qrCode.post(() -> {
            int width = qrCode.getWidth();
            int height = qrCode.getHeight();
            int size = Math.min(width, height); // square QR code
            qrCode.setImageBitmap(CommonUtils.generateQRCode(bookingAppUrl, size));
        });

        meetingPodName.setText(jsonMessage.optString("meeting_space_name"));
        handleDisplayDataForEachState(jsonMessage);

    }

    private void handleRemoveDevice() {
        Preferences.clearPreference(this);
        Intent intent = new Intent(MainActivity.this, SplashScreenActivity.class);
        startActivity(intent);
        finish();
    }

    private void handleDisplayDataForEachState(JSONObject jsonMessage){

        switch (jsonMessage.optString("state")) {
            case "disabled":
                findViewById(R.id.main).setBackgroundResource(R.drawable.background_grey_overlay);
                setFieldsData("Disabled", "Temporarily unavailable — \nback as soon as possible");
                break;
            case "in-service":
                findViewById(R.id.main).setBackgroundResource(R.drawable.background_red_overlay);
                setFieldsData("In-Service Now", String.format("in service until %s", formatToLocalTime(jsonMessage.optString("available_until"))));
                break;
            case "in-use":
                findViewById(R.id.main).setBackgroundResource(R.drawable.background_yellow_overlay);
                setFieldsData("In-Use Now", String.format("booked until %s by %s", formatToLocalTime(jsonMessage.optString("booked_until")), jsonMessage.optString("booked_by")));
                break;
            case "available":
                findViewById(R.id.main).setBackgroundResource(R.drawable.background_green_overlay);
                setFieldsData("Available", String.format("available until %s", formatToLocalTime(jsonMessage.optString("available_until"))));
                break;
            case "not-assigned":
                findViewById(R.id.main).setBackgroundResource(R.drawable.background_grey_overlay);
                setFieldsData("Not Assigned", "");
                break;
            case "reserved":
                //in service case
                if("Admin".equalsIgnoreCase(jsonMessage.optString("booked_by"))){
                    setFieldsData("In-Service Now", String.format("in service until %s", formatToLocalTime(jsonMessage.optString("available_until"))));
                    findViewById(R.id.main).setBackgroundResource(R.drawable.background_red_overlay);
                }else {
                    findViewById(R.id.main).setBackgroundResource(R.drawable.background_yellow_overlay);
                    setFieldsData("Reserved", String.format("booked until %s by %s", formatToLocalTime(jsonMessage.optString("booked_until")), jsonMessage.optString("booked_by")));
                }
                break;
            case "not-available":
                findViewById(R.id.main).setBackgroundResource(R.drawable.background_red_overlay);
                setFieldsData("Not Available", "not available for the day");
                break;
            case "available-now":
                findViewById(R.id.main).setBackgroundResource(R.drawable.background_green_overlay);
                setFieldsData("Available Now", String.format("available until %s", formatToLocalTime(jsonMessage.optString("available_until"))));
                break;
            case "available-at":
                findViewById(R.id.main).setBackgroundResource(R.drawable.background_green_overlay);
                setFieldsData("Available At", String.format("available until %s", formatToLocalTime(jsonMessage.optString("available_until"))));
                break;
        }
    }

    private void setFieldsData(String status, String subMessage){
        availabilityStatus.setText(status);
        availabilityDuration.setText(subMessage);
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