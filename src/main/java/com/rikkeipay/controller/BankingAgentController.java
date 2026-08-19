package com.rikkeipay.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/agent")
public class BankingAgentController {

    private static final Logger log = LoggerFactory.getLogger(BankingAgentController.class);
    private final ChatClient chatClient;

    public BankingAgentController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(
            @RequestParam(required = false) String prompt,
            @RequestBody(required = false) Map<String, String> body) {

        String userMessage = prompt;
        if ((userMessage == null || userMessage.isBlank()) && body != null) {
            userMessage = body.get("prompt");
        }
        if (userMessage == null || userMessage.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Thiếu tham số prompt"
            ));
        }

        log.info("Nhận prompt từ user: {}", userMessage);

        String answer = chatClient.prompt()
                .user(userMessage)
                .call()
                .content();

        log.info("Phản hồi Agent: {}", answer);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "prompt", userMessage,
                "reply", answer
        ));
    }

    @GetMapping("/chat")
    public ResponseEntity<Map<String, Object>> chatGet(@RequestParam String prompt) {
        return chat(prompt, null);
    }
}
