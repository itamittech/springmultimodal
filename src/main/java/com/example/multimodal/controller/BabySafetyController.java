package com.example.multimodal.controller;

import com.example.multimodal.dto.ChokingHazardResponse;
import com.example.multimodal.dto.PortionAnalysisResponse;
import com.example.multimodal.dto.SafetyCoachResponse;
import com.example.multimodal.service.BabySafetyService;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/baby-safety")
@CrossOrigin(origins = "*")
public class BabySafetyController {

    private final BabySafetyService babySafetyService;

    public BabySafetyController(BabySafetyService babySafetyService) {
        this.babySafetyService = babySafetyService;
    }

    /**
     * Analyze meal portion from photo
     * POST /api/baby-safety/analyze-portion
     *
     * @param mealImage Photo of the prepared meal
     * @param babyAgeMonths Baby's age in months
     * @param language Response language (e.g., "English", "Hindi") - default: English
     * @param includeAudio Optional: include spoken audio response (default: false)
     * @return Portion analysis with feedback and suggestions
     */
    @PostMapping("/analyze-portion")
    public ResponseEntity<PortionAnalysisResponse> analyzePortion(
            @RequestParam("meal") MultipartFile mealImage,
            @RequestParam("age") int babyAgeMonths,
            @RequestParam(value = "language", defaultValue = "English") String language,
            @RequestParam(value = "includeAudio", defaultValue = "false") boolean includeAudio
    ) {
        Resource imageResource = mealImage.getResource();
        PortionAnalysisResponse analysis = babySafetyService.analyzeMealPortion(imageResource, babyAgeMonths, language, includeAudio);
        return ResponseEntity.ok(analysis);
    }

    /**
     * Detect choking hazards from photo of food
     * POST /api/baby-safety/check-choking-hazards
     *
     * @param foodImage Photo of the food on baby's plate
     * @param babyAgeMonths Baby's age in months
     * @param language Response language (e.g., "English", "Hindi") - default: English
     * @param includeAudio Optional: include spoken audio response (default: false)
     * @return Choking hazard analysis with safety warnings and fixes
     */
    @PostMapping("/check-choking-hazards")
    public ResponseEntity<ChokingHazardResponse> checkChokingHazards(
            @RequestParam("food") MultipartFile foodImage,
            @RequestParam("age") int babyAgeMonths,
            @RequestParam(value = "language", defaultValue = "English") String language,
            @RequestParam(value = "includeAudio", defaultValue = "false") boolean includeAudio
    ) {
        Resource imageResource = foodImage.getResource();
        ChokingHazardResponse analysis = babySafetyService.detectChokingHazards(imageResource, babyAgeMonths, language, includeAudio);
        return ResponseEntity.ok(analysis);
    }

    /**
     * Answer safety questions (text-based)
     * POST /api/baby-safety/ask-safety-question
     *
     * @param question The safety question
     * @param babyAgeMonths Optional baby's age in months
     * @param language Response language (e.g., "English", "Hindi") - default: English
     * @param includeAudio Optional: include spoken audio response (default: false)
     * @return Educational answer with safety guidance
     */
    @PostMapping("/ask-safety-question")
    public ResponseEntity<SafetyCoachResponse> askSafetyQuestion(
            @RequestParam("question") String question,
            @RequestParam(value = "age", required = false) Integer babyAgeMonths,
            @RequestParam(value = "language", defaultValue = "English") String language,
            @RequestParam(value = "includeAudio", defaultValue = "false") boolean includeAudio
    ) {
        SafetyCoachResponse response = babySafetyService.answerSafetyQuestion(question, babyAgeMonths, language, includeAudio);
        return ResponseEntity.ok(response);
    }

    /**
     * Answer safety questions via voice
     * POST /api/baby-safety/ask-safety-question-voice
     *
     * @param audioRecording Voice recording of the question
     * @param babyAgeMonths Optional baby's age in months
     * @param language Response language (e.g., "English", "Hindi") - default: English
     * @param includeAudio Optional: include spoken audio response (default: false)
     * @return Educational answer with safety guidance
     */
    @PostMapping("/ask-safety-question-voice")
    public ResponseEntity<SafetyCoachResponse> askSafetyQuestionVoice(
            @RequestParam("audio") MultipartFile audioRecording,
            @RequestParam(value = "age", required = false) Integer babyAgeMonths,
            @RequestParam(value = "language", defaultValue = "English") String language,
            @RequestParam(value = "includeAudio", defaultValue = "false") boolean includeAudio
    ) {
        Resource audioResource = audioRecording.getResource();
        SafetyCoachResponse response = babySafetyService.answerSafetyQuestionVoice(audioResource, babyAgeMonths, language, includeAudio);
        return ResponseEntity.ok(response);
    }
}
