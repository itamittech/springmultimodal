package com.example.multimodal.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record SafetyCoachResponse(
        // Question understanding
        String question,

        @JsonProperty("question_category")
        String questionCategory, // "allergens", "choking", "preparation", "nutrition", "timing", "general"

        // Answer
        @JsonProperty("short_answer")
        String shortAnswer, // "Yes, it's safe" or "No, not recommended"

        @JsonProperty("detailed_explanation")
        String detailedExplanation,

        // Safety assessment
        @JsonProperty("safety_level")
        String safetyLevel, // "safe", "caution", "unsafe"

        @JsonProperty("age_considerations")
        String ageConsiderations,

        // Educational content
        @JsonProperty("why_it_matters")
        String whyItMatters,

        @JsonProperty("scientific_basis")
        String scientificBasis,

        // Practical guidance
        List<String> recommendations,

        @JsonProperty("warning_signs")
        List<String> warningSigns,

        @JsonProperty("safer_alternatives")
        List<String> saferAlternatives,

        // Resources
        @JsonProperty("related_topics")
        List<String> relatedTopics,

        @JsonProperty("when_to_consult_doctor")
        String whenToConsultDoctor,

        // Shareable summary for caregivers
        @JsonProperty("caregiver_summary")
        String caregiverSummary,

        // Audio output (optional - only populated if includeAudio=true)
        @JsonProperty("audio_base64")
        String audioBase64,

        @JsonProperty("audio_content_type")
        String audioContentType
) {}
