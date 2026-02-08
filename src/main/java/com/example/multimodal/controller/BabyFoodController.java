package com.example.multimodal.controller;

import com.example.multimodal.dto.BabyFoodRecipeResponse;
import com.example.multimodal.service.BabyFoodService;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
            @RequestParam("ingredients") MultipartFile ingredientImage,
            @RequestParam("audio") MultipartFile parentalInstructions
    ) {
        Resource imageResource = ingredientImage.getResource();
        Resource audioResource = parentalInstructions.getResource();

        BabyFoodRecipeResponse recipe = babyFoodService.suggestRecipe(imageResource, audioResource);

        return ResponseEntity.ok(recipe);
    }
}
