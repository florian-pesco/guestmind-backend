package com.example.aiconcierge.configuration;

import dev.langchain4j.model.cohere.CohereEmbeddingModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "cohere")
public class CohereConfig {
    private String apiKey;
    public String getApiKey() { return this.apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }

    @Bean
    public EmbeddingModel cohereEmbeddingModel() {
        return CohereEmbeddingModel.builder()
                .apiKey(apiKey)
                .modelName("embed-english-light-v3.0")
                .inputType("search_document")
                .build();
    }
}
