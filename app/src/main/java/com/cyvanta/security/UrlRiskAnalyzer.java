package com.cyvanta.security;

import java.net.URI;
import java.util.Locale;

public class UrlRiskAnalyzer {

    public static class Result {
        public int score;
        public String level;
        public String details;
        public String recommendation;

        public Result(int score, String level,
                      String details, String recommendation) {
            this.score = score;
            this.level = level;
            this.details = details;
            this.recommendation = recommendation;
        }
    }

    public static Result analyze(String url) {

        int score = 0;
        StringBuilder details = new StringBuilder();

        String lowerUrl = url.toLowerCase(Locale.ROOT);

        // Check HTTPS
        if (lowerUrl.startsWith("http://")) {
            score += 15;
            details.append("• No HTTPS security detected\n");
        }

        // Check suspicious keywords
        String[] keywords = {
                "login", "verify", "password",
                "account", "banking", "update",
                "confirm", "secure"
        };

        for (String word : keywords) {
            if (lowerUrl.contains(word)) {
                score += 7;
                details.append("• Suspicious keyword found: ")
                        .append(word).append("\n");
            }
        }

        // Check URL shorteners
        String[] shorteners = {
                "bit.ly", "tinyurl.com",
                "t.co", "goo.gl", "is.gd"
        };

        for (String shortener : shorteners) {
            if (lowerUrl.contains(shortener)) {
                score += 25;
                details.append("• URL shortener detected\n");
                break;
            }
        }

        // Check @ symbol
        if (lowerUrl.contains("@")) {
            score += 25;
            details.append("• URL contains an @ symbol\n");
        }

        // Check URL length
        if (url.length() > 100) {
            score += 10;
            details.append("• Unusually long URL\n");
        }

        // Check IP address host
        try {
            URI uri = URI.create(url);
            String host = uri.getHost();

            if (host != null &&
                    host.matches("\\d{1,3}(\\.\\d{1,3}){3}")) {
                score += 25;
                details.append("• URL uses an IP address instead of a domain\n");
            }

            if (host != null && host.contains("xn--")) {
                score += 20;
                details.append("• Punycode domain detected\n");
            }

        } catch (Exception e) {
            details.append("• Could not fully inspect URL structure\n");
        }

        // Keep score within 0–100
        score = Math.min(score, 100);

        String level;
        String recommendation;

        if (score >= 60) {
            level = "HIGH";
            recommendation = "Avoid opening this URL. Verify its source first.";
        } else if (score >= 30) {
            level = "MEDIUM";
            recommendation = "Be careful. Check the website before proceeding.";
        } else {
            level = "LOW";
            recommendation = "No major warning signs detected. Still verify the website.";
        }

        if (details.length() == 0) {
            details.append("No listed warning signs were detected.");
        }

        return new Result(
                score,
                level,
                details.toString(),
                recommendation
        );
    }
}
