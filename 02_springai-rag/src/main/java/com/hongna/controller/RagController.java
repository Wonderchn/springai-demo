package com.hongna.controller;


import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rag")
public class RagController {


    private final VectorStore vectorStore;

    public RagController(VectorStore store) {
        this.vectorStore = store;
    }


    @GetMapping("/import")
    public void importData(@RequestParam(name = "content") String content) {
        List<Document> documents = List.of(new Document(content));
        vectorStore.add(documents);
    }


    @PostMapping("/search")
    public List<Document> search(@RequestParam("query") String query) {
        SearchRequest searchRequest = SearchRequest.builder()
                .topK(10)
                .query(query)
                .similarityThreshold(0.8)
                .build();
        List<Document> documents = vectorStore.similaritySearch(searchRequest);
        return documents;
    }



}
