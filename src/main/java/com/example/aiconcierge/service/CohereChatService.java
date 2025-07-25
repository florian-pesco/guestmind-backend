package com.example.aiconcierge.service;


import com.cohere.api.requests.ChatRequest;
import com.example.aiconcierge.configuration.CohereConfig;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import com.cohere.api.Cohere;

import com.cohere.api.types.*;

import java.util.List;

@Service
public class CohereChatService {

    private final Cohere cohere;
    private final CohereEmbeddingService embeddingService;

    public CohereChatService(@Qualifier("cohereConfig") CohereConfig config, CohereEmbeddingService embeddingService) {
        this.cohere = Cohere.builder().token(config.getApiKey()).clientName("snippet").build();
        this.embeddingService = embeddingService;
    }

    public String ask(String question) {
        NonStreamedChatResponse response = cohere
                .chat(
                    ChatRequest.builder()
                            .message(question)
                            .model("command-a-03-2025")
                            .build()
                );
        return response.getText();
    }

    public String getResponse(String userQuestion, int topK, int tenantID) {
        List<EmbeddingMatch<TextSegment>> matches = embeddingService.match(userQuestion, topK, tenantID);

        String context = matches.stream()
                .map(match -> match.embedded().text())
                .reduce("", (acc, text) -> acc + "\n" + text);

        //TODO: System Prompt auslagern
        String prompt = "You are an AI assistant for a hotel in South Tyrol.\n" +
                "\n" +
                "Use the context below to answer the question as clearly and helpfully as possible.\n" +
                "If the answer is not in the context, say that you dont have the context but try to answer the question.\n" +
                "Always respond in the language the prompt is written in.\n" +
                context + "\nQuestion: " + userQuestion;

        return ask(prompt);
    }
}