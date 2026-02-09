package com.example.multimodal.service;

import com.example.multimodal.dto.GroceryAnalysisResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;

@Service
public class GroceryService {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    public GroceryService(ChatClient.Builder chatClientBuilder, ObjectMapper objectMapper) {
        this.chatClient = chatClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    public GroceryAnalysisResponse analyzeGroceryLabel(Resource image, String language) {
        String prompt = """
                You are a pediatric nutrition expert analyzing a grocery product label for a baby/toddler.

                Product Image: Provided
                Target Language: %s

                TASK:
                Analyze the image (ingredients list, nutrition facts, front package claims) and evaluate its safety and nutritional value for a baby (6-24 months).

                CHECK FOR:
                1. Hidden Sugars: Syrups, concentrates, cane sugar, fructose.
                2. Sodium: Is it too high for a baby? (>100mg per serving is often high).
                3. Allergens: Common ones (nuts, dairy, soy, wheat, eggs, fish).
                4. Additives: Artificial colors, preservatives, nitrates.
                5. Marketing vs Reality: Does the front say "Real Fruit" but ingredients list shows "Fruit Concentrate"?

                OUTPUT FORMAT (JSON):
                {
                  "productName": "Extracted product name or 'Unknown Product'",
                  "safetyLevel": "safe | caution | avoid",
                  "overallVerdict": "Brief summary verdict (e.g., 'High sugar content, not recommended')",
                  "nutritionBreakdown": {
                    "Sugar": "High/Low/None - details",
                    "Sodium": "High/Low/None - details",
                    "Protein": "Content details",
                    "Additives": "Any found?"
                  },
                  "allergenWarnings": ["List", "of", "allergens"],
                  "marketingAnalysis": "Analysis of marketing claims vs reality",
                  "betterAlternatives": ["List", "of", "healthier", "options"]
                }

                IMPORTANT:
                - Translate ONLY the VALUES of the JSON into %s. Do NOT translate safetyLevel keys (keep 'safe', 'caution', 'avoid').
                - Be strict about added sugars and sodium for babies.
                - Return ONLY valid JSON.
                """
                .formatted(language, language);

        String jsonResponse = chatClient.prompt()
                .user(userSpec -> {
                    userSpec.text(prompt);
                    userSpec.media(MimeTypeUtils.IMAGE_JPEG, image);
                })
                .call()
                .content();

        return parseJsonResponse(jsonResponse);
    }

    private GroceryAnalysisResponse parseJsonResponse(String jsonResponse) {
        try {
            String cleanJson = jsonResponse.trim()
                    .replaceAll("^```json\\s*", "")
                    .replaceAll("^```\\s*", "")
                    .replaceAll("\\s*```$", "");
            return objectMapper.readValue(cleanJson, GroceryAnalysisResponse.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to parse Grocery Analysis JSON", e);
        }
    }
}
