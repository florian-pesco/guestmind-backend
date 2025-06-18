package com.example.aiconcierge.controller;


import com.example.aiconcierge.service.CohereChatService;
import com.example.aiconcierge.service.CohereEmbeddingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CohereController {

    private final CohereChatService cohereChatService;

    public CohereController(CohereEmbeddingService ragService, CohereChatService cohereChatService) {
        this.cohereChatService = cohereChatService;
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, String> payload) {
        String question = payload.get("message");
        int tenantID = Integer.parseInt(payload.get("tenantID"));
        String responseText = cohereChatService.askRAG(question, 5, tenantID);
        Map<String, String> response = new HashMap<>();
        response.put("response", responseText);
        return ResponseEntity.ok(response);
    }


}

