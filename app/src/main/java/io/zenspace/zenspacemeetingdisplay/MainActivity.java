package io.zenspace.zenspacemeetingdisplay;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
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

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import io.zenspace.zenspacemeetingdisplay.adapter.TimeSlotAdapter;
import io.zenspace.zenspacemeetingdisplay.api.APIClient;
import io.zenspace.zenspacemeetingdisplay.api.APIInterface;
import io.zenspace.zenspacemeetingdisplay.fcm.MessageEvent;
import io.zenspace.zenspacemeetingdisplay.model.MeetingSpaceStatusRequest;
import io.zenspace.zenspacemeetingdisplay.model.ScreenshotRequest;
import io.zenspace.zenspacemeetingdisplay.model.TimeSlot;
import io.zenspace.zenspacemeetingdisplay.utils.CommonUtils;
import io.zenspace.zenspacemeetingdisplay.utils.Preferences;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private TextView currentTime, meetingPodName, availabilityStatus, availabilityDuration, textViewCapacity;
    private TextView currentDate;
    private TextView currentDateNav;
    private Handler timeHandler;
    private Runnable timeRunnable;
    private ImageView qrCode;
    private RecyclerView timeSlotsRecycler;
    private TimeSlotAdapter timeSlotAdapter;

    String TAG = "MainActivity";
    
    // Wake lock to keep screen always on
    private PowerManager.WakeLock wakeLock;
    
    // App pinning state
    private boolean isAppPinned = false;
    
    // CountDownTimer for scheduled status updates
    private CountDownTimer statusUpdateTimer05;
    private CountDownTimer statusUpdateTimer35;
    
    // Screen keep-alive mechanism
    private Handler screenKeepAliveHandler;
    private Runnable screenKeepAliveRunnable;
    
    // Display data logs tracking
    private static final int MAX_LOG_ENTRIES = 10;
    private LinkedList<DisplayDataLog> displayDataLogs = new LinkedList<>();
    
    // Logo click tracking
    private int logoClickCount = 0;
    private long lastLogoClickTime = 0;
    private static final long LOGO_CLICK_TIMEOUT = 2000; // 2 seconds timeout

    private static String timezone = "";
    
    // Internet connectivity monitoring
    private ConnectivityManager connectivityManager;
    private ConnectivityManager.NetworkCallback networkCallback;
    private boolean isInternetAvailable = true;
    private Handler connectivityCheckHandler;
    private Runnable connectivityCheckRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Enable full screen mode
        enableFullScreenMode();
        
        EdgeToEdge.enable(this);

        loadDisplayData();

        // Setup internet connectivity monitoring
        setupConnectivityMonitoring();

        // Setup scheduled status updates
        startScheduledStatusUpdates();
        
        // Ask user if they want to enable kiosk mode
        //new Handler(Looper.getMainLooper()).postDelayed(this::askUserForKioskMode, 2000); // 2 second delay to allow app to fully load
        
        // Start screen keep-alive mechanism
        startScreenKeepAlive();
    }

    private void loadDisplayData() {
        String displayData = Preferences.get(MainActivity.this, Preferences.DISPLAY_DATA);
        try {
            if (!displayData.isEmpty()) {
                // Try API first, if fails use existing logic
                Log.i(TAG, "App startup: Trying API first, fallback to existing logic");
                tryAPIFirstThenHandleMessage(displayData);
            } else {
                Log.w(TAG, "No stored display data found on app startup");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error during app startup data fetch: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Setup internet connectivity monitoring
     */
    private void setupConnectivityMonitoring() {
        connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        
        // Initialize connectivity check handler
        connectivityCheckHandler = new Handler(Looper.getMainLooper());
        
        // Setup network callback for Android 7.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            networkCallback = new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(Network network) {
                    Log.d(TAG, "Network available");
                    if (!isInternetAvailable) {
                        isInternetAvailable = true;
                        runOnUiThread(() -> {
                            Log.i(TAG, "Internet connection restored");
                            loadDisplayData(); // Reload data when internet is back
                        });
                    }
                }
                
                @Override
                public void onLost(Network network) {
                    Log.d(TAG, "Network lost");
                    if (isInternetAvailable) {
                        isInternetAvailable = false;
                        runOnUiThread(() -> {
                            Log.w(TAG, "Internet connection lost");
                            showNoInternetState();
                        });
                    }
                }
            };
            
            connectivityManager.registerDefaultNetworkCallback(networkCallback);
        } else {
            // For older Android versions, use periodic checking
            startPeriodicConnectivityCheck();
        }
        
        // Initial connectivity check
        checkInternetConnectivity();
    }
    
    /**
     * Start periodic connectivity checking for older Android versions
     */
    private void startPeriodicConnectivityCheck() {
        connectivityCheckRunnable = new Runnable() {
            @Override
            public void run() {
                boolean currentInternetStatus = isNetworkAvailable();
                
                if (currentInternetStatus != isInternetAvailable) {
                    isInternetAvailable = currentInternetStatus;
                    
                    if (isInternetAvailable) {
                        Log.i(TAG, "Internet connection restored");
                        loadDisplayData(); // Reload data when internet is back
                    } else {
                        Log.w(TAG, "Internet connection lost");
                        showNoInternetState();
                    }
                }
                
                // Check again in 5 seconds
                connectivityCheckHandler.postDelayed(this, 5000);
            }
        };
        
        connectivityCheckHandler.post(connectivityCheckRunnable);
    }
    
    /**
     * Check internet connectivity
     */
    private void checkInternetConnectivity() {
        boolean currentStatus = isNetworkAvailable();
        if (currentStatus != isInternetAvailable) {
            isInternetAvailable = currentStatus;
            
            if (isInternetAvailable) {
                Log.i(TAG, "Internet connection available");
            } else {
                Log.w(TAG, "No internet connection");
                showNoInternetState();
            }
        }
    }
    
    /**
     * Check if network is available
     */
    private boolean isNetworkAvailable() {
        if (connectivityManager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Network network = connectivityManager.getActiveNetwork();
                if (network != null) {
                    NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
                    return capabilities != null && (
                            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
                    );
                }
            } else {
                // For older Android versions
                NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
                return activeNetworkInfo != null && activeNetworkInfo.isConnected();
            }
        }
        return false;
    }
    
    /**
     * Show no internet state with custom message
     */
    private void showNoInternetState() {
        Log.d(TAG, "Showing no internet state");
        
        // Set the overlay background
        findViewById(R.id.overlay).setBackgroundResource(R.drawable.background_grey_overlay);
        
        // Show custom no internet message
        setFieldsData("Internet not available", "Please check your internet connectivity.");
    }
    
    /**
     * Cleanup connectivity monitoring resources
     */
    private void cleanupConnectivityMonitoring() {
        if (connectivityManager != null && networkCallback != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                connectivityManager.unregisterNetworkCallback(networkCallback);
            } catch (Exception e) {
                Log.e(TAG, "Error unregistering network callback: " + e.getMessage());
            }
        }
        
        if (connectivityCheckHandler != null && connectivityCheckRunnable != null) {
            connectivityCheckHandler.removeCallbacks(connectivityCheckRunnable);
        }
    }

    /**
     * Enable full screen mode with immersive experience
     */
    private void enableFullScreenMode() {
        // Hide the status bar and navigation bar
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // For Android 11 (API level 30) and above
            getWindow().setDecorFitsSystemWindows(false);
        } else {
            // For older versions
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            );
        }
        
        // Keep screen on with multiple methods for maximum reliability
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        
        // Acquire wake lock to keep screen always on
        acquireWakeLock();
        
        // Hide action bar if present
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        
        Log.d(TAG, "Full screen mode enabled with wake lock");
    }
    
    /**
     * Acquire wake lock to keep screen always on
     */
    private void acquireWakeLock() {
        try {
            // Release existing wake lock if any
            releaseWakeLock();
            
            PowerManager powerManager = (PowerManager) getSystemService(POWER_SERVICE);
            if (powerManager != null) {
                // Use SCREEN_BRIGHT_WAKE_LOCK to keep screen on
                wakeLock = powerManager.newWakeLock(
                    PowerManager.SCREEN_BRIGHT_WAKE_LOCK,
                    "ZenSpaceMeetingDisplay::ScreenAlwaysOn"
                );
                wakeLock.acquire();
                Log.d(TAG, "Wake lock acquired - screen will stay on");
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to acquire wake lock: " + e.getMessage());
        }
    }
    
    /**
     * Release wake lock when activity is destroyed
     */
    private void releaseWakeLock() {
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
            wakeLock = null;
            Log.d(TAG, "Wake lock released");
        }
    }
    
    /**
     * Ask user if they want to enable kiosk mode
     */
    private void askUserForKioskMode() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Kiosk Mode");
        builder.setMessage("Would you like to enable Kiosk Mode?\n\nKiosk Mode will:\n• Lock the app to prevent switching to other apps\n• Require a PIN to exit\n• Keep the screen always on\n\nYou can change this setting later by triple-clicking the logo.");
        builder.setPositiveButton("Enable Kiosk Mode", (dialog, which) -> {
            enableAppPinning();
        });
        builder.setNegativeButton("Skip", (dialog, which) -> {
            Log.d(TAG, "User chose to skip kiosk mode");
            Toast.makeText(this, "Kiosk mode skipped - you can enable it later from settings", Toast.LENGTH_SHORT).show();
        });
        builder.setCancelable(false); // Prevent dismissing by back button
        AlertDialog dialog = builder.create();
        dialog.show();
    }
    
    /**
     * Enable app pinning
     */
    private void enableAppPinning() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                // Check if we have permission to draw over other apps
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (!Settings.canDrawOverlays(this)) {
                        // Request permission
                        requestOverlayPermission();
                        return;
                    }
                }
                
                // Start app pinning
                startLockTask();
                isAppPinned = true;
                Log.d(TAG, "Kiosk mode enabled");
                Toast.makeText(this, "Kiosk mode enabled - Cannot switch apps", Toast.LENGTH_SHORT).show();
            } else {
                Log.w(TAG, "App pinning not supported on this Android version");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error enabling app pinning: " + e.getMessage());
        }
    }
    
    /**
     * Disable app pinning
     */
    private void disableAppPinning() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                stopLockTask();
                isAppPinned = false;
                
                // Keep screen on even after exiting kiosk mode
                // Re-acquire wake lock to prevent screen from locking
                acquireWakeLock();
                
                // Additional screen-on mechanisms
                keepScreenOnAfterKioskExit();
                
                Log.d(TAG, "Kiosk mode disabled - screen will remain on");
                Toast.makeText(this, "Kiosk mode disabled - screen will remain on", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error disabling app pinning: " + e.getMessage());
        }
    }
    
    /**
     * Additional mechanisms to keep screen on after exiting kiosk mode
     */
    private void keepScreenOnAfterKioskExit() {
        try {
            // Re-enable full screen mode to maintain screen control
            enableFullScreenMode();
            
            // Ensure window flags are set to keep screen on
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED);
            
            // Force screen to stay on
            getWindow().getDecorView().setKeepScreenOn(true);
            
            // Restart screen keep-alive mechanism
            startScreenKeepAlive();
            
            Log.d(TAG, "Additional screen-on mechanisms applied");
        } catch (Exception e) {
            Log.e(TAG, "Error applying screen-on mechanisms: " + e.getMessage());
        }
    }
    
    /**
     * Start screen keep-alive mechanism to prevent screen from locking
     */
    private void startScreenKeepAlive() {
        try {
            // Stop existing keep-alive if running
            stopScreenKeepAlive();
            
            screenKeepAliveHandler = new Handler(Looper.getMainLooper());
            screenKeepAliveRunnable = new Runnable() {
                @Override
                public void run() {
                    try {
                        // Ensure screen stays on
                        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                        getWindow().getDecorView().setKeepScreenOn(true);
                        
                        // Re-acquire wake lock if needed
                        if (wakeLock == null || !wakeLock.isHeld()) {
                            acquireWakeLock();
                        }
                        
                        // Schedule next keep-alive check in 30 seconds
                        screenKeepAliveHandler.postDelayed(this, 30000);
                        
                        Log.d(TAG, "Screen keep-alive check completed");
                    } catch (Exception e) {
                        Log.e(TAG, "Error in screen keep-alive: " + e.getMessage());
                    }
                }
            };
            
            // Start the keep-alive mechanism
            screenKeepAliveHandler.post(screenKeepAliveRunnable);
            Log.d(TAG, "Screen keep-alive mechanism started");
        } catch (Exception e) {
            Log.e(TAG, "Error starting screen keep-alive: " + e.getMessage());
        }
    }
    
    /**
     * Stop screen keep-alive mechanism
     */
    private void stopScreenKeepAlive() {
        try {
            if (screenKeepAliveHandler != null && screenKeepAliveRunnable != null) {
                screenKeepAliveHandler.removeCallbacks(screenKeepAliveRunnable);
                screenKeepAliveHandler = null;
                screenKeepAliveRunnable = null;
                Log.d(TAG, "Screen keep-alive mechanism stopped");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error stopping screen keep-alive: " + e.getMessage());
        }
    }
    
    /**
     * Request overlay permission for app pinning
     */
    private void requestOverlayPermission() {
        Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
        intent.setData(android.net.Uri.parse("package:" + getPackageName()));
        startActivity(intent);

        // Try to enable pinning again after permission is granted
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (Settings.canDrawOverlays(this)) {
                enableAppPinning();
            }
        }, 1000);
    }
    
    
    /**
     * Show main settings dialog with options
     */
    private void showMainSettingsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Settings");
        builder.setMessage("Choose an option:");
        
        // Kiosk Mode toggle option
        String kioskModeText = isAppPinned ? "Disable Kiosk Mode" : "Enable Kiosk Mode";
        String kioskModeDescription = isAppPinned ? 
            "Currently enabled - Click to disable" : 
            "Currently disabled - Click to enable";
        builder.setPositiveButton(kioskModeText, (dialog, which) -> {
            if (isAppPinned) {
                disableAppPinning();
            } else {
                enableAppPinning();
            }
        });
        
        // View Logs option
        builder.setNeutralButton("View Logs", (dialog, which) -> {
            showDisplayDataLogsDialog();
        });
        
        // Cancel option
        builder.setNegativeButton("Cancel", null);
        
        AlertDialog dialog = builder.create();
        dialog.show();
    }
    
    /**
     * Show PIN entry dialog to exit kiosk mode
     */
    private void showExitPinningDialog() {
        showPinDialog("Exit Kiosk Mode", "Enter 4-digit PIN", () -> {
            disableAppPinning();
        }, this::isValidExitPassword);
    }
    
    /**
     * Show PIN entry dialog for admin settings access
     */
    private void showAdminPinDialog() {
        showPinDialog("Admin Settings", "Enter 4-digit PIN", () -> {
            showMainSettingsDialog();
        }, this::isValidAdminPassword);
    }
    
    /**
     * Generic PIN entry dialog
     */
    private void showPinDialog(String title, String subtitle, Runnable onSuccess, java.util.function.Function<String, Boolean> validator) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCancelable(false);
        
        // Inflate custom layout
        View dialogView = LayoutInflater.from(this).inflate(R.layout.pin_entry_dialog, null);
        builder.setView(dialogView);
        
        AlertDialog dialog = builder.create();
        
        // Update title and subtitle
        TextView titleView = dialogView.findViewById(R.id.pin_title);
        TextView subtitleView = dialogView.findViewById(R.id.pin_subtitle);
        if (titleView != null) titleView.setText(title);
        if (subtitleView != null) subtitleView.setText(subtitle);
        
        // Set up close button
        dialogView.findViewById(R.id.btn_close).setOnClickListener(v -> {
            dialog.dismiss();
        });
        
        // Initialize PIN entry components
        View pinDot1 = dialogView.findViewById(R.id.pin_dot_1);
        View pinDot2 = dialogView.findViewById(R.id.pin_dot_2);
        View pinDot3 = dialogView.findViewById(R.id.pin_dot_3);
        View pinDot4 = dialogView.findViewById(R.id.pin_dot_4);
        TextView errorText = dialogView.findViewById(R.id.txt_error);
        
        View[] pinDots = {pinDot1, pinDot2, pinDot3, pinDot4};
        
        // PIN entry state
        final StringBuilder pinBuilder = new StringBuilder();
        
        // Update PIN dots display
        Runnable updatePinDots = () -> {
            for (int i = 0; i < 4; i++) {
                if (i < pinBuilder.length()) {
                    pinDots[i].setBackgroundResource(R.drawable.pin_dot_filled);
                } else {
                    pinDots[i].setBackgroundResource(R.drawable.pin_dot_empty);
                }
            }
        };
        
        // Validate PIN when 4 digits are entered
        Runnable validatePin = () -> {
            if (pinBuilder.length() == 4) {
                String pin = pinBuilder.toString();
                if (validator.apply(pin)) {
                    dialog.dismiss();
                    onSuccess.run();
                } else {
                    // Show error and reset PIN
                    errorText.setVisibility(View.VISIBLE);
                    errorText.setText("Incorrect PIN");
                    pinBuilder.setLength(0);
                    updatePinDots.run();
                    
                    // Hide error after 2 seconds
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        errorText.setVisibility(View.GONE);
                    }, 2000);
                }
            }
        };
        
        // Set up number button click listeners
        int[] buttonIds = {
            R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
            R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9
        };
        
        for (int i = 0; i < buttonIds.length; i++) {
            final int digit = i;
            dialogView.findViewById(buttonIds[i]).setOnClickListener(v -> {
                if (pinBuilder.length() < 4) {
                    pinBuilder.append(digit);
                    updatePinDots.run();
                    validatePin.run();
                }
            });
        }
        
        // Clear button
        dialogView.findViewById(R.id.btn_clear).setOnClickListener(v -> {
            pinBuilder.setLength(0);
            updatePinDots.run();
            errorText.setVisibility(View.GONE);
        });
        
        // Backspace button
        dialogView.findViewById(R.id.btn_backspace).setOnClickListener(v -> {
            if (pinBuilder.length() > 0) {
                pinBuilder.setLength(pinBuilder.length() - 1);
                updatePinDots.run();
                errorText.setVisibility(View.GONE);
            }
        });
        
        // Initialize dots
        updatePinDots.run();
        
        dialog.show();
    }
    
    /**
     * Validate admin password for settings access
     */
    private boolean isValidAdminPassword(String enteredPassword) {
        // Check master admin password
        if ("0000".equals(enteredPassword)) {
            Log.d(TAG, "Master admin password accepted");
            return true;
        }
        
        // Check admin codes from preferences
        String adminCodes = Preferences.get(this, Preferences.KEY_ADMIN_CODES);
        if (!adminCodes.isEmpty()) {
            String[] codes = adminCodes.replace("[","")
                    .replace("]","")
                    .replace("\"","")
                    .split(",");
            for (String code : codes) {
                String trimmedCode = code.trim();
                if (trimmedCode.equals(enteredPassword)) {
                    Log.d(TAG, "Admin code accepted for settings: " + trimmedCode);
                    return true;
                }
            }
        }
        
        Log.d(TAG, "Invalid admin password/code entered: " + enteredPassword);
        return false;
    }
    
    /**
     * Validate exit password
     */
    private boolean isValidExitPassword(String enteredPassword) {

        // Check default password
        if ("0000".equals(enteredPassword)) {
            Log.d(TAG, "Default password accepted");
            return true;
        }

        // Check admin codes from preferences
        String adminCodes = Preferences.get(this, Preferences.KEY_ADMIN_CODES);
        if (!adminCodes.isEmpty()) {
            String[] codes = adminCodes.replace("[","")
                    .replace("]","")
                    .replace("\"","")
                    .split(",");
            for (String code : codes) {
                String trimmedCode = code.trim();
                if (trimmedCode.equals(enteredPassword)) {
                    Log.d(TAG, "Admin code accepted: " + trimmedCode);
                    return true;
                }
            }
        }
        
        Log.d(TAG, "Invalid password/code entered: " + enteredPassword);
        return false;
    }
    
    /**
     * Handle back button press
     */
    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        if (isAppPinned) {
            // In kiosk mode, show password dialog instead of exiting
            showExitPinningDialog();
        } else {
            super.onBackPressed();
        }
    }
    
    /**
     * Handle system UI visibility changes to maintain full screen mode
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            // Re-enable full screen mode when window gains focus
            enableFullScreenMode();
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
        timeSlotsRecycler = findViewById(R.id.time_slots_recycler);
        textViewCapacity = findViewById(R.id.textViewCapacity);

        // Setup RecyclerView for time slots
        setupTimeSlotsRecycler();
        
        // Setup logo click listener
        setupLogoClickListener();
    }
    
    private void setupLogoClickListener() {
        ImageView logo = findViewById(R.id.logo);
        if (logo != null) {
            logo.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    handleLogoClick();
                }
            });
        }
    }
    
    private void handleLogoClick() {
        long currentTime = System.currentTimeMillis();
        
        // Reset click count if too much time has passed
        if (currentTime - lastLogoClickTime > LOGO_CLICK_TIMEOUT) {
            logoClickCount = 0;
        }
        
        logoClickCount++;
        lastLogoClickTime = currentTime;
        
        Log.d(TAG, "Logo clicked. Count: " + logoClickCount);
        
        // Check if 3 clicks detected
        if (logoClickCount >= 3) {
            logoClickCount = 0; // Reset count
            
            // Show PIN dialog for admin settings access
            showAdminPinDialog();
        }
    }
    
    private void startTimeUpdates() {
        timeHandler = new Handler(Looper.getMainLooper());
        timeRunnable = new Runnable() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void run() {
                updateTimeAndDate();
                timeHandler.postDelayed(this, 1000); // Update every second
            }
        };
        timeHandler.post(timeRunnable);
    }
    
    @RequiresApi(api = Build.VERSION_CODES.O)
    private void updateTimeAndDate() {
        SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a", Locale.getDefault());
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault());
        SimpleDateFormat dateNavFormat = new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault());
        
        Date now = new Date();
        
        if (currentTime != null) {
            if(timezone != null && !timezone.isEmpty()) {
                // Use timezone
                try {
                    ZoneId zoneId = ZoneId.of(timezone);
                    ZonedDateTime zonedNow = ZonedDateTime.now(zoneId);
                    DateTimeFormatter timeZoneFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault());
                    currentTime.setText(zonedNow.format(timeZoneFormatter));
                } catch (Exception e) {
                    // Fallback to default time if timezone is invalid
                    currentTime.setText(timeFormat.format(now));
                }
            } else {
                // Use default time
                currentTime.setText(timeFormat.format(now));
            }
        }
        if (currentDate != null) {
            if(timezone != null && !timezone.isEmpty()) {
                try {
                    ZoneId zoneId = ZoneId.of(timezone);
                    ZonedDateTime zonedNow = ZonedDateTime.now(zoneId);
                    DateTimeFormatter dateZoneFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault());
                    currentDate.setText(zonedNow.format(dateZoneFormatter));
                } catch (Exception e) {
                    // Fallback to default date if timezone is invalid
                    currentDate.setText(dateFormat.format(now));
                }
            } else {
                currentDate.setText(dateFormat.format(now));
            }
        }
        if (currentDateNav != null) {
            if(timezone != null && !timezone.isEmpty()) {
                try {
                    ZoneId zoneId = ZoneId.of(timezone);
                    ZonedDateTime zonedNow = ZonedDateTime.now(zoneId);
                    DateTimeFormatter dateNavZoneFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault());
                    currentDateNav.setText(zonedNow.format(dateNavZoneFormatter));
                } catch (Exception e) {
                    // Fallback to default date if timezone is invalid
                    currentDateNav.setText(dateNavFormat.format(now));
                }
            } else {
                currentDateNav.setText(dateNavFormat.format(now));
            }
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timeHandler != null && timeRunnable != null) {
            timeHandler.removeCallbacks(timeRunnable);
        }
        
        // Cancel scheduled status update timers
        cancelScheduledUpdates();
        
        // Stop screen keep-alive mechanism
        stopScreenKeepAlive();
        
        // Cleanup connectivity monitoring
        cleanupConnectivityMonitoring();
        
        // Release wake lock
        releaseWakeLock();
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
                // Try API first, if fails use existing logic
                tryAPIFirstThenHandleMessage(event.getMessage());
                triggerStatusUpdate();
            }else  if(Preferences.KEY_ADMIN_CODES.equals(event.getType())) {
                JSONObject jsonMessage = new JSONObject(event.getMessage());
                //handle device not registered
                String customerId = jsonMessage.optString("customer_id");
                Log.i(TAG, "handleMessageEvent: "+customerId);
                if(customerId.isEmpty() || "None".equalsIgnoreCase(customerId)){
                    handleRemoveDevice();
                }
            }else  if(Preferences.SCREENSHOT.equals(event.getType())) {
                captureScreenShotAndUpload();
            }
        }catch (Exception  e){
            e.printStackTrace();
            Toast.makeText(this, "Internal server error!", Toast.LENGTH_SHORT).show();
        }
    }

    private void captureScreenShotAndUpload() throws JSONException {
        Toast.makeText(this, "Screenshot request received.", Toast.LENGTH_SHORT).show();
        View rootView = getWindow().getDecorView().getRootView();
        Bitmap screenshot = CommonUtils.getScreenshotFromView(rootView);
        String base64Image = CommonUtils.convertBitmapToBase64(screenshot);
        String displayData = Preferences.get(this, Preferences.DISPLAY_DATA);
        JSONObject stateMsg = new JSONObject(displayData);
        String meetingSpaceId = stateMsg.optString("device_id");
        ScreenshotRequest request = new ScreenshotRequest(meetingSpaceId, base64Image);
        String token = Preferences.get(MainActivity.this, Preferences.KEY_FCM_TOKEN);
        APIInterface apiService = APIClient.getClient().create(APIInterface.class);
        Call<Void> call = apiService.uploadScreenshot(token, request);
        call.enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull retrofit2.Response<Void> response) {
                Toast.makeText(MainActivity.this, "Screenshot uploaded successfully!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error uploading screenshot: "+t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }


    private void handleMessageEvent(String message) {
        // Save display data log before processing
        saveDisplayDataLog(message);

        JSONObject jsonMessage = null;
        try {
            jsonMessage = new JSONObject(message);
            String imageUrl = jsonMessage.optString("display_device_screensaver_url");
            String screensaverType = "";
            // Choose layout based on flag and config
            if (!imageUrl.isEmpty()) {
                // Check for display_device_screensaver_config
                screensaverType = jsonMessage.optString("display_device_screensaver_config");

                if (screensaverType.contains("BACKGROUND")) {
                    // If type is BACKGROUND, use normal layout
                    setContentView(R.layout.activity_main);
                } else {
                    // Otherwise use layout with ad
                    setContentView(R.layout.activity_main_with_ad);
                }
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

            populateDataToScreen(imageUrl, jsonMessage, screensaverType);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }


    }

    private void populateDataToScreen(String imageUrl, JSONObject jsonMessage, String screensaverType) throws JSONException {

        try {
            // Set timezone from JSON message
            timezone = jsonMessage.optString("timezone");
            if (!imageUrl.isEmpty()) {
                imageUrl = imageUrl.contains("https") ? imageUrl : "https://zpcqtjhegmmsrlfldzen.supabase.co/storage/v1/object/public/meeting-space-videos/" + imageUrl;
                ImageView imageView = findViewById(R.id.imageViewFull);

                if (screensaverType.contains("NO_BOOKING")) {
                    imageView.setVisibility(VISIBLE);
                    //load ad image
                    Glide.with(this)
                            .load(imageUrl)
                            .centerCrop()
                            .into(imageView);
                }else {
                    imageView.setVisibility(GONE);
                    RelativeLayout mainLayout = findViewById(R.id.main);
                    //load ad image as background
                    Glide.with(this)
                            .asBitmap()
                            .load(imageUrl)
                            .centerCrop()
                            .into(new com.bumptech.glide.request.target.CustomTarget<android.graphics.Bitmap>() {
                                @Override
                                public void onResourceReady(@NonNull android.graphics.Bitmap resource, com.bumptech.glide.request.transition.Transition<? super android.graphics.Bitmap> transition) {
                                    android.graphics.drawable.BitmapDrawable bitmapDrawable = new android.graphics.drawable.BitmapDrawable(getResources(), resource);
                                    mainLayout.setBackground(bitmapDrawable);
                                }

                                @Override
                                public void onLoadCleared(android.graphics.drawable.Drawable placeholder) {
                                    // Handle cleanup if needed
                                }
                            });
                }
            }

            String logo = jsonMessage.optString("logo");
            if (!logo.isEmpty()) {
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
                int size = (int)(Math.min(width, height) * 1.2); // square QR code
                qrCode.setImageBitmap(CommonUtils.generateQRCode(bookingAppUrl, 1000));
            });

            String displayFields = jsonMessage.optString("display_fields")
                    .replace("[", "")
                    .replace("]", "");

            meetingPodName.setText(jsonMessage.optString("meeting_space_name"));
            textViewCapacity.setText(String.format("Capacity: %s People", jsonMessage.optString("capacity")));
            // Setup time slots with actual data from JSON
            setupTimeSlots();
            updateTimeSlotsFromJson(jsonMessage);

            handleDisplayDataForEachState(jsonMessage, displayFields);


            hideTheDisabledFields(displayFields);
        }catch (Exception e){
            e.printStackTrace();
        }

    }

    private void hideTheDisabledFields(String displayFields) {
        if(!displayFields.isEmpty()){
            if(!displayFields.contains("meetingRoom")){
                meetingPodName.setVisibility(GONE);
            }
        }
    }

    private void handleRemoveDevice() {
        Preferences.clearPreferenceKey(this, Preferences.DISPLAY_DATA);
        Preferences.clearPreference(this);
        Intent intent = new Intent(MainActivity.this, SplashScreenActivity.class);
        startActivity(intent);
        finish();
    }

    private void handleDisplayDataForEachState(JSONObject jsonMessage, String displayFields){

        switch (jsonMessage.optString("state")) {
            case "disabled":
                findViewById(R.id.overlay).setBackgroundResource(R.drawable.background_grey_overlay);
                setFieldsData("Disabled", "Temporarily unavailable — \nback as soon as possible");
                break;
            case "in-maintenance":
                findViewById(R.id.overlay).setBackgroundResource(R.drawable.background_red_overlay);
                setFieldsData("In-Maintenance Now", String.format("in service until %s", formatToLocalTime(jsonMessage.optString("booked_until"))));
                break;
            case "in-use":
                if("Admin".equalsIgnoreCase(jsonMessage.optString("booked_by"))){
                    setFieldsData("In-Maintenance Now", String.format("in service until %s", formatToLocalTime(jsonMessage.optString("booked_until"))));
                    findViewById(R.id.overlay).setBackgroundResource(R.drawable.background_red_overlay);
                }else {
                    findViewById(R.id.overlay).setBackgroundResource(R.drawable.background_yellow_overlay);
                    if(displayFields.isEmpty() || displayFields.contains("bookedUntil")){
                        if(displayFields.isEmpty() || displayFields.contains("bookingName")) {
                            setFieldsData("In-Use Now", String.format("booked until %s by %s", formatToLocalTime(jsonMessage.optString("booked_until")), jsonMessage.optString("booked_by")));
                        }else {
                            setFieldsData("In-Use Now", String.format("booked until %s", formatToLocalTime(jsonMessage.optString("booked_until"))));
                        }
                    }else{
                        setFieldsData("In-Use Now","");
                        availabilityDuration.setVisibility(GONE);
                    }
                }
                break;
            case "available":
                findViewById(R.id.overlay).setBackgroundResource(R.drawable.background_green_overlay);
                if(displayFields.isEmpty() || displayFields.contains("availableUntil")){
                    setFieldsData("Available", String.format("available until %s", formatToLocalTime(jsonMessage.optString("available_until"))));
                }else{
                    availabilityDuration.setVisibility(GONE);
                }
                break;
            case "not-assigned":
                findViewById(R.id.overlay).setBackgroundResource(R.drawable.background_grey_overlay);
                setFieldsData("Not Assigned", "");
                break;
            case "reserved":
                //in service case
                if("Admin".equalsIgnoreCase(jsonMessage.optString("booked_by"))){
                    setFieldsData("In-Maintenance Now", String.format("in service until %s", formatToLocalTime(jsonMessage.optString("booked_until"))));
                    findViewById(R.id.overlay).setBackgroundResource(R.drawable.background_red_overlay);
                }else {
                    findViewById(R.id.overlay).setBackgroundResource(R.drawable.background_yellow_overlay);
                    if(displayFields.isEmpty() || displayFields.contains("bookedUntil")){
                        if(displayFields.isEmpty() || displayFields.contains("bookingName")) {
                            setFieldsData("Reserved", String.format("booked until %s by %s", formatToLocalTime(jsonMessage.optString("booked_until")), jsonMessage.optString("booked_by")));
                        }else {
                            setFieldsData("Reserved", String.format("booked until %s", formatToLocalTime(jsonMessage.optString("booked_until"))));
                        }
                    }else{
                        setFieldsData("Reserved","");
                        availabilityDuration.setVisibility(GONE);
                    }
                }
                break;
            case "not-available":
                findViewById(R.id.overlay).setBackgroundResource(R.drawable.background_red_overlay);
                setFieldsData("Not Available", "not available for the day");
                break;
            case "available-now":
                findViewById(R.id.overlay).setBackgroundResource(R.drawable.background_green_overlay);
                if(displayFields.isEmpty() || displayFields.contains("availableUntil")){
                    setFieldsData("Available Now", String.format("available until %s", formatToLocalTime(jsonMessage.optString("available_until"))));
                }else{
                    availabilityDuration.setVisibility(GONE);
                }
                break;
            case "available-at":
                findViewById(R.id.overlay).setBackgroundResource(R.drawable.background_green_overlay);
                if(displayFields.isEmpty() || displayFields.contains("availableUntil")){
                    setFieldsData("Available At", String.format("%s", formatToLocalTime(jsonMessage.optString("next_available_time"))));
                }else{
                    availabilityDuration.setVisibility(GONE);
                }
                break;
        }
    }

    private void setFieldsData(String status, String subMessage){
        availabilityStatus.setVisibility(VISIBLE);
        availabilityDuration.setVisibility(VISIBLE);
        availabilityStatus.setText(status);
        availabilityDuration.setText(subMessage);
    }

    public static String formatToLocalTime(String isoDateTime) {
        try {
            // Parse the ISO string with timezone
            ZonedDateTime zonedDateTime = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                zonedDateTime = ZonedDateTime.parse(isoDateTime);
                // Convert to configured timezone or fallback to device's default timezone
                ZoneId targetZone;
                if (timezone != null && !timezone.isEmpty()) {
                    try {
                        targetZone = ZoneId.of(timezone);
                    } catch (Exception e) {
                        // Fallback to system default if configured timezone is invalid
                        targetZone = ZoneId.systemDefault();
                    }
                } else {
                    targetZone = ZoneId.systemDefault();
                }
                ZonedDateTime localTime = zonedDateTime.withZoneSameInstant(targetZone);
                // Format only the time (e.g., 9:30 AM)
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault());
                return localTime.format(formatter);
            }
        }catch (Exception e ){
            e.printStackTrace();
        }
        return "";
    }
    
    /**
     * Checks if a time slot is current or in the future
     * @param startDateTime The ISO datetime string for the start time
     * @param endDateTime The ISO datetime string for the end time
     * @return true if the time slot is current or future, false if it's in the past
     */
    private boolean isTimeSlotCurrentOrFuture(String startDateTime, String endDateTime) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ZonedDateTime slotStartDateTime = ZonedDateTime.parse(startDateTime);
                ZonedDateTime slotEndDateTime = ZonedDateTime.parse(endDateTime);
                
                // Get current time in the configured timezone or system default
                ZoneId targetZone;
                if (timezone != null && !timezone.isEmpty()) {
                    try {
                        targetZone = ZoneId.of(timezone);
                    } catch (Exception e) {
                        targetZone = ZoneId.systemDefault();
                    }
                } else {
                    targetZone = ZoneId.systemDefault();
                }
                
                ZonedDateTime now = ZonedDateTime.now(targetZone);
                
                // Include slots that are:
                // 1. Currently ongoing (now is between start and end)
                // 2. Future slots (start time is in the future)
                // 3. Recently started slots (within 5 minutes of start time)
                boolean isCurrentlyOngoing = now.isAfter(slotStartDateTime) && now.isBefore(slotEndDateTime);
                boolean isFutureSlot = slotStartDateTime.isAfter(now);
                boolean isRecentlyStarted = slotStartDateTime.isAfter(now.minusMinutes(5)) && slotStartDateTime.isBefore(now.plusMinutes(5));
                
                return isCurrentlyOngoing || isFutureSlot || isRecentlyStarted;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error checking if time slot is current or future: " + e.getMessage());
            // If there's an error parsing, include the slot to be safe
            return true;
        }
        return true; // Default to including the slot if we can't determine
    }
    
    private void setupTimeSlotsRecycler() {
        timeSlotsRecycler.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        timeSlotAdapter = new TimeSlotAdapter(this, new ArrayList<>());
        timeSlotsRecycler.setAdapter(timeSlotAdapter);
    }
    
    private void setupTimeSlots() {
        // This method will be called with actual API data
        // For now, create empty list - will be populated by updateTimeSlotsFromJson
        List<TimeSlot> timeSlots = new ArrayList<>();
        timeSlotAdapter.updateTimeSlots(timeSlots);
    }
    
    /**
     * Updates time slots from JSON response data
     * @param jsonMessage The JSON response containing today_bookings and day_availability
     */
    public void updateTimeSlotsFromJson(JSONObject jsonMessage) {
        List<TimeSlot> timeSlots = new ArrayList<>();
        
        try {
            Log.d(TAG, "Processing time slots from JSON data");
            

            //parsing api data
            if (jsonMessage.has("todays_bookings")) {
                org.json.JSONArray todayBookings = jsonMessage.getJSONArray("todays_bookings");
                Log.d(TAG, "Found " + todayBookings.length() + " todays_bookings");

                for (int i = 0; i < todayBookings.length(); i++) {
                    try {
                        org.json.JSONObject booking = todayBookings.getJSONObject(i);
                        String startDateTime = booking.getString("start_datetime");
                        String endDateTime = booking.getString("end_datetime");
                        
                        // Check if this time slot is current or future
                        if (isTimeSlotCurrentOrFuture(startDateTime, endDateTime)) {
                            String startTime = formatToLocalTime(startDateTime);
                            String endTime = formatToLocalTime(endDateTime);

                            if (!startTime.isEmpty() && !endTime.isEmpty()) {
                                timeSlots.add(new TimeSlot("Busy", startTime, endTime));
                                Log.d(TAG, "Added Busy slot: " + startTime + " - " + endTime);
                            }
                        } else {
                            Log.d(TAG, "Skipped past Busy slot: " + startDateTime);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error processing booking at index " + i + ": " + e.getMessage());
                    }
                }
            }

            // Process day_availability (Available slots)
            if (jsonMessage.has("day_availability")) {
                org.json.JSONArray dayAvailability = jsonMessage.getJSONArray("day_availability");
                Log.d(TAG, "Found " + dayAvailability.length() + " day_availability slots");

                for (int i = 0; i < dayAvailability.length(); i++) {
                    try {
                        org.json.JSONObject availability = dayAvailability.getJSONObject(i);
                        String startDateTime = availability.getString("start_datetime");
                        String endDateTime = availability.getString("end_datetime");
                        
                        // Check if this time slot is current or future
                        if (isTimeSlotCurrentOrFuture(startDateTime, endDateTime)) {
                            String startTime = formatToLocalTime(startDateTime);
                            String endTime = formatToLocalTime(endDateTime);

                            if (!startTime.isEmpty() && !endTime.isEmpty()) {
                                timeSlots.add(new TimeSlot("Available", startTime, endTime));
                                Log.d(TAG, "Added Available slot: " + startTime + " - " + endTime);
                            }
                        } else {
                            Log.d(TAG, "Skipped past Available slot: " + startDateTime);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error processing availability at index " + i + ": " + e.getMessage());
                    }
                }
            }

            
            // Sort time slots by start time for better display
            if (!timeSlots.isEmpty()) {
                timeSlots.sort((slot1, slot2) -> {
                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());
                        Date time1 = sdf.parse(slot1.getTimeFrom());
                        Date time2 = sdf.parse(slot2.getTimeFrom());
                        return time1.compareTo(time2);
                    } catch (Exception e) {
                        Log.e(TAG, "Error sorting time slots: " + e.getMessage());
                        return 0;
                    }
                });
                
                Log.d(TAG, "Total time slots processed: " + timeSlots.size());
            } else {
                Log.w(TAG, "No time slots found in JSON data");
            }
            
            // Update the adapter with the processed time slots
            if (timeSlotAdapter != null) {
                timeSlotAdapter.updateTimeSlots(timeSlots);
                Log.d(TAG, "Time slots updated in adapter");
            } else {
                Log.e(TAG, "TimeSlotAdapter is null, cannot update time slots");
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error processing time slots from JSON: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Method to update time slots from API data
    public void updateTimeSlots(List<TimeSlot> timeSlots) {
        if (timeSlotAdapter != null) {
            timeSlotAdapter.updateTimeSlots(timeSlots);
        }
    }

    private void postMeetingSpaceStatus() {
        try {
            String displayData = Preferences.get(this, Preferences.DISPLAY_DATA);
            JSONObject stateMsg = new JSONObject(displayData);
            String meetingSpaceId = stateMsg.optString("id");

            if (meetingSpaceId.isEmpty()) {
                Log.e(TAG, "Meeting space ID (Android ID) is null or empty");
                return;
            }

            if (displayData == null || displayData.isEmpty()) {
                Log.w(TAG, "Display data is null or empty, skipping update");
                return;
            }

            MeetingSpaceStatusRequest request = new MeetingSpaceStatusRequest(meetingSpaceId, stateMsg);
            // Print the JSON data being sent
            Log.i(TAG, "=== MEETING SPACE STATUS REQUEST ===");
            Log.i(TAG, "Meeting Space ID: " + meetingSpaceId);
            Log.i(TAG, "State Message JSON: " + stateMsg.toString());
            Log.i(TAG, "=====================================");

            APIInterface apiService = APIClient.getClient().create(APIInterface.class);

            Call<Void> call = apiService.updateMeetingSpaceStatus(request);
            call.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Log.i(TAG, "Meeting space status posted successfully for device: " + meetingSpaceId);
                    } else {
                        Log.e(TAG, "Meeting space status update failed with response code: " + response.code());
                        if (response.errorBody() != null) {

                            Log.e(TAG, "Error body: " + response.errorBody().toString());
                        }
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Log.e(TAG, "Meeting space status API call failed: " + t.getMessage());
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error parsing display data as JSON: " + e.getMessage());
        }
    }
    
    /**
     * Try API first, if fails use existing logic (unchanged)
     */
    private void tryAPIFirstThenHandleMessage(String messageData) throws JSONException{
        try {
            // Get Firebase token from preferences
            String firebaseToken = Preferences.get(this, Preferences.KEY_FCM_TOKEN);
            if (firebaseToken.isEmpty()) {
                Log.d(TAG, "Firebase token not found, using existing logic");
                handleMessageEvent(messageData);
                return;
            }

            // Extract meeting space ID from message data
            JSONObject messageJson = new JSONObject(messageData);
            String meetingSpaceId = messageJson.optString("id");
            
            if (meetingSpaceId.isEmpty()) {
                Log.d(TAG, "Meeting space ID not found, using existing logic");
                handleMessageEvent(messageData);
                return;
            }

            Log.i(TAG, "Trying API first for meeting space ID: " + meetingSpaceId);
            
            APIInterface apiService = APIClient.getClient().create(APIInterface.class);
            Call<com.google.gson.JsonObject> call = apiService.getMeetingSpaceDetails(firebaseToken, meetingSpaceId);
            
            call.enqueue(new Callback<com.google.gson.JsonObject>() {
                @Override
                public void onResponse(Call<com.google.gson.JsonObject> call, Response<com.google.gson.JsonObject> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        try {
                            // Convert Gson JsonObject to JSONObject for compatibility
                            String jsonString = response.body().toString();
                            JSONObject apiData = new JSONObject(jsonString);
                            
                            Log.i(TAG, "API call successful, merging API data with message data");
                            
                            // Create merged data by combining message data with API arrays
                            JSONObject mergedData = mergeMessageDataWithAPI(messageData, apiData);
                            
                            Log.i(TAG, "Merged data: " + mergedData.toString());
                            // Save the merged data to preferences
                            Preferences.save(MainActivity.this, Preferences.DISPLAY_DATA, mergedData.toString());
                            handleMessageEvent(mergedData.toString());
                        } catch (JSONException e) {
                            Log.e(TAG, "Error parsing API response, using existing logic: " + e.getMessage());
                            handleMessageEvent(messageData);
                        }
                    } else {
                        Log.d(TAG, "API call failed with response code: " + response.code() + ", using existing logic");
                        handleMessageEvent(messageData);
                    }
                }

                @Override
                public void onFailure(Call<com.google.gson.JsonObject> call, Throwable t) {
                    Log.d(TAG, "API call failed, using existing logic: " + t.getMessage());
                    handleMessageEvent(messageData);
                }
            });
            
        } catch (Exception e) {
            Log.e(TAG, "Error in API call, using existing logic: " + e.getMessage());
            handleMessageEvent(messageData);
        }
    }
    
    /**
     * Merge message data with API data
     * - Take day_availability and todays_bookings from API response
     * - Remove today_bookings and day_availability from message data
     * - Add API arrays to message data
     */
    private JSONObject mergeMessageDataWithAPI(String messageData, JSONObject apiData) throws JSONException {
        // Parse the original message data
        JSONObject messageJson = new JSONObject(messageData);
        
        // Create a copy of message data
        JSONObject mergedData = new JSONObject(messageJson.toString());
        
        // Remove existing arrays from message data
        if (mergedData.has("today_bookings")) {
            mergedData.remove("today_bookings");
            Log.d(TAG, "Removed today_bookings from message data");
        }
        if (mergedData.has("day_availability")) {
            mergedData.remove("day_availability");
            Log.d(TAG, "Removed day_availability from message data");
        }
        
        // Add API arrays to merged data
        if (apiData.has("day_availability")) {
            mergedData.put("day_availability", apiData.getJSONArray("day_availability"));
            Log.d(TAG, "Added day_availability from API response");
        }
        if (apiData.has("todays_bookings")) {
            mergedData.put("todays_bookings", apiData.getJSONArray("todays_bookings"));
            Log.d(TAG, "Added todays_bookings from API response");
        }
        
        Log.i(TAG, "Successfully merged API data with message data");
        return mergedData;
    }
    
    /**
     * Manually trigger status update (for testing purposes)
     */
    public void triggerStatusUpdate() {
        Log.i(TAG, "Manually triggering status update");
        postMeetingSpaceStatus();
    }
    
    /**
     * Refresh data - try API first, fallback to existing logic
     */
    public void refreshDataFromAPI() throws JSONException {
        String displayData = Preferences.get(this, Preferences.DISPLAY_DATA);
        if (!displayData.isEmpty()) {
            Log.i(TAG, "Refreshing data - trying API first, fallback to existing logic");
            tryAPIFirstThenHandleMessage(displayData);
        } else {
            Log.w(TAG, "No stored data available for refresh");
        }
    }
    
    /**
     * Save display data to logs
     */
    private void saveDisplayDataLog(String displayData) {
        try {
            JSONObject jsonData = new JSONObject(displayData);
            String meetingSpaceName = jsonData.optString("meeting_space_name", "Unknown");
            String state = jsonData.optString("state", "Unknown");
            
            DisplayDataLog log = new DisplayDataLog(
                meetingSpaceName,
                state,
                displayData,
                new Date()
            );
            
            // Add to the beginning of the list (most recent first)
            displayDataLogs.addFirst(log);
            
            // Keep only the last MAX_LOG_ENTRIES
            while (displayDataLogs.size() > MAX_LOG_ENTRIES) {
                displayDataLogs.removeLast();
            }
            
            Log.i(TAG, "Saved display data log. Total logs: " + displayDataLogs.size());
            
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing display data for logging: " + e.getMessage());
        }
    }
    
    /**
     * Show display data logs in a popup dialog
     * Latest logs are shown first (most recent at the top)
     */
    private void showDisplayDataLogsDialog() {
        if (displayDataLogs.isEmpty()) {
            Toast.makeText(this, "No display data logs available", Toast.LENGTH_SHORT).show();
            return;
        }
        
        StringBuilder logText = new StringBuilder();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        
        // Display logs in order (latest first since we use addFirst() when adding)
        for (int i = 0; i < displayDataLogs.size(); i++) {
            DisplayDataLog log = displayDataLogs.get(i);
            logText.append("=== Log Entry ").append(i + 1).append(" (Latest First) ===\n");
            logText.append("Time: ").append(dateFormat.format(log.getTimestamp())).append("\n");
            logText.append("Meeting Space: ").append(log.getMeetingSpaceName()).append("\n");
            logText.append("State: ").append(log.getState()).append("\n");
            logText.append("Data:\n").append(formatJsonData(log.getDisplayData())).append("\n\n");
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Display Data Logs (Latest " + displayDataLogs.size() + " entries - Newest First)")
               .setMessage(logText.toString())
               .setPositiveButton("Close", null)
               .setNegativeButton("Clear Logs", (dialog, which) -> {
                   displayDataLogs.clear();
                   Toast.makeText(MainActivity.this, "Logs cleared", Toast.LENGTH_SHORT).show();
               });
        
        AlertDialog dialog = builder.create();
        dialog.show();
    }
    
    /**
     * Format JSON data for better readability
     */
    private String formatJsonData(String jsonString) {
        try {
            JSONObject jsonObject = new JSONObject(jsonString);
            return formatJsonObject(jsonObject, 0);
        } catch (JSONException e) {
            Log.e(TAG, "Error formatting JSON: " + e.getMessage());
            return jsonString; // Return original string if formatting fails
        }
    }
    
    /**
     * Recursively format JSON object with proper indentation
     */
    private String formatJsonObject(JSONObject jsonObject, int indentLevel) throws JSONException {
        StringBuilder formatted = new StringBuilder();
        String indent = "  ".repeat(indentLevel);
        
        formatted.append("{\n");
        
        // Use Iterator to get keys instead of getNames()
        java.util.Iterator<String> keys = jsonObject.keys();
        boolean first = true;
        
        while (keys.hasNext()) {
            String key = keys.next();
            Object value = jsonObject.get(key);
            
            if (!first) {
                formatted.append(",\n");
            }
            first = false;
            
            formatted.append(indent).append("  \"").append(key).append("\": ");
            
            if (value instanceof JSONObject) {
                formatted.append(formatJsonObject((JSONObject) value, indentLevel + 1));
            } else if (value instanceof org.json.JSONArray) {
                formatted.append(formatJsonArray((org.json.JSONArray) value, indentLevel + 1));
            } else if (value instanceof String) {
                formatted.append("\"").append(value).append("\"");
            } else if (value == JSONObject.NULL) {
                formatted.append("null");
            } else {
                formatted.append(value);
            }
        }
        
        formatted.append("\n").append(indent).append("}");
        return formatted.toString();
    }
    
    /**
     * Format JSON array with proper indentation
     */
    private String formatJsonArray(org.json.JSONArray jsonArray, int indentLevel) throws JSONException {
        StringBuilder formatted = new StringBuilder();
        String indent = "  ".repeat(indentLevel);
        
        formatted.append("[\n");
        
        for (int i = 0; i < jsonArray.length(); i++) {
            Object value = jsonArray.get(i);
            
            if (i > 0) {
                formatted.append(",\n");
            }
            
            formatted.append(indent).append("  ");
            
            if (value instanceof JSONObject) {
                formatted.append(formatJsonObject((JSONObject) value, indentLevel + 1));
            } else if (value instanceof org.json.JSONArray) {
                formatted.append(formatJsonArray((org.json.JSONArray) value, indentLevel + 1));
            } else if (value instanceof String) {
                formatted.append("\"").append(value).append("\"");
            } else if (value == JSONObject.NULL) {
                formatted.append("null");
            } else {
                formatted.append(value);
            }
        }
        
        formatted.append("\n").append(indent).append("]");
        return formatted.toString();
    }

    private void startScheduledStatusUpdates() {
        // Start timer for XX:05
        startStatusUpdateTimer(5, true);
        
        // Start timer for XX:35
        startStatusUpdateTimer(35, false);
        
        Log.i(TAG, "Started scheduled status updates for XX:05 and XX:35 every hour");
    }
    
    private void startStatusUpdateTimer(int targetMinute, boolean isTimer05) {
        long delayMillis = calculateDelayToNextMinute(targetMinute);
        
        CountDownTimer timer = new CountDownTimer(delayMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                // Optional: Log countdown progress
                if (millisUntilFinished % 60000 == 0) { // Log every minute
                    long minutesLeft = millisUntilFinished / 60000;
                    Log.d(TAG, "Status update timer XX:" + String.format("%02d", targetMinute) + " - " + minutesLeft + " minutes remaining");
                }
            }
            
            @Override
            public void onFinish() {
                Log.i(TAG, "Status update timer XX:" + String.format("%02d", targetMinute) + " finished - triggering update");
                postMeetingSpaceStatus();
                
                // Restart timer for next hour
                startStatusUpdateTimer(targetMinute, isTimer05);
            }
        };
        
        // Store reference to timer
        if (isTimer05) {
            statusUpdateTimer05 = timer;
        } else {
            statusUpdateTimer35 = timer;
        }
        
        timer.start();
        
        // Calculate and log next trigger time
        Calendar nextTrigger = Calendar.getInstance();
        nextTrigger.add(Calendar.MILLISECOND, (int) delayMillis);
        Log.i(TAG, "Started status update timer for XX:" + String.format("%02d", targetMinute) + 
              " - Next trigger: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(nextTrigger.getTime()));
    }
    
    private long calculateDelayToNextMinute(int targetMinute) {
        Calendar now = Calendar.getInstance();
        Calendar target = Calendar.getInstance();
        
        // Set target minute
        target.set(Calendar.MINUTE, targetMinute);
        target.set(Calendar.SECOND, 0);
        target.set(Calendar.MILLISECOND, 0);
        
        // If target time has passed for this hour, schedule for next hour
        if (target.getTimeInMillis() <= now.getTimeInMillis()) {
            target.add(Calendar.HOUR, 1);
        }
        
        return target.getTimeInMillis() - now.getTimeInMillis();
    }
    
    private void cancelScheduledUpdates() {
        if (statusUpdateTimer05 != null) {
            statusUpdateTimer05.cancel();
            statusUpdateTimer05 = null;
        }
        
        if (statusUpdateTimer35 != null) {
            statusUpdateTimer35.cancel();
            statusUpdateTimer35 = null;
        }
        
        Log.i(TAG, "Cancelled scheduled status updates");
    }
    
    /**
     * Data class to store display data logs
     */
    private static class DisplayDataLog {
        private final String meetingSpaceName;
        private final String state;
        private final String displayData;
        private final Date timestamp;
        
        public DisplayDataLog(String meetingSpaceName, String state, String displayData, Date timestamp) {
            this.meetingSpaceName = meetingSpaceName;
            this.state = state;
            this.displayData = displayData;
            this.timestamp = timestamp;
        }
        
        public String getMeetingSpaceName() {
            return meetingSpaceName;
        }
        
        public String getState() {
            return state;
        }
        
        public String getDisplayData() {
            return displayData;
        }
        
        public Date getTimestamp() {
            return timestamp;
        }
    }

}