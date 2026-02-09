package com.example.multimodal.dto;

import java.util.List;
import java.util.Map;

public record GroceryAnalysisResponse(
        String productName,
        String safetyLevel, // "safe" | "caution" | "avoid"
        String overallVerdict, // "Safe for baby", "Contains high sugar", etc.
        Map<String, String> nutritionBreakdown, // Key-value pairs of nutritional findings
        List<String> allergenWarnings,
        String marketingAnalysis, // "Claim 'Natural' but contains HFCS"
        List<String> betterAlternatives // "Try plain yogurt instead"
) {
}
