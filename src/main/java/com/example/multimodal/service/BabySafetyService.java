package com.example.multimodal.service;

import com.example.multimodal.dto.ChokingHazardResponse;
import com.example.multimodal.dto.PortionAnalysisResponse;
import com.example.multimodal.dto.SafetyCoachResponse;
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
public class BabySafetyService {

    private final ChatClient chatClient;
    private final OpenAiAudioTranscriptionModel transcriptionModel;
    private final ObjectMapper objectMapper;
    private final TextToSpeechSpringService textToSpeechService;

    public BabySafetyService(
            ChatClient.Builder chatClientBuilder,
            OpenAiAudioTranscriptionModel transcriptionModel,
            ObjectMapper objectMapper,
            TextToSpeechSpringService textToSpeechService
    ) {
        this.chatClient = chatClientBuilder.build();
        this.transcriptionModel = transcriptionModel;
        this.objectMapper = objectMapper;
        this.textToSpeechService = textToSpeechService;
    }

    /**
     * Analyze a photo of prepared baby meal to check if portion size is age-appropriate
     */
    public PortionAnalysisResponse analyzeMealPortion(Resource mealImage, int babyAgeMonths, String language, boolean includeAudio) {
        String prompt = """
                You are a certified pediatric nutritionist analyzing a baby's meal.

                BABY'S AGE: %d months
                RESPONSE LANGUAGE: %s

                TASK: Analyze the photo of this prepared baby meal and assess if the portion size is appropriate.

                CRITICAL: Provide your ENTIRE response in %s language. All text fields in the JSON must be in %s.

                AGE-APPROPRIATE PORTION GUIDELINES:
                - 6-7 months: 2-3 tablespoons per meal, 2-3 meals/day
                - 8-9 months: 3-4 tablespoons per meal, 2-3 meals/day + snacks
                - 10-12 months: 4-6 tablespoons (1/4 cup) per meal, 3 meals/day + snacks
                - 12-18 months: 1/4 to 1/2 cup per meal, 3 meals/day + 2 snacks
                - 18-24 months: 1/2 to 3/4 cup per meal, 3 meals/day + 2 snacks

                ANALYSIS CHECKLIST:
                1. Identify what foods are visible in the meal
                2. Estimate the portion size (in tablespoons or cups)
                3. Compare to age-appropriate recommendations
                4. Assess nutritional balance (protein, carbs, vegetables, healthy fats)
                5. Check texture appropriateness for age
                6. Provide feedback and suggestions

                NUTRITION BALANCE GUIDELINES:
                - Every meal should include: 1 protein source, 1 carb source, 1 fruit/vegetable
                - Healthy fats are important (avocado, nut butters, olive oil)
                - Variety is key - different colors mean different nutrients

                Generate a complete portion analysis in JSON format with these exact fields:
                {
                  "meal_description": "Brief description of what you see in the meal",
                  "identified_foods": ["Food 1", "Food 2", "..."],
                  "estimated_portion": "Your estimate (e.g., '4-5 tablespoons' or '1/3 cup')",
                  "recommended_portion": "Age-appropriate recommendation",
                  "portion_assessment": "perfect | too_much | too_little",
                  "portion_feedback": "Friendly, specific feedback about the portion size",
                  "nutrition_balance": "balanced | needs_protein | needs_vegetables | needs_variety",
                  "nutrition_feedback": "Feedback about nutritional balance of the meal",
                  "age_appropriateness": "Assessment of whether meal is suitable for age",
                  "texture_check": "Assessment of food texture for this age",
                  "suggestions": ["Suggestion 1", "Suggestion 2", "..."],
                  "parent_tips": ["Practical tip 1", "Tip 2", "..."]
                }

                IMPORTANT:
                - Be encouraging and supportive in your tone
                - If portion is close to ideal, praise the parent
                - If adjustments needed, explain why gently
                - Consider baby's individual needs may vary
                - Return ONLY valid JSON, no markdown formatting
                - Remember: ALL text in the JSON response MUST be in %s language
                """.formatted(babyAgeMonths, language, language, language, language);

        String jsonResponse = chatClient.prompt()
                .user(userSpec -> {
                    userSpec.text(prompt);
                    userSpec.media(MimeTypeUtils.IMAGE_JPEG, mealImage);
                })
                .call()
                .content();

        PortionAnalysisResponse response = parseJsonResponse(jsonResponse, PortionAnalysisResponse.class, "portion analysis");

        // Add audio if requested
        if (includeAudio) {
            return addAudioToPortionAnalysis(response);
        }

        return response;
    }

    /**
     * Analyze a photo of baby's food to detect choking hazards
     */
    public ChokingHazardResponse detectChokingHazards(Resource foodImage, int babyAgeMonths, String language, boolean includeAudio) {
        String prompt = """
                You are a pediatric safety expert specializing in choking hazard prevention.

                BABY'S AGE: %d months
                RESPONSE LANGUAGE: %s

                TASK: Analyze the photo of this baby's food and identify any choking hazards.

                CRITICAL: Provide your ENTIRE response in %s language. All text fields in the JSON must be in %s.

                CHOKING HAZARD RULES BY AGE:

                Under 12 months:
                - NO whole grapes, cherry tomatoes, berries (must be quartered)
                - NO hard raw vegetables (carrots, celery - must be cooked soft)
                - NO whole nuts or nut pieces
                - NO popcorn, chips, or hard crackers
                - NO hot dogs, sausages (unless finely chopped)
                - NO chunks larger than pea-size
                - Texture must be soft enough to mash with gentle pressure

                12-24 months:
                - Round foods must be quartered (grapes, cherry tomatoes, sausages)
                - Hard foods must be cut into very small pieces
                - NO whole nuts, hard candies, popcorn
                - NO sticky foods (peanut butter in large amounts, marshmallows)
                - Chunks should be no larger than 1/2 inch

                24-48 months:
                - Round foods should be halved or quartered
                - NO whole nuts (sliced almonds okay)
                - NO hard candies, popcorn
                - Still avoid very sticky or hard foods

                HIGH-RISK FOODS TO WATCH:
                - Round/cylindrical: grapes, hot dogs, sausages, cherry tomatoes
                - Hard: raw carrots, apples, whole nuts, hard candies
                - Sticky: large globs of peanut butter, marshmallows, caramels
                - Small/hard: popcorn, seeds, whole peas (under 8 months)

                SAFE PREPARATION METHODS:
                - Grapes: quartered lengthwise for under 4 years
                - Hot dogs: quartered lengthwise, then chopped
                - Cherry tomatoes: quartered
                - Carrots: cooked until very soft, or shredded raw
                - Apples: cooked soft or finely shredded
                - Meat: shredded or ground, not chunks

                Generate a complete choking hazard analysis in JSON format with these exact fields:
                {
                  "safety_level": "safe | caution | unsafe",
                  "overall_assessment": "Overall safety summary for parent",
                  "identified_foods": [
                    {
                      "name": "Food name",
                      "safety_status": "safe | caution | unsafe",
                      "reason": "Why it's safe or unsafe"
                    }
                  ],
                  "choking_hazards": [
                    {
                      "food_item": "Food name",
                      "hazard_type": "size | shape | texture | hardness",
                      "risk_level": "high | medium | low",
                      "description": "Description of the hazard",
                      "how_to_fix": "Specific instructions on how to make it safe"
                    }
                  ],
                  "safe_items": ["List of foods that are safe as-is"],
                  "required_actions": ["Action 1: Cut grapes into quarters", "Action 2: ...", "..."],
                  "preparation_tips": ["General tip 1", "Tip 2", "..."],
                  "age_appropriate_feedback": "Overall feedback for this age",
                  "supervision_level": "Level of supervision needed (e.g., 'Close supervision required', 'Standard supervision')"
                }

                IMPORTANT:
                - Be very thorough and err on the side of caution
                - If you can't see clearly, mention what you need to verify
                - Provide actionable, specific fixes (not just "cut smaller")
                - Use supportive, non-alarmist tone
                - Empty array for choking_hazards if everything is safe
                - Return ONLY valid JSON, no markdown formatting
                - Remember: ALL text in the JSON response MUST be in %s language
                """.formatted(babyAgeMonths, language, language, language, language);

        String jsonResponse = chatClient.prompt()
                .user(userSpec -> {
                    userSpec.text(prompt);
                    userSpec.media(MimeTypeUtils.IMAGE_JPEG, foodImage);
                })
                .call()
                .content();

        ChokingHazardResponse response = parseJsonResponse(jsonResponse, ChokingHazardResponse.class, "choking hazard analysis");

        // Add audio if requested
        if (includeAudio) {
            return addAudioToChokingHazard(response);
        }

        return response;
    }

    /**
     * Answer safety questions from grandparents or caregivers (text-based)
     */
    public SafetyCoachResponse answerSafetyQuestion(String question, Integer babyAgeMonths, String language, boolean includeAudio) {
        String ageContext = babyAgeMonths != null
            ? "Baby's age: " + babyAgeMonths + " months"
            : "Baby's age not specified";

        String prompt = """
                You are a warm, knowledgeable pediatric nutrition and safety expert helping grandparents and caregivers.

                %s
                RESPONSE LANGUAGE: %s

                QUESTION FROM CAREGIVER:
                "%s"

                TASK: Provide a gentle, educational answer that helps them understand baby food safety.

                CRITICAL: Provide your ENTIRE response in %s language. All text fields in the JSON must be in %s.

                CRITICAL SAFETY TOPICS:

                HONEY & BOTULISM:
                - NO honey before 12 months (risk of infant botulism)
                - This includes honey in baked goods, cereals, or mixed in milk

                CHOKING HAZARDS:
                - NO whole grapes, cherry tomatoes (must quarter)
                - NO whole nuts, popcorn, hard candies
                - NO hot dogs unless quartered and chopped
                - NO hard raw vegetables for babies

                COW'S MILK:
                - NO cow's milk as main drink before 12 months (can be used in cooking)
                - Breast milk or formula is primary before 12 months
                - After 12 months, whole milk is recommended (not low-fat)

                SALT & SUGAR:
                - NO added salt or sugar before 12 months
                - Baby's kidneys can't handle excess sodium
                - Early sugar exposure affects taste preferences

                COMMON OUTDATED PRACTICES:
                - NO cereal in bottles (choking risk, overfeeding)
                - NO starting solids before 4-6 months
                - NO fruit juice before 12 months (even diluted)
                - NO putting baby to bed with bottle (tooth decay)

                ALLERGEN INTRODUCTION (UPDATED GUIDANCE):
                - Early introduction (around 6 months) may prevent allergies
                - Introduce common allergens one at a time
                - Don't delay allergens unless doctor advises

                GENERATIONAL DIFFERENCES TO ADDRESS GENTLY:
                - "Things have changed since you raised babies"
                - "New research has given us better information"
                - "You did great with what was known then"

                Generate a complete safety coach response in JSON format with these exact fields:
                {
                  "question": "Rephrased question for clarity",
                  "question_category": "allergens | choking | preparation | nutrition | timing | general",
                  "short_answer": "Yes, it's safe | No, not recommended | It depends",
                  "detailed_explanation": "Full, gentle explanation addressing the question",
                  "safety_level": "safe | caution | unsafe",
                  "age_considerations": "How age affects this answer",
                  "why_it_matters": "Why this safety rule exists (benefits or risks)",
                  "scientific_basis": "Brief mention of medical/scientific reasoning",
                  "recommendations": ["What to do instead", "Best practice 1", "..."],
                  "warning_signs": ["Sign 1 to watch for", "Sign 2", "..."] or [],
                  "safer_alternatives": ["Alternative 1", "Alternative 2", "..."] or [],
                  "related_topics": ["Related safety topic 1", "Topic 2", "..."],
                  "when_to_consult_doctor": "When to seek medical advice on this topic",
                  "caregiver_summary": "1-2 sentence summary suitable to share with all caregivers"
                }

                TONE GUIDELINES:
                - Be respectful and appreciative of their caring
                - Acknowledge that guidance has changed over time
                - Use phrases like "current pediatric guidelines recommend..."
                - Never make them feel criticized or wrong
                - Emphasize "we all want what's best for baby"
                - If it's actually safe, say so clearly!

                IMPORTANT:
                - If the question is about something actually safe, don't create false concerns
                - Be specific about ages when recommendations change
                - Cite "pediatricians recommend" or "current research shows"
                - Return ONLY valid JSON, no markdown formatting
                - Remember: ALL text in the JSON response MUST be in %s language
                """.formatted(ageContext, language, question, language, language, language);

        String jsonResponse = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        SafetyCoachResponse response = parseJsonResponse(jsonResponse, SafetyCoachResponse.class, "safety coach response");

        // Add audio if requested
        if (includeAudio) {
            return addAudioToSafetyCoach(response);
        }

        return response;
    }

    /**
     * Answer safety questions from grandparents via voice (transcribe first, then answer)
     */
    public SafetyCoachResponse answerSafetyQuestionVoice(Resource audioRecording, Integer babyAgeMonths, String language, boolean includeAudio) {
        // Step 1: Transcribe the audio question
        AudioTranscriptionResponse transcriptionResponse = transcriptionModel.call(
                new AudioTranscriptionPrompt(audioRecording)
        );
        String question = transcriptionResponse.getResult().getOutput();

        // Step 2: Answer the transcribed question in the specified language
        return answerSafetyQuestion(question, babyAgeMonths, language, includeAudio);
    }

    /**
     * Helper method to parse JSON responses and handle errors
     */
    private <T> T parseJsonResponse(String jsonResponse, Class<T> responseType, String analysisType) {
        try {
            // Clean up potential markdown code blocks
            String cleanJson = jsonResponse.trim()
                    .replaceAll("^```json\\s*", "")
                    .replaceAll("^```\\s*", "")
                    .replaceAll("\\s*```$", "");

            return objectMapper.readValue(cleanJson, responseType);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(
                    "Failed to parse " + analysisType + " JSON: " + e.getMessage() +
                    "\nResponse: " + jsonResponse,
                    e
            );
        }
    }

    /**
     * Add audio to portion analysis response
     */
    private PortionAnalysisResponse addAudioToPortionAnalysis(PortionAnalysisResponse response) {
        // Create a natural spoken summary
        StringBuilder audioText = new StringBuilder();

        audioText.append("Portion Analysis Results. ");
        audioText.append(response.portionFeedback()).append(" ");
        audioText.append(response.nutritionFeedback()).append(" ");

        if (!response.suggestions().isEmpty()) {
            audioText.append("Here are some suggestions: ");
            for (String suggestion : response.suggestions()) {
                audioText.append(suggestion).append(". ");
            }
        }

        // Generate audio
        String audioBase64 = textToSpeechService.convertTextToSpeech(audioText.toString());

        // Return new response with audio
        return new PortionAnalysisResponse(
                response.mealDescription(),
                response.identifiedFoods(),
                response.estimatedPortion(),
                response.recommendedPortion(),
                response.portionAssessment(),
                response.portionFeedback(),
                response.nutritionBalance(),
                response.nutritionFeedback(),
                response.ageAppropriateness(),
                response.textureCheck(),
                response.suggestions(),
                response.parentTips(),
                audioBase64,
                textToSpeechService.getAudioContentType()
        );
    }

    /**
     * Add audio to choking hazard response
     */
    private ChokingHazardResponse addAudioToChokingHazard(ChokingHazardResponse response) {
        // Create a natural spoken summary with appropriate urgency
        StringBuilder audioText = new StringBuilder();

        // Start with safety level
        if ("unsafe".equals(response.safetyLevel())) {
            audioText.append("IMPORTANT: Safety Warning. ");
        } else if ("caution".equals(response.safetyLevel())) {
            audioText.append("Caution: Please review the following. ");
        } else {
            audioText.append("Good news! ");
        }

        audioText.append(response.overallAssessment()).append(" ");

        // Add specific hazards if any
        if (!response.chokingHazards().isEmpty()) {
            audioText.append("Choking hazards detected: ");
            for (ChokingHazardResponse.ChokingHazard hazard : response.chokingHazards()) {
                audioText.append(hazard.foodItem()).append(". ");
                audioText.append(hazard.howToFix()).append(". ");
            }
        }

        // Add required actions
        if (!response.requiredActions().isEmpty()) {
            audioText.append("Required actions: ");
            for (String action : response.requiredActions()) {
                audioText.append(action).append(". ");
            }
        }

        // Generate audio
        String audioBase64 = textToSpeechService.convertTextToSpeech(audioText.toString());

        // Return new response with audio
        return new ChokingHazardResponse(
                response.safetyLevel(),
                response.overallAssessment(),
                response.identifiedFoods(),
                response.chokingHazards(),
                response.safeItems(),
                response.requiredActions(),
                response.preparationTips(),
                response.ageAppropriateFeedback(),
                response.supervisionLevel(),
                audioBase64,
                textToSpeechService.getAudioContentType()
        );
    }

    /**
     * Add audio to safety coach response
     */
    private SafetyCoachResponse addAudioToSafetyCoach(SafetyCoachResponse response) {
        // Create a natural spoken answer for grandparents/caregivers
        StringBuilder audioText = new StringBuilder();

        // Start with the question
        audioText.append("You asked: ").append(response.question()).append(". ");

        // Short answer
        audioText.append(response.shortAnswer()).append(". ");

        // Detailed explanation
        audioText.append(response.detailedExplanation()).append(" ");

        // Why it matters
        audioText.append(response.whyItMatters()).append(" ");

        // Key recommendations
        if (!response.recommendations().isEmpty()) {
            audioText.append("Here's what to do: ");
            for (String rec : response.recommendations()) {
                audioText.append(rec).append(". ");
            }
        }

        // Caregiver summary
        audioText.append(response.caregiverSummary());

        // Generate audio
        String audioBase64 = textToSpeechService.convertTextToSpeech(audioText.toString());

        // Return new response with audio
        return new SafetyCoachResponse(
                response.question(),
                response.questionCategory(),
                response.shortAnswer(),
                response.detailedExplanation(),
                response.safetyLevel(),
                response.ageConsiderations(),
                response.whyItMatters(),
                response.scientificBasis(),
                response.recommendations(),
                response.warningSigns(),
                response.saferAlternatives(),
                response.relatedTopics(),
                response.whenToConsultDoctor(),
                response.caregiverSummary(),
                audioBase64,
                textToSpeechService.getAudioContentType()
        );
    }
}
