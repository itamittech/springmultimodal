package com.example.multimodal.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record ChokingHazardResponse(
        // Overall safety assessment
        @JsonProperty("safety_level")
        String safetyLevel, // "safe", "caution", "unsafe"

        @JsonProperty("overall_assessment")
        String overallAssessment,

        // Identified foods
        @JsonProperty("identified_foods")
        List<FoodItem> identifiedFoods,

        // Hazards detected
        @JsonProperty("choking_hazards")
        List<ChokingHazard> chokingHazards,

        // Safe items
        @JsonProperty("safe_items")
        List<String> safeItems,

        // Action items
        @JsonProperty("required_actions")
        List<String> requiredActions,

        @JsonProperty("preparation_tips")
        List<String> preparationTips,

        // Age-specific guidance
        @JsonProperty("age_appropriate_feedback")
        String ageAppropriateFeedback,

        @JsonProperty("supervision_level")
        String supervisionLevel,

        // Audio output (optional - only populated if includeAudio=true)
        @JsonProperty("audio_base64")
        String audioBase64,

        @JsonProperty("audio_content_type")
        String audioContentType
) {
    public record FoodItem(
            String name,
            @JsonProperty("safety_status")
            String safetyStatus,
            String reason
    ) {}

    public record ChokingHazard(
            @JsonProperty("food_item")
            String foodItem,

            @JsonProperty("hazard_type")
            String hazardType, // "size", "shape", "texture", "hardness"

            @JsonProperty("risk_level")
            String riskLevel, // "high", "medium", "low"

            String description,

            @JsonProperty("how_to_fix")
            String howToFix
    ) {}
}
