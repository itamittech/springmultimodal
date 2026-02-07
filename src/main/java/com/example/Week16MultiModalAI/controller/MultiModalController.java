package com.example.Week16MultiModalAI.controller;

import com.example.Week16MultiModalAI.service.AudioService;
import com.example.Week16MultiModalAI.service.VisionService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class MultiModalController {

    private final VisionService visionService;
    private final AudioService audioService;

    public MultiModalController(VisionService visionService, AudioService audioService) {
        this.visionService = visionService;
        this.audioService = audioService;
    }

    @PostMapping("/vision/describe")
    public Map<String, String> describeImage(@RequestParam("file") MultipartFile file) {
        Resource imageResource = file.getResource();
        String description = visionService.describeImage(imageResource);
        return Map.of("description", description);
    }

    @PostMapping("/audio/summarize")
    public Map<String, String> summarizeAudio(@RequestParam("file") MultipartFile file) {
        Resource audioResource = file.getResource();
        String summary = audioService.transcribeAndSummarize(audioResource);
        return Map.of("summary", summary);
    }
}
