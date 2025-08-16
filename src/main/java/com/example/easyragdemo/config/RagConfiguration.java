package com.example.easyragdemo.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import com.example.easyragdemo.service.Assistant;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
@AllArgsConstructor
public class RagConfiguration {
    private Environment environment;

 @Bean
    public Assistant assistant() {
        return AiServices.builder(Assistant.class)
        .chatModel(chatModel())
        .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
        .contentRetriever(EmbeddingStoreContentRetriever.from(embeddingStore()))
        .build();
    }

    @Bean
    public InMemoryEmbeddingStore<TextSegment> embeddingStore() {
        List<Document> documents = FileSystemDocumentLoader.loadDocuments(environment.getProperty("easy.rag.document.staging.folder"));
        log.info("Loading {} documents to vector store", documents.size());
        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
        EmbeddingStoreIngestor.ingest(documents, embeddingStore);
        log.info("Done loading to vector store");
        return embeddingStore;
    }

    @Bean
    public ChatModel chatModel() {
        ChatModel chatModel = OpenAiChatModel.builder()
        .apiKey(environment.getProperty("open-ai.api.key"))
        .modelName(environment.getProperty("open-ai.chat.model.name"))
        .build();
        return chatModel;
    }
}
