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

    private EditText[] otpEditTexts = new EditText[6];
    private TextView verifyButton;
    
    private ProgressBar progressBar;
    private static String TAG = "DeviceRegistrationActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_device_registration);
        
        // Initialize views
        initializeViews();
        
        // Setup OTP input handling
        setupOTPInputHandling();
        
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
    
    private void initializeViews() {
        progressBar = findViewById(R.id.progress_bar);
        // Initialize OTP EditTexts
        otpEditTexts[0] = findViewById(R.id.otp_1);
        otpEditTexts[1] = findViewById(R.id.otp_2);
        otpEditTexts[2] = findViewById(R.id.otp_3);
        otpEditTexts[3] = findViewById(R.id.otp_4);
        otpEditTexts[4] = findViewById(R.id.otp_5);
        otpEditTexts[5] = findViewById(R.id.otp_6);
        
        // Initialize verify button
        verifyButton = findViewById(R.id.verify_button);
    }
    
    private void setupOTPInputHandling() {
        for (int i = 0; i < otpEditTexts.length; i++) {
            final int currentIndex = i;
            EditText currentEditText = otpEditTexts[i];
            
            // Set input type to allow alphanumeric characters
            currentEditText.setInputType(android.text.InputType.TYPE_CLASS_TEXT | 
                                       android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
            
            // Add text change listener for auto-focus
            currentEditText.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (s.length() == 1) {
                        // Move to next EditText if there is one
                        if (currentIndex < otpEditTexts.length - 1) {
                            otpEditTexts[currentIndex + 1].requestFocus();
                        } else {
                            // Last EditText, hide keyboard
                            currentEditText.clearFocus();
                        }
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
            
            // Handle backspace to move to previous EditText
            currentEditText.setOnKeyListener((v, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN) {
                    if (currentEditText.getText().length() == 0 && currentIndex > 0) {
                        // Move to previous EditText
                        otpEditTexts[currentIndex - 1].requestFocus();
                        return true;
                    }
                }
                return false;
            });
            
            // Handle IME action for last EditText
            if (i == otpEditTexts.length - 1) {
                currentEditText.setImeOptions(EditorInfo.IME_ACTION_DONE);
                currentEditText.setOnEditorActionListener((v, actionId, event) -> {
                    if (actionId == EditorInfo.IME_ACTION_DONE) {
                        // Verify OTP when done
                        verifyOTP();
                        return true;
                    }
                    return false;
                });
            }
        }
        
        // Set focus to first EditText
        otpEditTexts[0].requestFocus();
    }
    
    private void setupVerifyButton() {
        verifyButton.setOnClickListener(v -> {
            verifyOTP();
        });
    }
    
    private void verifyOTP() {
        StringBuilder otp = new StringBuilder();
        for (EditText editText : otpEditTexts) {
            otp.append(editText.getText().toString());
        }
        
        String otpString = otp.toString();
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
        Preferences.save(DeviceRegistrationActivity.this, Preferences.KEY_FCM_TOKEN, gcmToken);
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