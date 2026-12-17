
package com.cyvanta.security;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cyvanta.security.R;

public class PrivacyAnalyzerActivity extends AppCompatActivity {

    CheckBox cbPublicWifi, cbAppPermissions;
    CheckBox cbPasswordReuse, cbOtpSharing, cbTwoFactor;

    Button btnAnalyzePrivacy, btnResetPrivacy;
    TextView tvPrivacyResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_privacy_analyzer);

        cbPublicWifi = findViewById(R.id.cbPublicWifi);
        cbAppPermissions = findViewById(R.id.cbAppPermissions);
        cbPasswordReuse = findViewById(R.id.cbPasswordReuse);
        cbOtpSharing = findViewById(R.id.cbOtpSharing);
        cbTwoFactor = findViewById(R.id.cbTwoFactor);

        btnAnalyzePrivacy = findViewById(R.id.btnAnalyzePrivacy);
        btnResetPrivacy = findViewById(R.id.btnResetPrivacy);
        tvPrivacyResult = findViewById(R.id.tvPrivacyResult);

        btnAnalyzePrivacy.setOnClickListener(v -> analyzePrivacy());

        btnResetPrivacy.setOnClickListener(v -> resetAnalysis());
    }

    private void analyzePrivacy() {

        int score = 0;
        StringBuilder risks = new StringBuilder();
        StringBuilder recommendations = new StringBuilder();

        if (cbPublicWifi.isChecked()) {
            score += 20;
            risks.append("\n- Unprotected public Wi-Fi usage");
            recommendations.append("\n- Avoid sensitive activities on public Wi-Fi.");
        }

        if (cbAppPermissions.isChecked()) {
            score += 20;
            risks.append("\n- Unnecessary application permissions");
            recommendations.append("\n- Review app permissions regularly.");
        }

        if (cbPasswordReuse.isChecked()) {
            score += 20;
            risks.append("\n- Reusing passwords");
            recommendations.append("\n- Use unique passwords for different accounts.");
        }

        if (cbOtpSharing.isChecked()) {
            score += 25;
            risks.append("\n- Sharing verification codes");
            recommendations.append("\n- Never share OTPs with anyone.");
        }

        if (cbTwoFactor.isChecked()) {
            score += 15;
            risks.append("\n- Two-factor authentication is disabled");
            recommendations.append("\n- Enable two-factor authentication.");
        }

        String riskLevel;

        if (score >= 60) {
            riskLevel = "HIGH RISK";
        } else if (score >= 30) {
            riskLevel = "MEDIUM RISK";
        } else {
            riskLevel = "LOW RISK";
        }

        String result = "PRIVACY ANALYSIS REPORT\n\n"
                + "Privacy Risk Score: " + score + "/100\n"
                + "Risk Level: " + riskLevel + "\n\n";

        if (score == 0) {
            result += "No risky habits were selected.\n"
                    + "Continue following good privacy practices.";
        } else {
            result += "IDENTIFIED RISKS:\n"
                    + risks.toString()
                    + "\n\nRECOMMENDATIONS:\n"
                    + recommendations.toString();
        }

        result += "\n\nNote: This is a self-assessment, not a device security scan.";

        tvPrivacyResult.setText(result);
    }

    private void resetAnalysis() {

        cbPublicWifi.setChecked(false);
        cbAppPermissions.setChecked(false);
        cbPasswordReuse.setChecked(false);
        cbOtpSharing.setChecked(false);
        cbTwoFactor.setChecked(false);

        tvPrivacyResult.setText(
                "Your privacy analysis will appear here."
        );
    }
}
