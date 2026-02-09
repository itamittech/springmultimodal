package com.example.multimodal.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record PortionAnalysisResponse(
        // Meal identification
        @JsonProperty("meal_description")
        String mealDescription,

        @JsonProperty("identified_foods")
        List<String> identifiedFoods,

        // Portion analysis
        @JsonProperty("estimated_portion")
        String estimatedPortion,

        @JsonProperty("recommended_portion")
        String recommendedPortion,

        @JsonProperty("portion_assessment")
        String portionAssessment, // "perfect", "too_much", "too_little"

        @JsonProperty("portion_feedback")
        String portionFeedback,

        // Nutritional balance
        @JsonProperty("nutrition_balance")
        String nutritionBalance,

        @JsonProperty("nutrition_feedback")
        String nutritionFeedback,

        // Age-specific guidance
        @JsonProperty("age_appropriateness")
        String ageAppropriateness,

        @JsonProperty("texture_check")
        String textureCheck,

        // Suggestions
        List<String> suggestions,

        @JsonProperty("parent_tips")
        List<String> parentTips,

        // Audio output (optional - only populated if includeAudio=true)
        @JsonProperty("audio_base64")
        String audioBase64,

        @JsonProperty("audio_content_type")
        String audioContentType
) {}
