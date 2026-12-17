
package com.cyvanta.security;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.cyvanta.security.R;
import com.google.android.material.navigation.NavigationView;

public class DrawerActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ImageButton btnDrawer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drawer);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        btnDrawer = findViewById(R.id.btnDrawer);

        btnDrawer.setOnClickListener(v ->
                drawerLayout.openDrawer(
                        android.view.Gravity.LEFT
                )
        );

        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();
            Intent intent = null;

            if (id == R.id.navHome) {
                intent = new Intent(this, MainActivity.class);

            } else if (id == R.id.navURL) {
                intent = new Intent(this, UrlScannerActivity.class);

            } else if (id == R.id.navMessage) {
                intent = new Intent(this, MessageAnalyzerActivity.class);

            } else if (id == R.id.navQR) {
                intent = new Intent(this, QrScannerActivity.class);

            } else if (id == R.id.navHistory) {
                intent = new Intent(this, ScanHistoryActivity.class);

            } else if (id == R.id.navStatistics) {
                intent = new Intent(this, StatisticsActivity.class);

            } else if (id == R.id.navProfile) {
                intent = new Intent(this, ProfileActivity.class);

            } else if (id == R.id.navLogout) {

                getSharedPreferences("CyvantaUsers", MODE_PRIVATE)
                        .edit()
                        .putBoolean("isLoggedIn", false)
                        .apply();

                intent = new Intent(this, LoginActivity.class);

                intent.setFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK |
                                Intent.FLAG_ACTIVITY_CLEAR_TASK
                );
            }

            drawerLayout.closeDrawers();

            if (intent != null) {
                startActivity(intent);

                if (id == R.id.navLogout) {
                    finish();
                }
            }

            return true;
        });
    }
}
