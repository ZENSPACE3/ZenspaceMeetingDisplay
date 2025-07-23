package io.zenspace.zenspacemeetingdisplay;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView currentTime;
    private TextView currentDate;
    private ImageView statusIcon;
    private TextView statusText;
    private TextView statusDescription;
    private MaterialButton bookNowButton;
    private MaterialButton scheduleLaterButton;
    
    private Handler timeHandler;
    private Runnable timeRunnable;
    
    // Meeting room status enum
    public enum MeetingStatus {
        DISABLED("Disabled", "System maintenance", R.drawable.ic_error_circle, "#9E9E9E"),
        IN_SERVICE("In Service", "Under maintenance", R.drawable.ic_tools, "#FFC107"),
        IN_USE("In Use", "Currently occupied", R.drawable.ic_people, "#F44336"),
        AVAILABLE("Available", "Ready for booking", R.drawable.ic_check_circle, "#4CAF50"),
        NOT_ASSIGNED("Not Assigned", "Unassigned pod", R.drawable.ic_help_circle, "#9E9E9E"),
        RESERVED("Reserved", "Booked for later", R.drawable.ic_calendar_clock, "#F44336"),
        NOT_AVAILABLE("Not Available", "Currently unavailable", R.drawable.ic_cancel, "#F44336"),
        AVAILABLE_NOW("Available Now", "Ready for immediate booking", R.drawable.ic_check_circle, "#4CAF50"),
        AVAILABLE_AT("Available At", "Available at scheduled time", R.drawable.ic_clock_check, "#FF9800");
        
        private final String displayText;
        private final String description;
        private final int iconRes;
        private final String colorHex;
        
        MeetingStatus(String displayText, String description, int iconRes, String colorHex) {
            this.displayText = displayText;
            this.description = description;
            this.iconRes = iconRes;
            this.colorHex = colorHex;
        }
        
        public String getDisplayText() { return displayText; }
        public String getDescription() { return description; }
        public int getIconRes() { return iconRes; }
        public String getColorHex() { return colorHex; }
    }
    
    private MeetingStatus currentStatus = MeetingStatus.AVAILABLE_NOW;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        // Initialize views
        initializeViews();
        
        // Set up time updates
        setupTimeUpdates();
        
        // Set initial status
        updateMeetingStatus(currentStatus);
        
        // Set up button click listeners
        setupButtonListeners();
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    
    private void initializeViews() {
        currentTime = findViewById(R.id.current_time);
        currentDate = findViewById(R.id.current_date);
        statusIcon = findViewById(R.id.status_icon);
        statusText = findViewById(R.id.status_text);
        statusDescription = findViewById(R.id.status_description);
        bookNowButton = findViewById(R.id.book_now_button);
        scheduleLaterButton = findViewById(R.id.schedule_later_button);
    }
    
    private void setupTimeUpdates() {
        timeHandler = new Handler(Looper.getMainLooper());
        timeRunnable = new Runnable() {
            @Override
            public void run() {
                updateTime();
                timeHandler.postDelayed(this, 1000); // Update every second
            }
        };
        timeHandler.post(timeRunnable);
    }
    
    private void updateTime() {
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        
        String currentTimeStr = timeFormat.format(new Date());
        String currentDateStr = dateFormat.format(new Date());
        
        currentTime.setText(currentTimeStr);
        currentDate.setText(currentDateStr);
    }
    
    private void setupButtonListeners() {
        bookNowButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle book now action
                // You can integrate with your booking system here
            }
        });
        
        scheduleLaterButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle schedule later action
                // You can integrate with your scheduling system here
            }
        });
    }
    
    public void updateMeetingStatus(MeetingStatus status) {
        currentStatus = status;
        
        // Update status icon
        statusIcon.setImageResource(status.getIconRes());
        
        // Update status text and color
        statusText.setText(status.getDisplayText());
        statusText.setTextColor(android.graphics.Color.parseColor(status.getColorHex()));
        
        // Update status description
        statusDescription.setText(status.getDescription());
        
        // Update icon color
        statusIcon.setColorFilter(android.graphics.Color.parseColor(status.getColorHex()));
        
        // Update button states based on status
        updateButtonStates(status);
    }
    
    private void updateButtonStates(MeetingStatus status) {
        boolean isAvailable = status == MeetingStatus.AVAILABLE || 
                             status == MeetingStatus.AVAILABLE_NOW || 
                             status == MeetingStatus.AVAILABLE_AT;
        
        bookNowButton.setEnabled(isAvailable);
        scheduleLaterButton.setEnabled(isAvailable);
        
        if (isAvailable) {
            bookNowButton.setAlpha(1.0f);
            scheduleLaterButton.setAlpha(1.0f);
        } else {
            bookNowButton.setAlpha(0.5f);
            scheduleLaterButton.setAlpha(0.5f);
        }
    }
    
    // Method to simulate status changes (for testing)
    public void simulateStatusChange() {
        MeetingStatus[] statuses = MeetingStatus.values();
        int currentIndex = currentStatus.ordinal();
        int nextIndex = (currentIndex + 1) % statuses.length;
        updateMeetingStatus(statuses[nextIndex]);
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timeHandler != null && timeRunnable != null) {
            timeHandler.removeCallbacks(timeRunnable);
        }
    }
}