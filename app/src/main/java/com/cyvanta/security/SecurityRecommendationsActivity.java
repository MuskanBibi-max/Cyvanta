
package com.cyvanta.security;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cyvanta.security.R;

public class SecurityRecommendationsActivity extends AppCompatActivity {

    Button btnBackRecommendations;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_security_recommendations);

        btnBackRecommendations =
                findViewById(R.id.btnBackRecommendations);

        btnBackRecommendations.setOnClickListener(v -> {
            finish();
        });
    }
}
