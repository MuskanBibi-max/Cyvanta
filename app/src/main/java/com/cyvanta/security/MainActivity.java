
package com.cyvanta.security;
import android.view.Menu;
import android.view.MenuItem;
import android.content.Intent;
import android.widget.Toast;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cyvanta.security.R;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.activity.result.contract.ActivityResultContracts;
public class MainActivity extends AppCompatActivity {

    LinearLayout cardUrl, cardMessage, cardQR;
    LinearLayout cardPrivacy, cardHistory, cardTips;
    LinearLayout cardCheckup, cardProfile;
    LinearLayout cardStatistics;
    private final androidx.activity.result.ActivityResultLauncher<String>
            notificationPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {
                        if (isGranted) {
                            NotificationHelper.createChannel(this);
                        }
                    }
            );
    @Override

    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.main_menu, menu);

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.menuHome) {

            Toast.makeText(this, "Home", Toast.LENGTH_SHORT).show();
            return true;

        } else if (id == R.id.menuStatistics) {

            startActivity(new Intent(this, StatisticsActivity.class));
            return true;

        } else if (id == R.id.menuHistory) {

            startActivity(new Intent(this, ScanHistoryActivity.class));
            return true;

        } else if (id == R.id.menuProfile) {

            startActivity(new Intent(this, ProfileActivity.class));
            return true;

        }else if (id == R.id.menuTabs) {

            startActivity(new Intent(this, TabsActivity.class));
            return true;
        }else if (id == R.id.menuDrawer) {

            startActivity(new Intent(this, DrawerActivity.class));
            return true;
        }
        else if (id == R.id.menuLogout) {

            getSharedPreferences("CyvantaUsers", MODE_PRIVATE)
                    .edit()
                    .putBoolean("isLoggedIn", false)
                    .apply();

            Intent intent = new Intent(this, LoginActivity.class);

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();

            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cardUrl = findViewById(R.id.cardUrl);
        cardMessage = findViewById(R.id.cardMessage);
        cardQR = findViewById(R.id.cardQR);
        cardPrivacy = findViewById(R.id.cardPrivacy);
        cardHistory = findViewById(R.id.cardHistory);
        cardTips = findViewById(R.id.cardTips);
        cardCheckup = findViewById(R.id.cardCheckup);
        cardProfile = findViewById(R.id.cardProfile);
        cardStatistics = findViewById(R.id.cardStatistics);

        cardStatistics.setOnClickListener(v ->
                startActivity(new Intent(this, StatisticsActivity.class)));
        cardUrl.setOnClickListener(v ->
                startActivity(new Intent(this, UrlScannerActivity.class)));

        cardMessage.setOnClickListener(v ->
                startActivity(new Intent(this, MessageAnalyzerActivity.class)));

        cardQR.setOnClickListener(v ->
                startActivity(new Intent(this, QrScannerActivity.class)));

        cardPrivacy.setOnClickListener(v ->
                startActivity(new Intent(this, PrivacyAnalyzerActivity.class)));

        cardHistory.setOnClickListener(v ->
                startActivity(new Intent(this, ScanHistoryActivity.class)));

        cardTips.setOnClickListener(v ->
                startActivity(new Intent(this, SecurityRecommendationsActivity.class)));

        NotificationHelper.createChannel(this);

        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {

            notificationPermissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
            );
        }
        cardCheckup.setOnClickListener(v ->
                startActivity(new Intent(this, CombinedCheckupActivity.class)));

        cardProfile.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
    }
}
