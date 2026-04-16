
package com.my105platform;

import java.util.Arrays;
import java.util.List;

public class SentimentAnalyzer {
    private static final List<String> HIGH_RISK_KEYWORDS = Arrays.asList(
        "התאבדות", "לפגוע בעצמי", "להרוג", "סכין", "מכות", "חבלות"
    );

    /**
     * Calculate binary priority 1/5 based on Hebrew high-risk keywords.
     * Any match = 5 (Emergency), else 1 (Standard).
     * UTF-8 safe, case-insensitive.
     */
    public static int calculatePriority(String description) {
        if (description == null || description.trim().isEmpty()) {
            return 1;
        }

        String lowerDesc = description.toLowerCase();
        for (String keyword : HIGH_RISK_KEYWORDS) {
            if (lowerDesc.contains(keyword.toLowerCase())) {
                return 5;
            }
        }
        return 1;
    }
}

