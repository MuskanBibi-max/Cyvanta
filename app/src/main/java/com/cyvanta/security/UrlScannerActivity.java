package com.cyvanta.security;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cyvanta.security.R;

public class UrlScannerActivity extends AppCompatActivity {

    private EditText etUrl;
    private TextView tvRiskLevel;
    private TextView tvRiskScore;
    private TextView tvDetails;
    private TextView tvRecommendation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_url_scanner);

        etUrl = findViewById(R.id.etUrl);
        Button btnScan = findViewById(R.id.btnScan);
        tvRiskLevel = findViewById(R.id.tvRiskLevel);
        tvRiskScore = findViewById(R.id.tvRiskScore);
        tvDetails = findViewById(R.id.tvDetails);
        tvRecommendation = findViewById(R.id.tvRecommendation);

        btnScan.setOnClickListener(v -> scanUrl());
    }

    private void scanUrl() {
        String inputUrl = etUrl.getText().toString().trim();

        if (inputUrl.isEmpty()) {
            etUrl.setError(getString(R.string.err_enter_url));
            return;
        }

        String targetUrl = inputUrl;
        if (!targetUrl.matches("(?i)^https?://.*")) {
            targetUrl = "https://" + targetUrl;
        }

        if (!Patterns.WEB_URL.matcher(targetUrl).matches()) {
            Toast.makeText(this,
                    R.string.err_invalid_url,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        UrlRiskAnalyzer.Result result = UrlRiskAnalyzer.analyze(targetUrl);

        tvRiskLevel.setText(getString(R.string.risk_level_format, result.level));
        tvRiskScore.setText(getString(R.string.risk_score_format, result.score));
        tvDetails.setText(result.details);
        tvRecommendation.setText(result.recommendation);
        ScanHistoryManager.saveScan(

                this,
                "URL Scan",
                targetUrl,
                result.level,
                String.valueOf(result.score)

        );
        if (result.level.equalsIgnoreCase("SUSPICIOUS") ||
                result.level.equalsIgnoreCase("HIGH") ||
                result.level.equalsIgnoreCase("CRITICAL")) {

            NotificationHelper.showAlert(
                    this,
                    "⚠️ Cyvanta Security Alert",
                    "A potentially dangerous URL was detected: " + targetUrl
            );
        }
    }
}
