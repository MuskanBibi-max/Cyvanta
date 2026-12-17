
package com.cyvanta.security;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cyvanta.security.R;

public class CombinedCheckupActivity extends AppCompatActivity {

    EditText etCheckupUrl, etCheckupMessage;
    CheckBox cbCheckupPublicWifi;
    CheckBox cbCheckupWeakPassword;
    CheckBox cbCheckupNoTwoFactor;
    Button btnStartCheckup;
    TextView tvCheckupResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_combined_checkup);

        etCheckupUrl = findViewById(R.id.etCheckupUrl);
        etCheckupMessage = findViewById(R.id.etCheckupMessage);

        cbCheckupPublicWifi = findViewById(R.id.cbCheckupPublicWifi);
        cbCheckupWeakPassword = findViewById(R.id.cbCheckupWeakPassword);
        cbCheckupNoTwoFactor = findViewById(R.id.cbCheckupNoTwoFactor);

        btnStartCheckup = findViewById(R.id.btnStartCheckup);
        tvCheckupResult = findViewById(R.id.tvCheckupResult);

        btnStartCheckup.setOnClickListener(v -> performCheckup());
    }

    private void performCheckup() {

        String url = etCheckupUrl.getText().toString().trim();
        String message = etCheckupMessage.getText().toString().trim();

        if (url.isEmpty() && message.isEmpty()
                && !cbCheckupPublicWifi.isChecked()
                && !cbCheckupWeakPassword.isChecked()
                && !cbCheckupNoTwoFactor.isChecked()) {

            Toast.makeText(this,
                    "Please enter information or select a privacy option.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int totalScore = 0;
        StringBuilder report = new StringBuilder();

        // 1. URL SECURITY CHECK

        if (!url.isEmpty()) {

            String targetUrl = url;

            if (!targetUrl.matches("(?i)^https?://.*")) {
                targetUrl = "https://" + targetUrl;
            }

            if (!Patterns.WEB_URL.matcher(targetUrl).matches()) {

                report.append("WEBSITE SECURITY\n")
                        .append("Invalid URL entered.\n\n");

                totalScore += 20;

            } else {

                UrlRiskAnalyzer.Result result =
                        UrlRiskAnalyzer.analyze(targetUrl);

                totalScore += result.score;

                report.append("WEBSITE SECURITY\n")
                        .append("Risk: ").append(result.level).append("\n")
                        .append("Score: ").append(result.score).append("/100\n")
                        .append(result.details).append("\n\n");

                ScanHistoryManager.saveScan(
                        this,
                        "Combined Checkup - URL",
                        targetUrl,
                        result.level,
                        String.valueOf(result.score)
                );
            }

        } else {
            report.append("WEBSITE SECURITY\nNot checked.\n\n");
        }

        // 2. MESSAGE SECURITY CHECK

        if (!message.isEmpty()) {

            int messageScore = 0;
            String lowerMessage = message.toLowerCase();

            String[] suspiciousWords = {
                    "urgent", "immediately", "verify your account",
                    "password", "otp", "won a prize",
                    "free gift", "click here", "bank account",
                    "limited time", "claim now"
            };

            StringBuilder messageDetails = new StringBuilder();

            for (String word : suspiciousWords) {
                if (lowerMessage.contains(word)) {
                    messageScore += 10;
                    messageDetails.append("Suspicious phrase: ")
                            .append(word).append("\n");
                }
            }

            if (lowerMessage.contains("http://")
                    || lowerMessage.contains("https://")
                    || lowerMessage.contains("www.")) {
                messageScore += 20;
                messageDetails.append("Web link detected.\n");
            }

            if (lowerMessage.contains("send money")
                    || lowerMessage.contains("transfer money")
                    || lowerMessage.contains("payment")) {
                messageScore += 20;
                messageDetails.append("Financial request detected.\n");
            }

            messageScore = Math.min(messageScore, 100);

            String messageRisk;

            if (messageScore >= 60) {
                messageRisk = "HIGH RISK";
            } else if (messageScore >= 30) {
                messageRisk = "MEDIUM RISK";
            } else {
                messageRisk = "LOW RISK";
            }

            totalScore += messageScore;

            report.append("MESSAGE SECURITY\n")
                    .append("Risk: ").append(messageRisk).append("\n")
                    .append("Score: ").append(messageScore).append("/100\n");

            if (messageDetails.length() == 0) {
                report.append("No listed suspicious phrases detected.\n");
            } else {
                report.append(messageDetails);
            }

            report.append("\n");

            ScanHistoryManager.saveScan(
                    this,
                    "Combined Checkup - Message",
                    message,
                    messageRisk,
                    String.valueOf(messageScore)
            );

        } else {
            report.append("MESSAGE SECURITY\nNot checked.\n\n");
        }

        // 3. PRIVACY SECURITY CHECK

        int privacyScore = 0;

        if (cbCheckupPublicWifi.isChecked()) {
            privacyScore += 20;
        }

        if (cbCheckupWeakPassword.isChecked()) {
            privacyScore += 20;
        }

        if (cbCheckupNoTwoFactor.isChecked()) {
            privacyScore += 20;
        }

        totalScore += privacyScore;

        String privacyRisk;

        if (privacyScore >= 40) {
            privacyRisk = "HIGH RISK";
        } else if (privacyScore >= 20) {
            privacyRisk = "MEDIUM RISK";
        } else {
            privacyRisk = "LOW RISK";
        }

        report.append("PRIVACY SECURITY\n")
                .append("Risk: ").append(privacyRisk).append("\n")
                .append("Score: ").append(privacyScore).append("/60\n\n");

        ScanHistoryManager.saveScan(
                this,
                "Combined Checkup - Privacy",
                "Privacy self-assessment",
                privacyRisk,
                String.valueOf(privacyScore)
        );

        // 4. OVERALL SECURITY REPORT

        int checkedSections = 0;

        if (!url.isEmpty()) checkedSections++;
        if (!message.isEmpty()) checkedSections++;
        if (true) checkedSections++;

        int maximumScore = 0;

        if (!url.isEmpty()) maximumScore += 100;
        if (!message.isEmpty()) maximumScore += 100;
        maximumScore += 60;

        int overallScore = maximumScore == 0 ? 0 :
                (int) Math.round(
                        (totalScore * 100.0) / maximumScore
                );

        String overallRisk;

        if (overallScore >= 60) {
            overallRisk = "HIGH RISK";
        } else if (overallScore >= 30) {
            overallRisk = "MEDIUM RISK";
        } else {
            overallRisk = "LOW RISK";
        }

        report.append("OVERALL SECURITY REPORT\n")
                .append("Risk Level: ").append(overallRisk).append("\n")
                .append("Overall Risk Score: ")
                .append(overallScore).append("/100\n\n");

        report.append("RECOMMENDATIONS\n");

        if (overallScore >= 60) {
            report.append("Take immediate steps to improve your security.\n");
        } else if (overallScore >= 30) {
            report.append("Review suspicious activities and improve protection.\n");
        } else {
            report.append("Continue following good cybersecurity practices.\n");
        }

        report.append("\nNote: This is a basic local security assessment, not a complete device or network scan.");

        tvCheckupResult.setText(report.toString());
        tvCheckupResult.setVisibility(TextView.VISIBLE);

        Toast.makeText(this,
                "Security checkup completed!",
                Toast.LENGTH_SHORT).show();
    }
}
