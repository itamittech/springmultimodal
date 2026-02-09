package com.example.multimodal.service;

import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.audio.tts.TextToSpeechResponse;
import org.springframework.ai.openai.OpenAiAudioSpeechOptions;
import org.springframework.ai.openai.api.OpenAiAudioApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Base64;

/**
 * Service for converting text to speech using Spring AI's native TTS support.
 * Uses OpenAI's TTS API through Spring AI's TextToSpeechModel abstraction.
 *
 * This is the recommended approach using Spring AI's high-level API,
 * similar to how we use OpenAiAudioTranscriptionModel for audio transcription.
 *
 * Configuration is externalized in application.properties for easy customization.
 */
@Service
public class TextToSpeechSpringService {

    private final TextToSpeechModel textToSpeechModel;

    // Externalized TTS Configuration from application.properties
    @Value("${spring.ai.openai.audio.speech.options.model:tts-1}")
    private String ttsModel;

    @Value("${spring.ai.openai.audio.speech.options.voice:shimmer}")
    private String ttsVoice;

    @Value("${spring.ai.openai.audio.speech.options.response-format:mp3}")
    private String responseFormat;

    @Value("${spring.ai.openai.audio.speech.options.speed:1.0}")
    private Double speed;

    public TextToSpeechSpringService(TextToSpeechModel textToSpeechModel) {
        this.textToSpeechModel = textToSpeechModel;
    }

    /**
     * Convert text to speech and return as base64-encoded MP3 audio
     * Uses configured voice and model from application.properties
     *
     * @param text The text to convert to speech
     * @return Base64-encoded MP3 audio data
     */
    public String convertTextToSpeech(String text) {
        try {
            // Build options dynamically from externalized configuration
            OpenAiAudioSpeechOptions options = buildDefaultOptions();

            // Create prompt with text and configured options
            TextToSpeechPrompt prompt = new TextToSpeechPrompt(text, options);

            // Call Spring AI's TTS model
            TextToSpeechResponse response = textToSpeechModel.call(prompt);

            // Extract audio bytes from response
            byte[] audioBytes = response.getResult().getOutput();

            if (audioBytes == null || audioBytes.length == 0) {
                throw new RuntimeException("TTS model returned empty audio data");
            }

            // Convert to base64 for JSON transport
            return Base64.getEncoder().encodeToString(audioBytes);

        } catch (Exception e) {
            throw new RuntimeException("Failed to convert text to speech: " + e.getMessage(), e);
        }
    }

    /**
     * Build default TTS options from externalized configuration
     */
    private OpenAiAudioSpeechOptions buildDefaultOptions() {
        return OpenAiAudioSpeechOptions.builder()
                .model(ttsModel)
                .voice(parseVoice(ttsVoice))
                .responseFormat(parseResponseFormat(responseFormat))
                .speed(speed)
                .build();
    }

    /**
     * Parse voice string to Voice enum
     */
    private OpenAiAudioApi.SpeechRequest.Voice parseVoice(String voiceName) {
        try {
            return OpenAiAudioApi.SpeechRequest.Voice.valueOf(voiceName.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid voice configuration: " + voiceName +
                    ". Valid options: alloy, echo, fable, onyx, nova, shimmer", e);
        }
    }

    /**
     * Parse response format string to AudioResponseFormat enum
     */
    private OpenAiAudioApi.SpeechRequest.AudioResponseFormat parseResponseFormat(String format) {
        try {
            return OpenAiAudioApi.SpeechRequest.AudioResponseFormat.valueOf(format.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid response format configuration: " + format +
                    ". Valid options: mp3, opus, aac, flac, wav, pcm", e);
        }
    }

    /**
     * Convert text to speech with custom voice (for future extensibility)
     *
     * @param text The text to convert to speech
     * @param voice The voice to use (alloy, echo, fable, onyx, nova, shimmer)
     * @return Base64-encoded MP3 audio data
     */
    public String convertTextToSpeechWithVoice(String text, OpenAiAudioApi.SpeechRequest.Voice voice) {
        try {
            // Create custom options with specified voice
            OpenAiAudioSpeechOptions customOptions = OpenAiAudioSpeechOptions.builder()
                    .model(ttsModel)
                    .voice(voice)
                    .responseFormat(parseResponseFormat(responseFormat))
                    .speed(speed)
                    .build();

            TextToSpeechPrompt prompt = new TextToSpeechPrompt(text, customOptions);
            TextToSpeechResponse response = textToSpeechModel.call(prompt);

            byte[] audioBytes = response.getResult().getOutput();

            if (audioBytes == null || audioBytes.length == 0) {
                throw new RuntimeException("TTS model returned empty audio data");
            }

            return Base64.getEncoder().encodeToString(audioBytes);

        } catch (Exception e) {
            throw new RuntimeException("Failed to convert text to speech with voice " + voice + ": " + e.getMessage(), e);
        }
    }

    /**
     * Convert text to speech with custom voice (String version for easier usage)
     * Accepts voice name as string and converts to Voice enum
     *
     * @param text The text to convert to speech
     * @param voiceName The voice name (alloy, echo, fable, onyx, nova, shimmer)
     * @return Base64-encoded MP3 audio data
     */
    public String convertTextToSpeechWithVoice(String text, String voiceName) {
        try {
            OpenAiAudioApi.SpeechRequest.Voice voice = OpenAiAudioApi.SpeechRequest.Voice.valueOf(voiceName.toUpperCase());
            return convertTextToSpeechWithVoice(text, voice);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid voice name: " + voiceName +
                    ". Valid options are: alloy, echo, fable, onyx, nova, shimmer", e);
        }
    }

    /**
     * Convert text to speech with custom model (for HD quality)
     *
     * @param text The text to convert to speech
     * @param model The model to use (tts-1 for standard, tts-1-hd for higher quality)
     * @param voice The voice to use
     * @return Base64-encoded MP3 audio data
     */
    public String convertTextToSpeechWithModel(String text, String model, OpenAiAudioApi.SpeechRequest.Voice voice) {
        try {
            OpenAiAudioSpeechOptions customOptions = OpenAiAudioSpeechOptions.builder()
                    .model(model)
                    .voice(voice)
                    .responseFormat(parseResponseFormat(responseFormat))
                    .speed(speed)
                    .build();

            TextToSpeechPrompt prompt = new TextToSpeechPrompt(text, customOptions);
            TextToSpeechResponse response = textToSpeechModel.call(prompt);

            byte[] audioBytes = response.getResult().getOutput();

            if (audioBytes == null || audioBytes.length == 0) {
                throw new RuntimeException("TTS model returned empty audio data");
            }

            return Base64.getEncoder().encodeToString(audioBytes);

        } catch (Exception e) {
            throw new RuntimeException("Failed to convert text to speech with model " + model + ": " + e.getMessage(), e);
        }
    }

    /**
     * Get audio content type for MP3
     */
    public String getAudioContentType() {
        return "audio/mpeg";
    }

    /**
     * Get the raw audio bytes without base64 encoding
     * Useful for direct streaming or file writing
     *
     * @param text The text to convert to speech
     * @return Raw MP3 audio bytes
     */
    public byte[] convertTextToSpeechRaw(String text) {
        try {
            OpenAiAudioSpeechOptions options = buildDefaultOptions();
            TextToSpeechPrompt prompt = new TextToSpeechPrompt(text, options);
            TextToSpeechResponse response = textToSpeechModel.call(prompt);

            byte[] audioBytes = response.getResult().getOutput();

            if (audioBytes == null || audioBytes.length == 0) {
                throw new RuntimeException("TTS model returned empty audio data");
            }

            return audioBytes;

        } catch (Exception e) {
            throw new RuntimeException("Failed to convert text to speech: " + e.getMessage(), e);
        }
    }
}
