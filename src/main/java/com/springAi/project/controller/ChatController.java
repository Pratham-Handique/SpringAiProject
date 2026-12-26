package com.springAi.project.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public record QuestionRequest(String question) {}
    public record AnswerResponse(String answer) {}

    @PostMapping
    public ResponseEntity<AnswerResponse> ask(@RequestBody QuestionRequest request) {
        String answer = chatClient.prompt()
                .user(request.question())
                .call()
                .content();
        return ResponseEntity.ok(new AnswerResponse(answer));
    }
}