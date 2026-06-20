package com.shinchan.vediq;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    // Delay constant (3 seconds) - Isse change karna aasaan rehta hai
    private static final int SPLASH_TIME_OUT = 3000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        // Splash Screen Logic
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Navigate to MainActivity
            Intent intent = new Intent(WelcomeActivity.this, MainActivity.class);
            startActivity(intent);

            // Finish current activity so user can't go back to splash
            finish();
        }, SPLASH_TIME_OUT);
    }
}