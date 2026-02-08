package com.example.multimodal.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record BabyFoodRecipeResponse(
        String title,
        String description,

        // Age and Development
        @JsonProperty("age_range")
        String ageRange,

        @JsonProperty("developmental_stage")
        String developmentalStage,

        // Texture and Serving
        String texture,

        @JsonProperty("portion_size")
        String portionSize,

        @JsonProperty("servings")
        String servings,

        // Nutrition
        @JsonProperty("key_nutrients")
        List<String> keyNutrients,

        @JsonProperty("nutritional_benefits")
        String nutritionalBenefits,

        // Safety
        List<String> allergens,

        @JsonProperty("allergen_guidance")
        String allergenGuidance,

        @JsonProperty("safety_warnings")
        List<String> safetyWarnings,

        // Preparation
        @JsonProperty("prep_time")
        String prepTime,

        @JsonProperty("cook_time")
        String cookTime,

        List<String> ingredients,

        List<String> instructions,

        // Storage
        @JsonProperty("storage_instructions")
        String storageInstructions,

        @JsonProperty("shelf_life")
        String shelfLife,

        // Parent Tips
        @JsonProperty("parent_tips")
        List<String> parentTips,

        // Flavor Profile
        @JsonProperty("flavor_profile")
        String flavorProfile
) {}
