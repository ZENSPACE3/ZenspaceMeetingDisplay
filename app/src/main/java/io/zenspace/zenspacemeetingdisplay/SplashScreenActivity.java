package io.zenspace.zenspacemeetingdisplay;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import io.zenspace.zenspacemeetingdisplay.utils.Preferences;

public class SplashScreenActivity extends AppCompatActivity {

    private ImageView logo;
    private TextView mainTitle;
    private TextView subtitle;
    private ProgressBar progressBar;
    private boolean isInternetAvailable = false;
    private boolean isNotificationPermissionGranted = false;
    
    // Wake lock to keep screen always on
    private PowerManager.WakeLock wakeLock;
    
    // Permission launcher for notification permission
    private ActivityResultLauncher<String> notificationPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Enable full screen mode
        enableFullScreenMode();
        
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash_screen);
        
        // Initialize views
        logo = findViewById(R.id.logo);
        mainTitle = findViewById(R.id.main_title);
        subtitle = findViewById(R.id.subtitle);
        progressBar = findViewById(R.id.progress_bar);
        
        // Initialize permission launcher
        initializePermissionLauncher();
        
        // Apply window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        // Check permissions and internet connection
        checkPermissionsAndConnection();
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
    }
    
    /**
     * Acquire wake lock to keep screen always on
     */
    private void acquireWakeLock() {
        try {
            PowerManager powerManager = (PowerManager) getSystemService(POWER_SERVICE);
            if (powerManager != null) {
                wakeLock = powerManager.newWakeLock(
                    PowerManager.SCREEN_BRIGHT_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP,
                    "ZenSpaceMeetingDisplay::SplashScreenAlwaysOn"
                );
                wakeLock.acquire();
            }
        } catch (Exception e) {
            // Log error if needed
        }
    }
    
    /**
     * Release wake lock when activity is destroyed
     */
    private void releaseWakeLock() {
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
            wakeLock = null;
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
    
    private void startSplashAnimations() {
        // Initially hide elements
        logo.setAlpha(0f);
        mainTitle.setAlpha(0f);
        subtitle.setAlpha(0f);
        progressBar.setAlpha(0f);
        
        // Animate logo first
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            logo.animate().alpha(1f).setDuration(800).start();
            
            // Logo scale animation
            Animation scaleIn = AnimationUtils.loadAnimation(this, R.anim.logo_scale_in);
            scaleIn.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    // Start pulse animation after scale-in completes
                    Animation pulse = AnimationUtils.loadAnimation(SplashScreenActivity.this, R.anim.logo_pulse);
                    logo.startAnimation(pulse);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
            logo.startAnimation(scaleIn);
        }, 200);
        
        // Animate main title
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            mainTitle.animate().alpha(1f).setDuration(600).start();
        }, 600);
        
        // Animate subtitle
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            subtitle.animate().alpha(1f).setDuration(600).start();
        }, 900);
        
        // Show progress bar
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            progressBar.animate().alpha(1f).setDuration(600).start();
        }, 1200);
        
        // Navigate to next activity after 2 seconds
        new Handler(Looper.getMainLooper()).postDelayed(this::navigateToNextActivity, 2000); // 2 seconds total
    }
    
    private void initializePermissionLauncher() {
        notificationPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                isNotificationPermissionGranted = isGranted;
                if (isGranted) {
                    // Permission granted, proceed with internet check
                    checkInternetConnection();
                } else {
                    // Permission denied, show dialog to force user to grant permission
                    showNotificationPermissionDialog();
                }
            }
        );
    }
    
    private void checkPermissionsAndConnection() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Check notification permission for Android 13+
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                isNotificationPermissionGranted = true;
                checkInternetConnection();
            } else {
                // Request notification permission
                requestNotificationPermission();
            }
        } else {
            // For older Android versions, notification permission is granted by default
            isNotificationPermissionGranted = true;
            checkInternetConnection();
        }
    }
    
    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }
    
    private void showNotificationPermissionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.notification_permission_title))
               .setMessage(getString(R.string.notification_permission_message))
               .setCancelable(false)
               .setPositiveButton(getString(R.string.grant_permission), (dialog, which) -> {
                   // Open app settings to manually grant permission
                   openAppSettings();
               })
               .setNegativeButton(getString(R.string.exit_app), (dialog, which) -> {
                   // Exit the app
                   finish();
               });
        
        AlertDialog dialog = builder.create();
        dialog.show();
    }
    
    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(android.net.Uri.fromParts("package", getPackageName(), null));
        startActivity(intent);
        
        // Check permission again after returning from settings
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                    isNotificationPermissionGranted = true;
                    checkInternetConnection();
                } else {
                    // Still not granted, show dialog again
                    showNotificationPermissionDialog();
                }
            }
        }, 1000);
    }
    
    private void checkInternetConnection() {
        // Check internet connection in background
        new Thread(() -> {
            isInternetAvailable = isNetworkAvailable();
            
            // Run UI updates on main thread
            runOnUiThread(() -> {
                if (isInternetAvailable) {
                    // Internet is available, start animations
                    startSplashAnimations();
                } else {
                    // No internet connection, show error and retry
                    showNoInternetError();
                }
            });
        }).start();
    }
    
    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        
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
    
    private void showNoInternetError() {
        // Show error message
        Toast.makeText(this, getString(R.string.no_internet_message), Toast.LENGTH_LONG).show();
        
        // Update UI to show error state
        if (subtitle != null) {
            subtitle.setText(getString(R.string.no_internet_connection));
        }
        
        // Retry after 3 seconds
        new Handler(Looper.getMainLooper()).postDelayed(this::checkInternetConnection, 3000);
    }
    
    private void navigateToNextActivity() {
        // Check if device is verified (has device token)
        boolean isVerified = Preferences.isDeviceAuthenticated(SplashScreenActivity.this);
        
        Intent intent;
        if (isVerified) {
            // Device is verified, go to MainActivity
            intent = new Intent(SplashScreenActivity.this, MainActivity.class);
        } else {
            // Device not verified, go to verification screen
            intent = new Intent(SplashScreenActivity.this, DeviceRegistrationActivity.class);
        }
        startActivity(intent);
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Release wake lock
        releaseWakeLock();
    }
}