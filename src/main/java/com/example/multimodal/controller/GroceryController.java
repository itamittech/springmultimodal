package com.example.multimodal.controller;

import com.example.multimodal.dto.GroceryAnalysisResponse;
import com.example.multimodal.service.GroceryService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/baby-safety")
public class GroceryController {

    private final GroceryService groceryService;

    public GroceryController(GroceryService groceryService) {
        this.groceryService = groceryService;
    }

    @PostMapping("/grocery-analysis")
    public GroceryAnalysisResponse analyzeGrocery(
            @RequestParam("image") MultipartFile image,
            @RequestParam(value = "language", defaultValue = "English") String language) throws IOException {

        Resource imageResource = new ByteArrayResource(image.getBytes()) {
            @Override
            public String getFilename() {
                return image.getOriginalFilename();
            }
        };

        return groceryService.analyzeGroceryLabel(imageResource, language);
    }
}
