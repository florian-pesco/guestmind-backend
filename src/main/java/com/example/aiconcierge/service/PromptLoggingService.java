package com.example.aiconcierge.service;

import com.example.aiconcierge.configuration.SupabaseConfig;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@Service
public class PromptLoggingService {

    private final SupabaseConfig supabaseConfig;

    public PromptLoggingService(SupabaseConfig supabaseConfig) {
        this.supabaseConfig = supabaseConfig;
    }

    public Mono<Void> savePromptAndAnswer(String prompt, String answer, long tenantId) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("prompt", prompt);
        payload.put("answer", answer);
        payload.put("tenant_id", tenantId);

        return supabaseConfig.supabaseWebClient()
                .post()
                .uri("/questions")
                .body(BodyInserters.fromValue(payload))
                .retrieve()
                .bodyToMono(Void.class);
    }
}

