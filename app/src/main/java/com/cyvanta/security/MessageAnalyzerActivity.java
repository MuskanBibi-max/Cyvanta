
package com.cyvanta.security;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cyvanta.security.R;

public class MessageAnalyzerActivity extends AppCompatActivity {

    EditText etMessage;
    Button btnAnalyze;
    TextView tvMessageRisk, tvMessageScore;
    TextView tvMessageDetails, tvMessageAdvice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_message_analyzer);

        etMessage = findViewById(R.id.etMessage);
        btnAnalyze = findViewById(R.id.btnAnalyze);
        tvMessageRisk = findViewById(R.id.tvMessageRisk);
        tvMessageScore = findViewById(R.id.tvMessageScore);
        tvMessageDetails = findViewById(R.id.tvMessageDetails);
        tvMessageAdvice = findViewById(R.id.tvMessageAdvice);

        btnAnalyze.setOnClickListener(v -> analyzeMessage());
    }

    private void analyzeMessage() {

        String message = etMessage.getText().toString().trim();

        if (message.isEmpty()) {
            etMessage.setError("Please enter a message");
            return;
        }

        int score = 0;
        StringBuilder details = new StringBuilder();

        String lowerMessage = message.toLowerCase();

        String[] suspiciousWords = {
                "urgent", "immediately", "verify your account",
                "password", "otp", "won a prize",
                "free gift", "click here", "bank account",
                "limited time", "claim now"
        };

        for (String word : suspiciousWords) {
            if (lowerMessage.contains(word)) {
                score += 10;
                details.append("• Suspicious phrase found: ")
                        .append(word).append("\n");
            }
        }

        if (lowerMessage.contains("http://") ||
                lowerMessage.contains("https://") ||
                lowerMessage.contains("www.")) {
            score += 20;
            details.append("• Message contains a web link\n");
        }

        if (lowerMessage.contains("send money") ||
                lowerMessage.contains("transfer money") ||
                lowerMessage.contains("payment")) {
            score += 20;
            details.append("• Financial request detected\n");
        }

        score = Math.min(score, 100);

        String risk;
        String advice;

        if (score >= 60) {
            risk = "HIGH RISK";
            advice = "Do not click links or share personal information.";
        } else if (score >= 30) {
            risk = "MEDIUM RISK";
            advice = "Be careful. Verify the sender before responding.";
        } else {
            risk = "LOW RISK";
            advice = "No major warning signs detected. Stay cautious.";
        }

        if (details.length() == 0) {
            details.append("No listed suspicious phrases detected.");
        }

        tvMessageRisk.setText("Risk Level: " + risk);
        tvMessageScore.setText("Risk Score: " + score + "/100");
        tvMessageDetails.setText(details.toString());
        tvMessageAdvice.setText(advice);
        // Save message analysis in Scan History
        ScanHistoryManager.saveScan(
                this,
                "Message Analysis",
                message,
                risk,
                String.valueOf(score)
        );
        if (risk.equalsIgnoreCase("SUSPICIOUS") ||
                risk.equalsIgnoreCase("HIGH") ||
                risk.equalsIgnoreCase("CRITICAL")) {

            NotificationHelper.showAlert(
                    this,
                    "⚠️ Suspicious Message Detected",
                    "Cyvanta detected a potentially suspicious message."
            );
        }
    }
}
