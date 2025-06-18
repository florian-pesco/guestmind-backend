package com.example.aiconcierge.service;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.filter.Filter;
import dev.langchain4j.store.embedding.filter.MetadataFilterBuilder;
import org.springframework.stereotype.Service;
import dev.langchain4j.model.output.Response;


import java.util.ArrayList;
import java.util.List;

@Service
public class CohereEmbeddingService {

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;

    public CohereEmbeddingService(EmbeddingModel embeddingModel, EmbeddingStore<TextSegment> embeddingStore) {
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
    }

    public void storeText(String text) {
        Response<Embedding> embeddingResponse = embeddingModel.embed(text);
        Embedding embedding = embeddingResponse.content();
        embeddingStore.add(embedding, TextSegment.from(text));
    }

    public List<EmbeddingMatch<TextSegment>> findRelevantTexts(String prompt, int topK, int tenantID) {
        Response<Embedding> embeddingResponse = embeddingModel.embed(prompt);
        Embedding promptEmbedding = embeddingResponse.content();
        Filter tenantFilter = MetadataFilterBuilder.metadataKey("tenantID").isEqualTo(String.valueOf(tenantID));
        EmbeddingSearchRequest embeddingSearchRequest = EmbeddingSearchRequest.builder()
                .queryEmbedding(promptEmbedding)
                .filter(tenantFilter)
                .maxResults(topK)
                .build();

        return embeddingStore.search(embeddingSearchRequest).matches();
    }


    public List<String> splitText(String text, int chunkSize, int overlap) {
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + chunkSize, text.length());
            chunks.add(text.substring(start, end));
            start += chunkSize - overlap;
        }
        return chunks;
    }

    public void indexTextFile(String fileContent) {
        List<String> chunks = splitText(fileContent, 500, 50);

        for (String chunk : chunks) {
            storeText(chunk);
        }
    }


}
