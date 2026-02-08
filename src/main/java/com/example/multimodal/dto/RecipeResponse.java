package com.example.multimodal.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record RecipeResponse(
        String title,
        String description,

        @JsonProperty("prep_time")
        String prepTime,

        @JsonProperty("cook_time")
        String cookTime,

        String servings,

        List<String> ingredients,

        List<String> instructions,

        @JsonProperty("chef_tips")
        List<String> chefTips,

        @JsonProperty("cuisine_type")
        String cuisineType
) {}
