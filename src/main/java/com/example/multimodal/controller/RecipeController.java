package com.example.multimodal.controller;

import com.example.multimodal.dto.RecipeResponse;
import com.example.multimodal.service.RecipeService;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/recipe")
@CrossOrigin(origins = "*") // Allow frontend to call this API
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @PostMapping("/create")
    public ResponseEntity<RecipeResponse> createRecipe(
            @RequestParam("image") List<MultipartFile> dishImages,
            @RequestParam("audio") MultipartFile audioRecording
    ) {
        List<Resource> imageResources = dishImages.stream()
                .map(MultipartFile::getResource)
                .collect(Collectors.toList());
        Resource audioResource = audioRecording.getResource();

        RecipeResponse recipe = recipeService.createRecipe(imageResources, audioResource);

        return ResponseEntity.ok(recipe);
    }
}
