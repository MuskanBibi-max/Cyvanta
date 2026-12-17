
package com.cyvanta.security;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cyvanta.security.R;

public class ProfileActivity extends AppCompatActivity {

    TextView tvProfileName, tvProfileEmail;
    Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        btnLogout = findViewById(R.id.btnLogout);

        SharedPreferences prefs =
                getSharedPreferences("CyvantaUsers", MODE_PRIVATE);

        tvProfileName.setText(
                prefs.getString("name", "User Name"));

        tvProfileEmail.setText(
                prefs.getString("email", "user@email.com"));

        btnLogout.setOnClickListener(v -> {

            prefs.edit().putBoolean("isLoggedIn", false).apply();

            Intent intent = new Intent(
                    ProfileActivity.this, LoginActivity.class);

            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
            finish();
        });
    }
}
