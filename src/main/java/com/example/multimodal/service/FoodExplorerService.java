package com.example.multimodal.service;

import com.example.multimodal.dto.FoodExplorerResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;

@Service
public class FoodExplorerService {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    // Direct path to the Remotion public folder
    // We assume the remotion folder is in the project root
    private final String REMOTION_PUBLIC_DIR = "remotion/public";

    private final org.springframework.ai.openai.OpenAiAudioSpeechModel speechModel;

    public FoodExplorerService(ChatClient.Builder chatClientBuilder, ObjectMapper objectMapper,
            org.springframework.ai.openai.OpenAiAudioSpeechModel speechModel) {
        this.chatClient = chatClientBuilder.build();
        this.objectMapper = objectMapper;
        this.speechModel = speechModel;
    }

    public FoodExplorerResponse generateStory(MultipartFile imageFile, String childName) {
        try {
            // 1. Analyze Image & Generate Story with AI
            String jsonResponse = callAiForStory(imageFile.getResource(), childName);
            FoodExplorerResponse response = parseJsonResponse(jsonResponse);

            // 2. Generate Audio Narration (TTS)
            byte[] audioBytes = speechModel.call(response.story());

            // 3. Remotion Bridge: Write data and audio to files
            writeToRemotionBridge(response, imageFile, audioBytes);

            return response;

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate food explorer story", e);
        }
    }

    private String callAiForStory(Resource imageResource, String childName) {
        String name = (childName == null || childName.isBlank()) ? "the brave explorer" : childName;

        String prompt = """
                You are a magical storyteller for children.

                IMAGE: A photo of food.
                CHILD'S NAME: %s

                TASK:
                1. Identify the main food item.
                2. Create a short, enchanting fairy tale (3-4 sentences maximum).
                   - Start with "In the magical land of..." or similar.
                   - The food is a magical artifact (e.g., "The Golden Carrot of Vision").
                   - The child (%s) is the hero who finds it.
                   - Make it sound exciting and colorful!
                3. Provide a fun nutrition fact.

                OUTPUT JSON FORMAT:
                {
                  "foodName": "Identified Food",
                  "story": "The fairy tale...",
                  "funFact": "Did you know? ..."
                }

                Return ONLY valid JSON.
                """.formatted(name, name);

        return chatClient.prompt()
                .user(userSpec -> {
                    userSpec.text(prompt);
                    try {
                        userSpec.media(
                                MimeTypeUtils.parseMimeType(imageResource.getURL().openConnection().getContentType()),
                                imageResource);
                    } catch (Exception e) {
                        // Fallback if content type cannot be determined
                        userSpec.media(MimeTypeUtils.IMAGE_JPEG, imageResource);
                    }
                })
                .call()
                .content();
    }

    private FoodExplorerResponse parseJsonResponse(String jsonResponse) {
        try {
            String cleanJson = jsonResponse.trim()
                    .replaceAll("^```json\\s*", "")
                    .replaceAll("^```\\s*", "")
                    .replaceAll("\\s*```$", "");
            return objectMapper.readValue(cleanJson, FoodExplorerResponse.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Story JSON", e);
        }
    }

    private void writeToRemotionBridge(FoodExplorerResponse response, MultipartFile imageFile, byte[] audioBytes) {
        try {
            // Ensure directory exists
            Path publicDir = Paths.get(REMOTION_PUBLIC_DIR);
            if (!Files.exists(publicDir)) {
                Files.createDirectories(publicDir);
            }

            // 1. Write the Story JSON (remotion/public/story.json)
            // We wrap it in a structure that Remotion can easily read
            Map<String, String> videoData = Map.of(
                    "title", "The Legend of " + response.foodName(),
                    "story", response.story(),
                    "funFact", response.funFact());

            Path jsonPath = publicDir.resolve("story.json");
            objectMapper.writeValue(jsonPath.toFile(), videoData);

            // 2. Write the Image (remotion/public/input-image.jpg)
            // We force it to jpg or logic to handle extension, for simplicity we trust it's
            // displayable
            Path imagePath = publicDir.resolve("input-image.jpg");
            Files.copy(imageFile.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);

            // 3. Write the Audio
            if (audioBytes != null) {
                Path audioPath = publicDir.resolve("story-audio.mp3");
                Files.write(audioPath, audioBytes);
                System.out.println("Audio written to: " + audioPath);
            }

            System.out.println("Remotion Bridge Updated: " + jsonPath.toAbsolutePath());

        } catch (IOException e) {
            // We log but don't fail the request if video generation setup isn't ready
            System.err.println(
                    "Warning: Failed to write to Remotion bridge. " + e.getMessage());
        }
    }
}
