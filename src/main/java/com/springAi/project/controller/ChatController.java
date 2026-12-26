package com.springAi.project.controller;

import com.springAi.project.config.RagProperties;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final RagProperties ragProperties;

    public ChatController(ChatClient.Builder chatClientBuilder,
                          VectorStore vectorStore,
                          RagProperties ragProperties) {
        this.chatClient = chatClientBuilder.build();
        this.vectorStore = vectorStore;
        this.ragProperties = ragProperties;
    }

    public record QuestionRequest(String question) {}
    public record AnswerResponse(String answer, List<String> sources) {}

    @PostMapping
    public ResponseEntity<AnswerResponse> ask(@RequestBody QuestionRequest request) {
        SearchRequest searchRequest = SearchRequest.builder()
                .query(request.question())
                .topK(ragProperties.topK())
                .similarityThreshold(ragProperties.similarityThreshold())
                .build();

        List<Document> relevantDocs = vectorStore.similaritySearch(searchRequest);

        String context = relevantDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n---\n\n"));

        String answer = chatClient.prompt()
                .system("""
                        Answer the user's question using ONLY the provided context.
                        If the answer is not in the context, say you don't have enough information.
                        """)
                .user("""
                        Context:
                        %s

                        Question:
                        %s
                        """.formatted(context, request.question()))
                .call()
                .content();

        List<String> sources = relevantDocs.stream()
                .map(d -> String.valueOf(d.getMetadata().getOrDefault("filename", "unknown")))
                .distinct()
                .toList();

        return ResponseEntity.ok(new AnswerResponse(answer, sources));
    }
}