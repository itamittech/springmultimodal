package com.example.Week16MultiModalAI.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
public class AudioService {

    private final OpenAiAudioTranscriptionModel transcriptionModel;
    private final ChatClient chatClient;

    public AudioService(OpenAiAudioTranscriptionModel transcriptionModel, ChatClient.Builder chatClientBuilder) {
        this.transcriptionModel = transcriptionModel;
        this.chatClient = chatClientBuilder.build();
    }

    public String transcribeAndSummarize(Resource audio) {
        // 1. Transcribe
        AudioTranscriptionResponse transcriptionResponse = transcriptionModel.call(new AudioTranscriptionPrompt(audio));
        String transcript = transcriptionResponse.getResult().getOutput();

        // 2. Summarize
        return chatClient.prompt()
                .user("Please provide a concise summary of the following transcript: " + transcript)
                .call()
                .content();
    }
}
