package com.example.multimodal.service;

import com.example.multimodal.dto.RecipeResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;

@Service
public class RecipeService {

    private final ChatClient chatClient;
    private final OpenAiAudioTranscriptionModel transcriptionModel;
    private final ObjectMapper objectMapper;

    public RecipeService(
            ChatClient.Builder chatClientBuilder,
            OpenAiAudioTranscriptionModel transcriptionModel,
            ObjectMapper objectMapper
    ) {
        this.chatClient = chatClientBuilder.build();
        this.transcriptionModel = transcriptionModel;
        this.objectMapper = objectMapper;
    }

    public RecipeResponse createRecipe(Resource dishImage, Resource audioRecording) {
        // Step 1: Analyze the dish image
        String visualAnalysis = analyzeDishImage(dishImage);

        // Step 2: Transcribe cooking instructions from audio
        String cookingInstructions = transcribeAudio(audioRecording);

        // Step 3: Combine both into structured recipe
        return generateStructuredRecipe(visualAnalysis, cookingInstructions);
    }

    private String analyzeDishImage(Resource dishImage) {
        String prompt = """
                Analyze this food photograph and provide:
                1. What dish this appears to be (name/title)
                2. Visual description of the dish (colors, plating, garnishes)
                3. Cuisine type (Italian, Asian, American, etc.)
                4. Estimated serving size visible

                Be specific and appetizing in your description.
                """;

        return chatClient.prompt()
                .user(userSpec -> userSpec
                        .text(prompt)
                        .media(MimeTypeUtils.IMAGE_JPEG, dishImage)
                )
                .call()
                .content();
    }

    private String transcribeAudio(Resource audioRecording) {
        AudioTranscriptionResponse response = transcriptionModel.call(new AudioTranscriptionPrompt(audioRecording));
        return response.getResult().getOutput();
    }

    private RecipeResponse generateStructuredRecipe(String visualAnalysis, String cookingInstructions) {
        String prompt = """
                You are a professional recipe formatter. Create a structured recipe using:

                VISUAL ANALYSIS:
                %s

                COOKING INSTRUCTIONS (from chef's voice):
                %s

                Generate a complete recipe in JSON format with these exact fields:
                {
                  "title": "Recipe name (concise, appetizing)",
                  "description": "2-3 sentence description combining visual appeal and taste",
                  "prep_time": "Estimated prep time (e.g., '15 minutes')",
                  "cook_time": "Estimated cooking time (e.g., '30 minutes')",
                  "servings": "Number of servings (e.g., '4 servings')",
                  "ingredients": ["List", "of", "ingredients", "with quantities"],
                  "instructions": ["Step 1", "Step 2", "Step 3", "..."],
                  "chef_tips": ["Optional tips or variations"],
                  "cuisine_type": "Cuisine category"
                }

                IMPORTANT:
                - Extract ingredients and quantities from the audio instructions
                - Number each instruction step clearly
                - If timing isn't mentioned, estimate based on the dish type
                - Include any tips or variations mentioned in the audio
                - Return ONLY valid JSON, no markdown formatting
                """.formatted(visualAnalysis, cookingInstructions);

        String jsonResponse = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        // Parse JSON response into RecipeResponse
        try {
            // Clean up potential markdown code blocks
            String cleanJson = jsonResponse.trim()
                    .replaceAll("^```json\\s*", "")
                    .replaceAll("^```\\s*", "")
                    .replaceAll("\\s*```$", "");

            return objectMapper.readValue(cleanJson, RecipeResponse.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to parse recipe JSON: " + e.getMessage() + "\nResponse: " + jsonResponse, e);
        }
    }
}
