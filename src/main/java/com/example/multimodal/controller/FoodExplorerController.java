package com.example.multimodal.controller;

import com.example.multimodal.dto.FoodExplorerResponse;
import com.example.multimodal.service.FoodExplorerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/food-explorer")
public class FoodExplorerController {

    private final FoodExplorerService foodExplorerService;

    public FoodExplorerController(FoodExplorerService foodExplorerService) {
        this.foodExplorerService = foodExplorerService;
    }

    @PostMapping("/generate-story")
    public ResponseEntity<FoodExplorerResponse> generateStory(
            @RequestParam("image") MultipartFile image,
            @RequestParam(value = "childName", required = false) String childName) {

        FoodExplorerResponse response = foodExplorerService.generateStory(image, childName);
        return ResponseEntity.ok(response);
    }

    @GetMapping(value = "/audio", produces = "audio/mpeg")
    public ResponseEntity<org.springframework.core.io.Resource> getStoryAudio() {
        try {
            java.nio.file.Path audioPath = java.nio.file.Paths.get("remotion/public/story-audio.mp3");
            if (!java.nio.file.Files.exists(audioPath)) {
                return ResponseEntity.notFound().build();
            }
            org.springframework.core.io.Resource resource = new org.springframework.core.io.UrlResource(
                    audioPath.toUri());
            return ResponseEntity.ok(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
