package com.example.aiconcierge.controller;


import com.example.aiconcierge.service.CohereChatService;
import com.example.aiconcierge.service.CohereEmbeddingService;
import com.example.aiconcierge.service.PromptLoggingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CohereController {

    private final CohereChatService cohereChatService;
    private final PromptLoggingService promptLoggingService;

    public CohereController(CohereEmbeddingService ragService, CohereChatService cohereChatService, PromptLoggingService promptLoggingService) {
        this.cohereChatService = cohereChatService;
        this.promptLoggingService = promptLoggingService;
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, String> payload) {
        String question = payload.get("message");
        int tenantID = Integer.parseInt(payload.get("tenantID"));
        promptLoggingService.savePrompt(question, tenantID);
        String responseText = cohereChatService.askRAG(question, 5, tenantID);
        Map<String, String> response = new HashMap<>();
        response.put("response", responseText);
        return ResponseEntity.ok(response);
    }


}

