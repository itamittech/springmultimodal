# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

A Spring Boot 4.0.2 application using Spring AI 2.0.0-M2 to provide multimodal AI capabilities through OpenAI's GPT-4o and Whisper models. The application exposes REST APIs for image description and audio transcription with summarization.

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

The application uses Spring AI's fluent API for multimodal interactions. There are two distinct integration patterns:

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
├── controller/          # REST endpoints (file upload handlers)
├── service/             # AI integration logic
│   ├── VisionService   # Image → description
│   └── AudioService    # Audio → transcription → summary
├── exception/           # Global error handling
└── MultimodalApplication # Spring Boot entry point
```

## API Contract

Both endpoints follow the same pattern:
- Method: POST
- Content-Type: `multipart/form-data`
- Parameter name: `file`
- Response: JSON with single key (`description` or `summary`)

**Vision endpoint:** `/api/vision/describe`
**Audio endpoint:** `/api/audio/summarize`

## Testing Strategy

The application uses Spring Boot's test infrastructure. When adding new endpoints or services:
- Use `@SpringBootTest` for integration tests
- Mock `ChatClient` and `OpenAiAudioTranscriptionModel` for unit tests of services
- Use `MockMultipartFile` for testing file upload endpoints

## Modifying AI Behavior

**To change prompts:**
- Vision: Edit the text in `VisionService.describeImage()`
- Audio summarization: Edit the prompt in `AudioService.transcribeAndSummarize()` (Step 2)

**To change models:**
- Update `spring.ai.openai.chat.options.model` in `application.properties`
- Ensure the model supports the required capabilities (vision for images)

**To change MIME type handling:**
- `VisionService` hardcodes `MimeTypeUtils.IMAGE_JPEG` but this is just a hint
- OpenAI's API handles various formats; adjust if needed for specific image types
