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

        Map<String, String> response = new HashMap<>();

        //Dev purposes
        if (question.equalsIgnoreCase("ping")) {
            response.put("response", "pong");
            return ResponseEntity.ok(response);
        }
        else if (question.equalsIgnoreCase("pong")) {
            response.put("response", "Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua. At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd gubergren");
            return ResponseEntity.ok(response);
        }


        String responseText = cohereChatService.getResponse(question, 5, tenantID);
        promptLoggingService.savePromptAndAnswer(question, responseText, tenantID).subscribe();

        response.put("response", responseText);
        return ResponseEntity.ok(response);
    }


}

