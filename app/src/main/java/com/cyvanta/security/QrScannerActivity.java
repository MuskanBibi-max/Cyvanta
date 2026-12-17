
package com.cyvanta.security;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cyvanta.security.R;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

public class QrScannerActivity extends AppCompatActivity {

    private Button btnStartScan;
    private TextView tvQrResult, tvQrRisk;

    private final ActivityResultLauncher<ScanOptions> qrLauncher =
            registerForActivityResult(new ScanContract(), result -> {

                if (result.getContents() == null) {
                    Toast.makeText(
                            this,
                            "Scanning cancelled",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                String qrContent = result.getContents();

                tvQrResult.setText(qrContent);

                String risk;
                int score;

                // Check whether QR contains a URL
                if (qrContent.matches("(?i)^https?://.*")) {

                    UrlRiskAnalyzer.Result analysis =
                            UrlRiskAnalyzer.analyze(qrContent);

                    risk = analysis.level;
                    score = analysis.score;

                    tvQrRisk.setText(
                            "Risk Level: " + risk +
                                    "\nRisk Score: " + score + "/100" +
                                    "\nDetails:\n" + analysis.details +
                                    "\nRecommendation:\n" + analysis.recommendation
                    );

                } else {

                    risk = "UNASSESSED";
                    score = 0;

                    tvQrRisk.setText(
                            "This QR code does not contain a web URL. " +
                                    "Check its contents carefully."
                    );
                }

                // Save QR scan in Scan History
                ScanHistoryManager.saveScan(
                        this,
                        "QR Code Scan",
                        qrContent,
                        risk,
                        String.valueOf(score)
                );
                if (risk.equalsIgnoreCase("SUSPICIOUS") ||
                        risk.equalsIgnoreCase("HIGH") ||
                        risk.equalsIgnoreCase("CRITICAL")) {

                    NotificationHelper.showAlert(
                            this,
                            "⚠️ QR Security Alert",
                            "A potentially dangerous URL was found in the QR code."
                    );
                }
                Toast.makeText(
                        this,
                        "QR scan saved in history",
                        Toast.LENGTH_SHORT
                ).show();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_scanner);

        btnStartScan = findViewById(R.id.btnStartScan);
        tvQrResult = findViewById(R.id.tvQrResult);
        tvQrRisk = findViewById(R.id.tvQrRisk);

        btnStartScan.setOnClickListener(v -> startQrScan());
    }

    private void startQrScan() {

        ScanOptions options = new ScanOptions();

        options.setPrompt("Scan a QR code");
        options.setBeepEnabled(true);
        options.setOrientationLocked(false);
        options.setDesiredBarcodeFormats(ScanOptions.QR_CODE);

        qrLauncher.launch(options);
    }
}
