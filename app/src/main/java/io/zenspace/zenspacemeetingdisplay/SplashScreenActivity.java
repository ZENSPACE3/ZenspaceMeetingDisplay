package io.zenspace.zenspacemeetingdisplay;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.progressindicator.CircularProgressIndicator;

public class SplashScreenActivity extends AppCompatActivity {

    private ImageView logo;
    private LinearLayout mainContent;
    private CircularProgressIndicator loadingIndicator;
    private View topDecoration;
    private View bottomDecoration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash_screen);
        
        // Initialize views
        logo = findViewById(R.id.logo);
        mainContent = findViewById(R.id.main_content);
        loadingIndicator = findViewById(R.id.loading_indicator);
        topDecoration = findViewById(R.id.top_decoration);
        bottomDecoration = findViewById(R.id.bottom_decoration);
        
        // Apply window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        // Start animations
        startSplashAnimations();
    }
    
    private void startSplashAnimations() {
        // Initially hide elements
        mainContent.setAlpha(0f);
        loadingIndicator.setVisibility(View.INVISIBLE);
        topDecoration.setAlpha(0f);
        bottomDecoration.setAlpha(0f);
        
        // Animate decorative elements
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            topDecoration.animate().alpha(0.1f).setDuration(1000).start();
            bottomDecoration.animate().alpha(0.08f).setDuration(1000).start();
        }, 200);
        
        // Animate main content
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            mainContent.animate().alpha(1f).setDuration(1200).start();
            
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
        }, 500);
        
        // Show loading indicator
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            loadingIndicator.setVisibility(View.VISIBLE);
            loadingIndicator.animate().alpha(1f).setDuration(800).start();
        }, 1500);
        
        // Navigate to main activity
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(SplashScreenActivity.this, DeviceRegistrationActivity.class);
            startActivity(intent);
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, 4000); // 4 seconds total
    }
}