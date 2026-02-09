package com.example.multimodal.service;

import com.example.multimodal.dto.BabyFoodRecipeResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class BabyFoodService {

    private final ChatClient chatClient;
    private final OpenAiAudioTranscriptionModel transcriptionModel;
    private final ObjectMapper objectMapper;

    public BabyFoodService(
            ChatClient.Builder chatClientBuilder,
            OpenAiAudioTranscriptionModel transcriptionModel,
            ObjectMapper objectMapper
    ) {
        this.chatClient = chatClientBuilder.build();
        this.transcriptionModel = transcriptionModel;
        this.objectMapper = objectMapper;
    }

    public BabyFoodRecipeResponse suggestRecipe(List<Resource> ingredientImages, Resource parentalInstructions) {
        // Step 1: Identify ingredients from multiple images
        String identifiedIngredients = analyzeIngredients(ingredientImages);

        // Step 2: Transcribe parental instructions (age, allergies, preferences)
        String parentalContext = transcribeAudio(parentalInstructions);

        // Step 3: Generate age-appropriate baby food recipe
        return generateBabyFoodRecipe(identifiedIngredients, parentalContext);
    }

    public List<BabyFoodRecipeResponse> suggestUniqueRecipes(List<Resource> ingredientImages) {
        // Step 1: Identify ingredients from multiple images
        String identifiedIngredients = analyzeIngredients(ingredientImages);

        // Step 2: Generate multiple unique recipe suggestions
        return generateUniqueRecipeSuggestions(identifiedIngredients);
    }

    private String analyzeIngredients(List<Resource> ingredientImages) {
        String prompt = """
                Analyze all the images and identify all food ingredients visible across all images.
                For each ingredient, specify:
                1. Name of the ingredient
                2. Approximate quantity/amount visible
                3. Whether it's suitable for babies (yes/no and why)

                Be specific and thorough. If you see packaged items like cerelac,
                mention the type and any visible details.

                Combine all ingredients from all images into a comprehensive list.
                Format as a clear list.
                """;

        var promptBuilder = chatClient.prompt()
                .user(userSpec -> {
                    userSpec.text(prompt);
                    // Add all images to the prompt
                    for (Resource image : ingredientImages) {
                        userSpec.media(MimeTypeUtils.IMAGE_JPEG, image);
                    }
                });

        return promptBuilder
                .call()
                .content();
    }

    private String transcribeAudio(Resource audioRecording) {
        AudioTranscriptionResponse response = transcriptionModel.call(new AudioTranscriptionPrompt(audioRecording));
        return response.getResult().getOutput();
    }

    private BabyFoodRecipeResponse generateBabyFoodRecipe(String ingredients, String parentalContext) {
        String prompt = """
                You are a certified pediatric nutritionist specializing in baby food and infant nutrition.

                AVAILABLE INGREDIENTS:
                %s

                PARENTAL CONTEXT (baby's age, allergies, preferences, dietary needs):
                %s

                TASK: Create a safe, nutritious, age-appropriate baby food recipe using the available ingredients.

                CRITICAL SAFETY RULES:
                - NO honey for babies under 12 months (botulism risk)
                - NO whole nuts, popcorn, or hard foods for babies under 4 years (choking hazard)
                - NO cow's milk as main drink before 12 months
                - NO added salt or sugar for babies under 12 months
                - Texture MUST match the baby's age (puree for 6-7m, mashed for 8-9m, soft chunks for 10-12m)
                - Always warn about common allergens (eggs, dairy, soy, wheat, nuts, fish, shellfish)

                AGE-APPROPRIATE GUIDELINES:
                - 6-7 months: Smooth thin purees, single ingredients, 2-3 tablespoons per meal
                - 8-9 months: Thicker purees with soft lumps, combinations allowed, 3-4 tablespoons
                - 10-12 months: Mashed foods, soft finger foods, 4-6 tablespoons
                - 12+ months: Soft table foods, self-feeding encouraged, 1/4 to 1/2 cup

                NUTRITION PRIORITIES:
                - Iron (critical at 6+ months): lentils, meat, fortified cereals
                - Calcium: dairy (if age-appropriate), leafy greens
                - Protein: lentils, eggs (if introduced), meat, tofu
                - Vitamins A & C: sweet potato, carrots, fruits
                - Healthy fats: avocado, nut butters (smooth only), fish

                Generate a complete baby food recipe in JSON format with these exact fields:
                {
                  "title": "Recipe name (mention age range, e.g., 'Sweet Potato Avocado Mash (8+ months)')",
                  "description": "2-3 sentence description highlighting nutrition and appeal to baby",
                  "age_range": "Specific age range (e.g., '8-10 months')",
                  "developmental_stage": "Stage name (e.g., 'Transitioning to lumpy textures')",
                  "texture": "Exact texture description (e.g., 'Smooth mashed with tiny soft lumps')",
                  "portion_size": "Baby-appropriate serving size (e.g., '3-4 tablespoons per meal')",
                  "servings": "Number of baby servings this makes (e.g., '4-5 servings')",
                  "key_nutrients": ["List", "of", "main", "nutrients"],
                  "nutritional_benefits": "How these nutrients support baby's development",
                  "allergens": ["List any common allergens present, or 'None'"],
                  "allergen_guidance": "Specific advice about introducing allergens if present",
                  "safety_warnings": ["Any age-specific or preparation safety warnings"],
                  "prep_time": "Estimated prep time",
                  "cook_time": "Estimated cooking time",
                  "ingredients": ["Ingredient 1 with quantity", "Ingredient 2...", "..."],
                  "instructions": ["Step 1", "Step 2", "Step 3", "..."],
                  "storage_instructions": "How to store and freeze, including container types",
                  "shelf_life": "Refrigerator and freezer duration (e.g., 'Fridge: 3 days, Freezer: 3 months')",
                  "parent_tips": ["Practical tip 1", "Feeding tip 2", "Variation idea 3", "..."],
                  "flavor_profile": "Taste description to help parent know what to expect"
                }

                IMPORTANT:
                - Only use ingredients that are available in the ingredient list
                - If ingredients are not age-appropriate, suggest alternatives or warn parent
                - If baby's age is not mentioned, assume 8 months and note this assumption
                - Include specific preparation methods to ensure safety (remove seeds, cook until very soft, etc.)
                - Return ONLY valid JSON, no markdown formatting
                """.formatted(ingredients, parentalContext);

        String jsonResponse = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        // Parse JSON response into BabyFoodRecipeResponse
        try {
            // Clean up potential markdown code blocks
            String cleanJson = jsonResponse.trim()
                    .replaceAll("^```json\\s*", "")
                    .replaceAll("^```\\s*", "")
                    .replaceAll("\\s*```$", "");

            return objectMapper.readValue(cleanJson, BabyFoodRecipeResponse.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to parse baby food recipe JSON: " + e.getMessage() + "\nResponse: " + jsonResponse, e);
        }
    }

    private List<BabyFoodRecipeResponse> generateUniqueRecipeSuggestions(String ingredients) {
        String prompt = """
                You are a certified pediatric nutritionist specializing in baby food and infant nutrition.

                AVAILABLE INGREDIENTS:
                %s

                TASK: Create 3-5 unique, creative baby food recipe ideas using the available ingredients.
                Think outside the box and suggest different combinations, cooking methods, and age ranges.

                CRITICAL SAFETY RULES:
                - NO honey for babies under 12 months (botulism risk)
                - NO whole nuts, popcorn, or hard foods for babies under 4 years (choking hazard)
                - NO cow's milk as main drink before 12 months
                - NO added salt or sugar for babies under 12 months
                - Texture MUST match the baby's age (puree for 6-7m, mashed for 8-9m, soft chunks for 10-12m)
                - Always warn about common allergens (eggs, dairy, soy, wheat, nuts, fish, shellfish)

                AGE-APPROPRIATE GUIDELINES:
                - 6-7 months: Smooth thin purees, single ingredients, 2-3 tablespoons per meal
                - 8-9 months: Thicker purees with soft lumps, combinations allowed, 3-4 tablespoons
                - 10-12 months: Mashed foods, soft finger foods, 4-6 tablespoons
                - 12+ months: Soft table foods, self-feeding encouraged, 1/4 to 1/2 cup

                NUTRITION PRIORITIES:
                - Iron (critical at 6+ months): lentils, meat, fortified cereals
                - Calcium: dairy (if age-appropriate), leafy greens
                - Protein: lentils, eggs (if introduced), meat, tofu
                - Vitamins A & C: sweet potato, carrots, fruits
                - Healthy fats: avocado, nut butters (smooth only), fish

                Generate 3-5 unique recipe suggestions in a JSON array format. Each recipe should have these exact fields:
                {
                  "title": "Recipe name (mention age range, e.g., 'Sweet Potato Avocado Mash (8+ months)')",
                  "description": "2-3 sentence description highlighting nutrition and appeal to baby",
                  "age_range": "Specific age range (e.g., '8-10 months')",
                  "developmental_stage": "Stage name (e.g., 'Transitioning to lumpy textures')",
                  "texture": "Exact texture description (e.g., 'Smooth mashed with tiny soft lumps')",
                  "portion_size": "Baby-appropriate serving size (e.g., '3-4 tablespoons per meal')",
                  "servings": "Number of baby servings this makes (e.g., '4-5 servings')",
                  "key_nutrients": ["List", "of", "main", "nutrients"],
                  "nutritional_benefits": "How these nutrients support baby's development",
                  "allergens": ["List any common allergens present, or 'None'"],
                  "allergen_guidance": "Specific advice about introducing allergens if present",
                  "safety_warnings": ["Any age-specific or preparation safety warnings"],
                  "prep_time": "Estimated prep time",
                  "cook_time": "Estimated cooking time",
                  "ingredients": ["Ingredient 1 with quantity", "Ingredient 2...", "..."],
                  "instructions": ["Step 1", "Step 2", "Step 3", "..."],
                  "storage_instructions": "How to store and freeze, including container types",
                  "shelf_life": "Refrigerator and freezer duration (e.g., 'Fridge: 3 days, Freezer: 3 months')",
                  "parent_tips": ["Practical tip 1", "Feeding tip 2", "Variation idea 3", "..."],
                  "flavor_profile": "Taste description to help parent know what to expect"
                }

                IMPORTANT:
                - Only use ingredients that are available in the ingredient list
                - Create diverse recipes with different cooking methods (puree, steam, bake, etc.)
                - Target different age ranges across the suggestions
                - Make each recipe unique and creative
                - Include specific preparation methods to ensure safety
                - Return ONLY a valid JSON array, no markdown formatting
                """.formatted(ingredients);

        String jsonResponse = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        try {
            // Clean up potential markdown code blocks
            String cleanJson = jsonResponse.trim()
                    .replaceAll("^```json\\s*", "")
                    .replaceAll("^```\\s*", "")
                    .replaceAll("\\s*```$", "");

            return objectMapper.readValue(cleanJson, new TypeReference<List<BabyFoodRecipeResponse>>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to parse baby food recipe suggestions JSON: " + e.getMessage() + "\nResponse: " + jsonResponse, e);
        }
    }
}
