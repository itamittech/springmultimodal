package com.example.multimodal.controller;

import com.example.multimodal.dto.BabyFoodRecipeResponse;
import com.example.multimodal.service.BabyFoodService;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/baby-food")
@CrossOrigin(origins = "*")
public class BabyFoodController {

    private final BabyFoodService babyFoodService;

    public BabyFoodController(BabyFoodService babyFoodService) {
        this.babyFoodService = babyFoodService;
    }

    @PostMapping("/suggest")
    public ResponseEntity<BabyFoodRecipeResponse> suggestRecipe(
            @RequestParam("ingredients") List<MultipartFile> ingredientImages,
            @RequestParam("audio") MultipartFile parentalInstructions
    ) {
        List<Resource> imageResources = ingredientImages.stream()
                .map(MultipartFile::getResource)
                .collect(Collectors.toList());
        Resource audioResource = parentalInstructions.getResource();

        BabyFoodRecipeResponse recipe = babyFoodService.suggestRecipe(imageResources, audioResource);

        return ResponseEntity.ok(recipe);
    }

    @PostMapping("/suggest-recipes")
    public ResponseEntity<List<BabyFoodRecipeResponse>> suggestUniqueRecipes(
            @RequestParam("ingredients") List<MultipartFile> ingredientImages
    ) {
        List<Resource> imageResources = ingredientImages.stream()
                .map(MultipartFile::getResource)
                .collect(Collectors.toList());

        List<BabyFoodRecipeResponse> recipeSuggestions = babyFoodService.suggestUniqueRecipes(imageResources);

        return ResponseEntity.ok(recipeSuggestions);
    }
}
