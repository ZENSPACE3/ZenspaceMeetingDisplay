package io.zenspace.zenspacemeetingdisplay;

import static android.provider.Settings.*;
import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import io.zenspace.zenspacemeetingdisplay.api.APIClient;
import io.zenspace.zenspacemeetingdisplay.api.APIInterface;
import io.zenspace.zenspacemeetingdisplay.model.BaseResponse;
import io.zenspace.zenspacemeetingdisplay.model.DeviceInfo;
import io.zenspace.zenspacemeetingdisplay.model.VerifyDisplayRequest;
import io.zenspace.zenspacemeetingdisplay.model.VerifyDisplayResponse;
import io.zenspace.zenspacemeetingdisplay.utils.Preferences;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DeviceRegistrationActivity extends AppCompatActivity {

    private EditText et;
    private TextView verifyButton;
    
    private ProgressBar progressBar;
    private static String TAG = "DeviceRegistrationActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Enable full screen mode
        enableFullScreenMode();
        
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_device_registration);
        
        // Initialize views
        initializeViews();

        // Setup verify button click listener
        setupVerifyButton();
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Check if device is already verified
        if (Preferences.isDeviceAuthenticated(DeviceRegistrationActivity.this)) {
            // Device already verified, go to MainActivity
            Intent intent = new Intent(DeviceRegistrationActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }
    
    /**
     * Enable full screen mode with immersive experience
     */
    private void enableFullScreenMode() {
        // Hide the status bar and navigation bar
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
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
        
        // Keep screen on
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        
        // Hide action bar if present
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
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
        progressBar = findViewById(R.id.progress_bar);
        et = findViewById(R.id.et);

        // Initialize verify button
        verifyButton = findViewById(R.id.verify_button);
    }
    

    private void setupVerifyButton() {
        verifyButton.setOnClickListener(v -> {
            verifyOTP();
        });
    }
    
    private void verifyOTP() {
        String verificationCode = et.getText().toString().trim();
        if (verificationCode.length() == 6) {
            verifyDisplay(verificationCode);
        } else {
            Toast.makeText(this, "Please enter complete 6-digit verification code", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Verify display using 6-digit code and get device token
     */
    private void verifyDisplay(String verificationCode) {
        progressBar.setVisibility(VISIBLE);
        verifyButton.setEnabled(false);
        
        // Create device info
        DeviceInfo deviceInfo = createDeviceInfo();
        
        // Create verify request
        VerifyDisplayRequest request = new VerifyDisplayRequest(verificationCode, deviceInfo);
        
        APIInterface apiService = APIClient.getClient(DeviceRegistrationActivity.this).create(APIInterface.class);
        Call<BaseResponse<VerifyDisplayResponse>> call = apiService.verifyDisplay(request);
        
        call.enqueue(new Callback<BaseResponse<VerifyDisplayResponse>>() {
            @Override
            public void onResponse(@NonNull Call<BaseResponse<VerifyDisplayResponse>> call, @NonNull Response<BaseResponse<VerifyDisplayResponse>> response) {
                progressBar.setVisibility(GONE);
                verifyButton.setEnabled(true);
                
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<VerifyDisplayResponse> baseResponse = response.body();
                    
                    if (baseResponse.getSuccess() != null && baseResponse.getSuccess() && baseResponse.getData() != null) {
                        VerifyDisplayResponse verifyResponse = baseResponse.getData();
                        
                        // Save verification response data
                        Preferences.saveVerificationResponse(DeviceRegistrationActivity.this, verifyResponse);
                        
                        Log.i(TAG, "Display verified successfully. Display ID: " + verifyResponse.getId());
                        Log.i(TAG, "Device token saved");
                        
                        Toast.makeText(DeviceRegistrationActivity.this, "Display verified successfully!", Toast.LENGTH_SHORT).show();
                        
                        // Navigate to MainActivity
                        Intent intent = new Intent(DeviceRegistrationActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        String errorMessage = baseResponse.getMessage() != null ? baseResponse.getMessage() : "Verification failed";
                        Log.e(TAG, "Verification failed: " + errorMessage);
                        Toast.makeText(DeviceRegistrationActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMessage = "Verification failed. Please try again.";
                    if (response.errorBody() != null) {
                        try {
                            errorMessage = response.errorBody().string();
                        } catch (Exception e) {
                            Log.e(TAG, "Error reading error body: " + e.getMessage());
                        }
                    }
                    Log.e(TAG, "Response unsuccessful: " + response.code() + " - " + errorMessage);
                    Toast.makeText(DeviceRegistrationActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<VerifyDisplayResponse>> call, Throwable t) {
                progressBar.setVisibility(GONE);
                verifyButton.setEnabled(true);
                Log.e(TAG, "API Call Failed: " + t.getMessage());
                Toast.makeText(DeviceRegistrationActivity.this, "Failed to verify display: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    /**
     * Create DeviceInfo object with current device information
     */
    private DeviceInfo createDeviceInfo() {
        DeviceInfo deviceInfo = new DeviceInfo();
        
        // Set platform
        deviceInfo.setPlatform("android");
        
        // Set model
        deviceInfo.setModel(Build.MODEL);
        
        // Set OS
        deviceInfo.setOs("Android");
        
        // Set OS version
        deviceInfo.setOsVersion(Build.VERSION.RELEASE);
        
        // Set app version (you may need to get this from BuildConfig or PackageManager)
        try {
            String appVersion = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            deviceInfo.setAppVersion(appVersion);
        } catch (Exception e) {
            deviceInfo.setAppVersion("1.0.0");
        }
        
        return deviceInfo;
    }




}