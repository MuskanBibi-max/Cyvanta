
package com.cyvanta.security;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cyvanta.security.R;

import java.util.ArrayList;
import java.util.Locale;

public class StatisticsActivity extends AppCompatActivity {

    private TextView tvTotalScans, tvSafeScans;
    private TextView tvSuspiciousScans, tvHighRiskScans;

    private Button btnRefreshStats, btnBackStats;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        tvTotalScans = findViewById(R.id.tvTotalScans);
        tvSafeScans = findViewById(R.id.tvSafeScans);
        tvSuspiciousScans = findViewById(R.id.tvSuspiciousScans);
        tvHighRiskScans = findViewById(R.id.tvHighRiskScans);

        btnRefreshStats = findViewById(R.id.btnRefreshStats);
        btnBackStats = findViewById(R.id.btnBackStats);

        btnRefreshStats.setOnClickListener(v -> loadStatistics());
        btnBackStats.setOnClickListener(v -> finish());

        loadStatistics();
    }

    private void loadStatistics() {

        ArrayList<String> history = ScanHistoryManager.getHistory(this);

        int total = history.size();
        int safe = 0;
        int suspicious = 0;
        int highRisk = 0;

        for (String record : history) {

            String lowerRecord = record.toLowerCase(Locale.ROOT);

            if (lowerRecord.contains("risk: safe")) {
                safe++;
            } else if (lowerRecord.contains("risk: high") ||
                    lowerRecord.contains("risk: critical")) {
                highRisk++;
            } else if (lowerRecord.contains("risk: suspicious") ||
                    lowerRecord.contains("risk: medium")) {
                suspicious++;
            }
        }

        tvTotalScans.setText("Total Scans: " + total);
        tvSafeScans.setText("Safe Scans: " + safe);
        tvSuspiciousScans.setText("Suspicious Scans: " + suspicious);
        tvHighRiskScans.setText("High Risk Scans: " + highRisk);
    }
}
