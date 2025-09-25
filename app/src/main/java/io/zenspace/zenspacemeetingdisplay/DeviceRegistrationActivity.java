package io.zenspace.zenspacemeetingdisplay;

import static android.provider.Settings.*;
import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.content.Intent;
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

import com.google.firebase.messaging.FirebaseMessaging;

import io.zenspace.zenspacemeetingdisplay.api.APIClient;
import io.zenspace.zenspacemeetingdisplay.api.APIInterface;
import io.zenspace.zenspacemeetingdisplay.model.CreateDeviceRequest;
import io.zenspace.zenspacemeetingdisplay.model.CreateDeviceResponse;
import io.zenspace.zenspacemeetingdisplay.model.VerifyCustomerRequest;
import io.zenspace.zenspacemeetingdisplay.model.VerifyCustomerResponse;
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

        //check if customer already registered
        String registrationCode = Preferences.get(DeviceRegistrationActivity.this, Preferences.REGISTRATION_CODE);
        if(!registrationCode.isEmpty()){
            Intent intent = new Intent(DeviceRegistrationActivity.this, DeviceRegistration2Activity.class);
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
        String otpString = et.getText().toString();
        if (otpString.length() == 6) {
            verifyCustomer(otpString);
        } else {
            android.widget.Toast.makeText(this, "Please enter complete 6-character OTP", android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private void verifyCustomer(String customerIdentifier) {
        progressBar.setVisibility(VISIBLE);
        APIInterface apiService = APIClient.getClient().create(APIInterface.class);

        VerifyCustomerRequest request = new VerifyCustomerRequest(customerIdentifier);
        Call<VerifyCustomerResponse> call = apiService.verifyCustomer(request);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<VerifyCustomerResponse> call, @NonNull Response<VerifyCustomerResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    VerifyCustomerResponse verifyResponse = response.body();
                    if (verifyResponse.isExists()) {
                        // Handle customer exists scenario
                        FirebaseMessaging.getInstance().getToken()
                                .addOnCompleteListener(task -> {
                                    if (!task.isSuccessful()) {
                                        progressBar.setVisibility(GONE);
                                        Log.w("FCM ANDROID", "Fetching FCM token failed", task.getException());
                                        Toast.makeText(DeviceRegistrationActivity.this, "Something Went Wrong. Try Again", Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                    String token = task.getResult();
                                    String androidID = Secure.getString(DeviceRegistrationActivity.this.getContentResolver(), Secure.ANDROID_ID);
                                    createDevice(androidID, verifyResponse.getId(), token);
                                });
                    } else {
                        progressBar.setVisibility(GONE);
                        // Handle customer not found scenario
                        Log.d(TAG, "Customer does not exist.");
                        Toast.makeText(DeviceRegistrationActivity.this, "Customer Not Found!", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    progressBar.setVisibility(GONE);

                    Log.e(TAG, "Response unsuccessful: " + response.message());
                    Toast.makeText(DeviceRegistrationActivity.this, "Error: " + response.message(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<VerifyCustomerResponse> call, Throwable t) {
                progressBar.setVisibility(GONE);
                Log.e(TAG, "API Call Failed: " + t.getMessage());
                Toast.makeText(DeviceRegistrationActivity.this, "Failed to verify customer", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void createDevice(String deviceId, String customerId, String gcmToken) {
        String device_type ="android_without_lock";
        Log.i(TAG, "ANDROID DEVICE ID:- " + deviceId + " " + "CUSTOMER ID:- " + customerId + " " + "FCM TOKEN:- " + gcmToken);
        Preferences.save(DeviceRegistrationActivity.this, Preferences.CUSTOMER_ID, customerId);
        Preferences.save(DeviceRegistrationActivity.this, Preferences.  KEY_FCM_TOKEN, gcmToken);
        APIInterface apiService = APIClient.getClient().create(APIInterface.class);
        CreateDeviceRequest request = new CreateDeviceRequest(deviceId, customerId, device_type, gcmToken);
        Call<CreateDeviceResponse> call = apiService.createDevice(request);
        call.enqueue(new Callback<CreateDeviceResponse>() {
            @Override
            public void onResponse(@NonNull Call<CreateDeviceResponse> call, @NonNull Response<CreateDeviceResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    CreateDeviceResponse deviceResponse = response.body();
                    Log.d(TAG, "Message: " + deviceResponse.getMessage());
                    Log.d(TAG, "Registration Code: " + deviceResponse.getRegistrationCode());
                    Preferences.save(DeviceRegistrationActivity.this, Preferences.REGISTRATION_CODE, deviceResponse.getRegistrationCode() + "");
                    Intent intent = new Intent(DeviceRegistrationActivity.this, DeviceRegistrationActivity.class);
                    startActivity(intent);
                    finish();

                } else {
                    Log.e(TAG, "Response unsuccessful: " + response.message());
                    Toast.makeText(DeviceRegistrationActivity.this, "Error: " + response.message(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<CreateDeviceResponse> call, Throwable t) {
                Log.e(TAG, "API Call Failed: " + t.getMessage());
                Toast.makeText(DeviceRegistrationActivity.this, "Failed to register device", Toast.LENGTH_LONG).show();
            }
        });
    }




}