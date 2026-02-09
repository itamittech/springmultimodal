# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

A Spring Boot 4.0.2 application using Spring AI 2.0.0-M2 to provide multimodal AI capabilities through OpenAI's GPT-4o, Whisper, and TTS models. The application exposes REST APIs for image description, audio transcription with summarization, and comprehensive Baby Safety AI features with optional text-to-speech output.

## Build & Development Commands

```bash
# Build the project
./mvnw clean install

# Run the application
./mvnw spring-boot:run

# Run tests
./mvnw test

# Run a specific test class
./mvnw test -Dtest=MultimodalApplicationTests

# Build for production
./mvnw clean package
java -jar target/multimodal-0.0.1-SNAPSHOT.jar

# Compile only
./mvnw clean compile
```

## Environment Setup

**Required:** Create a `.env` file in the project root with:
```properties
OPENAI_API_KEY=your-openai-api-key-here
```

The application uses `spring-dotenv` to load environment variables from `.env` files. The configuration in `application.properties` includes:
```properties
spring.config.import=optional:file:.env[.properties]
```

## Architecture

### Spring AI Integration Pattern

The application uses Spring AI's fluent API for multimodal interactions. There are three distinct integration patterns:

**1. Vision Service (ChatClient with Media)**
- Uses `ChatClient.Builder` injected via constructor
- Builds a client instance in the constructor
- Uses `.media()` method to attach images to prompts
- Currently hardcoded to `MimeTypeUtils.IMAGE_JPEG` but accepts various image formats

**2. Audio Service (Two-Step Pipeline)**
- Injects both `OpenAiAudioTranscriptionModel` and `ChatClient.Builder`
- **Step 1:** Uses `OpenAiAudioTranscriptionModel` to transcribe audio → text
- **Step 2:** Passes transcript to `ChatClient` for summarization
- This two-step approach is intentional: Whisper for transcription, GPT-4o for summarization

**3. Text-to-Speech Service (Audio Output)**

**TextToSpeechSpringService** - Uses Spring AI's native TTS abstraction with externalized configuration
- Injects `TextToSpeechModel` (implemented by Spring AI's `OpenAiAudioSpeechModel`)
- Follows the same pattern as `OpenAiAudioTranscriptionModel` for transcription
- Uses `TextToSpeechPrompt` and `TextToSpeechResponse` for type-safe interactions
- Leverages Spring AI 2.0.0-M2's audio.tts package
- **Configuration:** Externalized via `@Value` annotations from `application.properties`
- **Voice:** Configurable (default: `shimmer` - soft, gentle, perfect for baby safety advice)
- **Model:** Configurable (default: `tts-1` - standard quality, optimized for speed)
- **Format:** Configurable (default: MP3 audio returned as base64 string)
- **Multi-language Support:** Automatic language detection from input text (supports English, Hindi, Spanish, French, German, Chinese, and more)
- Integrated into Baby Safety endpoints via optional `includeAudio` parameter

**Spring AI TTS Pattern with Externalized Configuration:**
```java
@Service
public class TextToSpeechSpringService {
    private final TextToSpeechModel textToSpeechModel;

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

    public String convertTextToSpeech(String text) {
        OpenAiAudioSpeechOptions options = buildDefaultOptions();
        TextToSpeechPrompt prompt = new TextToSpeechPrompt(text, options);
        TextToSpeechResponse response = textToSpeechModel.call(prompt);
        byte[] audioBytes = response.getResult().getOutput();
        return Base64.getEncoder().encodeToString(audioBytes);
    }

    private OpenAiAudioSpeechOptions buildDefaultOptions() {
        return OpenAiAudioSpeechOptions.builder()
            .model(ttsModel)
            .voice(parseVoice(ttsVoice))
            .responseFormat(parseResponseFormat(responseFormat))
            .speed(speed)
            .build();
    }
}
```

**Key Imports for Spring AI TTS:**
```java
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.audio.tts.TextToSpeechResponse;
import org.springframework.ai.openai.OpenAiAudioSpeechOptions;
import org.springframework.ai.openai.api.OpenAiAudioApi;
```

**Note:** The package is `org.springframework.ai.audio.tts` (not `.speech`) in Spring AI 2.0.0-M2.

### Dependency Injection Pattern

Services use **constructor injection** (recommended Spring practice):
```java
public VisionService(ChatClient.Builder chatClientBuilder) {
    this.chatClient = chatClientBuilder.build();
}
```

The `ChatClient.Builder` is auto-configured by Spring AI based on `application.properties` settings (API key, model selection).

### Controller Design

- Uses `@RequestParam` with `MultipartFile` for file uploads
- **Not** `@RequestBody` - files come as `multipart/form-data`
- Extracts `Resource` from `MultipartFile` before passing to services
- Returns simple `Map<String, String>` responses (no DTOs)

### Exception Handling

Global exception handler uses `@ControllerAdvice`:
- `MaxUploadSizeExceededException` → 413 Content Too Large (matches 10MB limit in config)
- Generic `Exception` → 500 Internal Server Error
- **Important:** Uses `HttpStatus.CONTENT_TOO_LARGE` (not `PAYLOAD_TOO_LARGE`) for Spring Boot 4.x compatibility

## Configuration

### Spring AI Model Configuration
- Model: `gpt-4o` (configured in `application.properties`)
- Supports both vision and chat capabilities
- Audio transcription uses OpenAI's Whisper model (auto-configured)

### Text-to-Speech Configuration (Externalized)
All TTS settings are externalized in `application.properties` and can be customized:

```properties
# Text-to-Speech Configuration
spring.ai.openai.audio.speech.options.model=tts-1
spring.ai.openai.audio.speech.options.voice=shimmer
spring.ai.openai.audio.speech.options.response-format=mp3
spring.ai.openai.audio.speech.options.speed=1.0
```

**Available Options:**
- **Model:** `tts-1` (standard, faster) or `tts-1-hd` (high quality, slower)
- **Voice:** `alloy`, `echo`, `fable`, `onyx`, `nova`, `shimmer`
- **Format:** `mp3`, `opus`, `aac`, `flac`, `wav`, `pcm`
- **Speed:** `0.25` to `4.0` (1.0 is normal speed)
- **Language:** Automatic detection from input text - supports English, Hindi, Spanish, French, German, Chinese, Japanese, Korean, and many more

**Multi-Language Support:**
- OpenAI TTS automatically detects and speaks in the language of the input text
- No separate language parameter needed
- If you send Hindi text, it will speak in Hindi
- If you send English text, it will speak in English
- This applies to all Baby Safety features with the `language` parameter

### File Upload Limits
Max 10MB for both:
- `spring.servlet.multipart.max-file-size`
- `spring.servlet.multipart.max-request-size`

## Key Dependencies

**Critical versions:**
- Spring Boot: 4.0.2
- Spring AI: 2.0.0-M2
- Java: 21

These versions must stay aligned - Spring AI 2.0.0-M2 requires Spring Boot 4.x.

## Package Structure

```
com.example.multimodal/
├── controller/               # REST endpoints (file upload handlers)
│   ├── MultiModalController  # Vision & audio endpoints
│   ├── BabyFoodController    # Baby food recipe generation
│   ├── BabySafetyController  # Baby safety features (with TTS)
│   └── RecipeController      # Recipe management
├── service/                  # AI integration logic
│   ├── VisionService         # Image → description
│   ├── AudioService          # Audio → transcription → summary
│   ├── TextToSpeechSpringService   # Text → spoken audio (TTS via Spring AI)
│   ├── BabyFoodService       # Baby food recipe generation
│   └── BabySafetyService     # Safety analysis with TTS support
├── dto/                      # Data Transfer Objects
│   ├── PortionAnalysisResponse
│   ├── ChokingHazardResponse
│   ├── SafetyCoachResponse
│   └── BabyFoodRecipeResponse
├── exception/                # Global error handling
└── MultimodalApplication     # Spring Boot entry point
```

## API Contract

### Core Multimodal Endpoints
Both endpoints follow the same pattern:
- Method: POST
- Content-Type: `multipart/form-data`
- Parameter name: `file`
- Response: JSON with single key (`description` or `summary`)

**Vision endpoint:** `/api/vision/describe`
**Audio endpoint:** `/api/audio/summarize`

### Baby Safety AI Endpoints (with Multi-Language Text-to-Speech)
All Baby Safety endpoints support multi-language responses and optional audio output:

**1. Portion Analysis:** `POST /api/baby-safety/analyze-portion`
- Parameters:
  - `meal` (image) - Photo of the prepared meal
  - `age` (int) - Baby's age in months
  - `language` (string, default: "English") - Response language (e.g., "English", "Hindi", "Spanish", "French", "German", "Chinese")
  - `includeAudio` (boolean, default: false) - Include spoken audio response
- Response: Portion analysis in specified language with optional spoken audio
- **Language Support:** GPT-4o generates response text in the specified language, TTS automatically speaks it in that language

**2. Choking Hazard Detection:** `POST /api/baby-safety/check-choking-hazards`
- Parameters:
  - `food` (image) - Photo of the food on baby's plate
  - `age` (int) - Baby's age in months
  - `language` (string, default: "English") - Response language
  - `includeAudio` (boolean, default: false) - Include spoken audio warnings
- Response: Safety analysis in specified language with optional spoken warnings

**3. Safety Q&A (Text):** `POST /api/baby-safety/ask-safety-question`
- Parameters:
  - `question` (string) - The safety question
  - `age` (int, optional) - Baby's age in months
  - `language` (string, default: "English") - Response language
  - `includeAudio` (boolean, default: false) - Include spoken audio answer
- Response: Educational answer in specified language with optional audio

**4. Safety Q&A (Voice):** `POST /api/baby-safety/ask-safety-question-voice`
- Parameters:
  - `audio` (audio file) - Voice recording of the question
  - `age` (int, optional) - Baby's age in months
  - `language` (string, default: "English") - Response language
  - `includeAudio` (boolean, default: false) - Include spoken audio answer
- Response: Transcribed question + answer in specified language with optional audio

**Audio Response Format:**
When `includeAudio=true`, responses include:
- `audio_base64`: Base64-encoded MP3 audio data
- `audio_content_type`: "audio/mpeg"

To play the audio in a browser:
```javascript
const audioData = `data:audio/mpeg;base64,${response.audio_base64}`;
const audio = new Audio(audioData);
audio.play();
```

## Testing Strategy

The application uses Spring Boot's test infrastructure. When adding new endpoints or services:
- Use `@SpringBootTest` for integration tests
- Mock `ChatClient` and `OpenAiAudioTranscriptionModel` for unit tests of services
- Use `MockMultipartFile` for testing file upload endpoints

## Modifying AI Behavior

**To change prompts:**
- Vision: Edit the text in `VisionService.describeImage()`
- Audio summarization: Edit the prompt in `AudioService.transcribeAndSummarize()` (Step 2)
- Baby Safety: Edit prompts in `BabySafetyService` methods (portion analysis, choking hazard, safety coach)

**To change models:**
- Update `spring.ai.openai.chat.options.model` in `application.properties`
- Ensure the model supports the required capabilities (vision for images)

**To change MIME type handling:**
- `VisionService` hardcodes `MimeTypeUtils.IMAGE_JPEG` but this is just a hint
- OpenAI's API handles various formats; adjust if needed for specific image types

**To customize Text-to-Speech (Externalized Configuration):**
- **Voice:** Update `spring.ai.openai.audio.speech.options.voice` in `application.properties` (options: alloy, echo, fable, onyx, nova, shimmer)
- **Quality:** Change `spring.ai.openai.audio.speech.options.model` from `tts-1` to `tts-1-hd` for higher quality (slower, more expensive)
- **Format:** Modify `spring.ai.openai.audio.speech.options.response-format` (options: mp3, opus, aac, flac, wav, pcm)
- **Speed:** Adjust `spring.ai.openai.audio.speech.options.speed` (range: 0.25 to 4.0, default: 1.0)
- **Language:** Automatic! OpenAI TTS detects language from input text:
  - Send Hindi text → speaks in Hindi
  - Send English text → speaks in English
  - Supports 50+ languages including Hindi, Spanish, French, German, Chinese, Japanese, Arabic, and more
  - No configuration needed - works automatically with the `language` parameter in Baby Safety endpoints
- **Audio Content:** Edit the text generation methods in `BabySafetyService`:
  - `addAudioToPortionAnalysis()` - portion feedback audio
  - `addAudioToChokingHazard()` - safety warning audio
  - `addAudioToSafetyCoach()` - caregiver guidance audio
- **Different voices for different contexts:** Use `convertTextToSpeechWithVoice()` method in `TextToSpeechSpringService`
  - Example: Use `onyx` (authoritative) for urgent choking hazards, `nova` (warm) for grandparent advice

**To add or modify language support:**
- **Frontend:** Edit language options in the dropdown selects in `baby-safety.html`:
  ```html
  <select id="portionLanguage" class="language-select">
      <option value="English">English</option>
      <option value="Hindi">हिंदी (Hindi)</option>
      <option value="Spanish">Español (Spanish)</option>
      <!-- Add more languages as needed -->
  </select>
  ```
- **Backend:** Language parameter is passed through to GPT-4o in prompts:
  - GPT-4o generates response in the specified language
  - TTS automatically speaks the response in that language
  - No additional backend code needed for new languages
- **Testing Multi-Language:** Try with Hindi example:
  - Select "Hindi" in language dropdown
  - GPT response will be in Hindi (Devanagari script)
  - Audio will speak in Hindi automatically
