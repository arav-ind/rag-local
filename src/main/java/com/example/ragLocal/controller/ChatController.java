package com.example.ragLocal.controller;

import com.example.ragLocal.dto.RelevantChunksResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ChatController {
    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public ChatController(ChatClient.Builder builder, VectorStore vectorStore) {
        this.vectorStore = vectorStore;
        this.chatClient = builder
                .defaultSystem("""
                    You are a helpful assistant. Answer questions using ONLY the context provided.
                    If the answer is not in the context, say "I don't have that information."
                    """)
                .defaultAdvisors(
                        QuestionAnswerAdvisor.builder(vectorStore)
                                .searchRequest(
                                        SearchRequest.builder()
                                                .topK(5)                    // number of chunks to retrieve
                                                .similarityThreshold(0.5)   // min similarity score (0.0 - 1.0)
                                                .build()
                                )
                                .build()
                )
                .build();

    }

    @PostMapping("/chat")
    public String chat(@RequestBody String message) {
        return this.chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    @PostMapping("/getRelevantChunks")
    public RelevantChunksResponse getRelevantChunks(@RequestBody String message, @RequestParam(defaultValue = "5") int topK) {
        List<String> chunks = vectorStore.similaritySearch(
                        SearchRequest.builder()
                                .query(message)
                                .topK(topK)
                                .similarityThreshold(0.5)
                                .build()
                ).stream()
                .map(Document::getText)
                .toList();

        return new RelevantChunksResponse(message, chunks);
    }
}
