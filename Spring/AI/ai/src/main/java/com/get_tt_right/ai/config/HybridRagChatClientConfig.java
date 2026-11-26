package com.get_tt_right.ai.config;

import com.get_tt_right.ai.advisors.TokenUsageAuditAdvisor;
import com.get_tt_right.ai.rag.CompositeDocumentRetriever;
import com.get_tt_right.ai.rag.WebSearchDocumentRetriever;
import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.preretrieval.query.transformation.TranslationQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Configuration class for Hybrid RAG Chat Client that combines:
 * - VectorStore (local HR policies loaded by HRPolicyLoader)
 * - WebSearchDocumentRetriever (dynamic web search via Tavily)
 * 
 * This configuration creates a ChatClient with composite retrieval strategy
 * that prioritizes local HR knowledge but falls back to web search when needed.
 */
@Configuration
public class HybridRagChatClientConfig {

    /**
     * ChatMemory bean for maintaining conversation context
     */
    @Bean
    ChatMemory hybridChatMemory(JdbcChatMemoryRepository jdbcChatMemoryRepository) {
        return MessageWindowChatMemory.builder()
                .maxMessages(10)
                .chatMemoryRepository(jdbcChatMemoryRepository)
                .build();
    }

    /**
     * WebSearchDocumentRetriever bean for dynamic web search fallback
     */
    @Bean
    WebSearchDocumentRetriever webSearchDocumentRetriever(RestClient.Builder restClientBuilder) {
        return WebSearchDocumentRetriever.builder()
                .restClientBuilder(restClientBuilder)
                .maxResults(5)
                .build();
    }

    /**
     * CompositeDocumentRetriever bean that combines VectorStore and WebSearch
     * Configuration:
     * - similarityThreshold: 0.5 (minimum score for VectorStore results)
     * - minResultsBeforeFallback: 2 (need at least 2 good local results to skip web search)
     * - topK: 5 (maximum total results to return)
     */
    @Bean
    CompositeDocumentRetriever compositeDocumentRetriever(
            VectorStore vectorStore,
            WebSearchDocumentRetriever webSearchDocumentRetriever) {
        
        VectorStoreDocumentRetriever vectorStoreRetriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .topK(3)
                .similarityThreshold(0.5)
                .build();

        return CompositeDocumentRetriever.builder()
                .vectorStoreRetriever(vectorStoreRetriever)
                .webSearchRetriever(webSearchDocumentRetriever)
                .similarityThreshold(0.5)
                .minResultsBeforeFallback(2)
                .topK(5)
                .build();
    }

    /**
     * RetrievalAugmentationAdvisor configured with:
     * - Pre-retrieval: TranslationQueryTransformer (translates queries to English)
     * - Retrieval: CompositeDocumentRetriever (hybrid VectorStore + WebSearch)
     */
    @Bean
    RetrievalAugmentationAdvisor hybridRetrievalAugmentationAdvisor(
            CompositeDocumentRetriever compositeDocumentRetriever,
            OpenAiChatModel openAiChatModel) {
        
        ChatClient.Builder chatClientBuilder = ChatClient.builder(openAiChatModel);
        
        return RetrievalAugmentationAdvisor.builder()
                .queryTransformers(
                        TranslationQueryTransformer.builder()
                                .chatClientBuilder(chatClientBuilder.clone())
                                .targetLanguage("english")
                                .build())
                .documentRetriever(compositeDocumentRetriever)
                .build();
    }

    /**
     * Hybrid RAG ChatClient bean with:
     * - ChatMemory for conversation context
     * - SimpleLoggerAdvisor for request/response logging
     * - TokenUsageAuditAdvisor for token usage tracking
     * - HybridRetrievalAugmentationAdvisor for composite document retrieval
     * - SemanticCacheAdvisor for caching similar queries
     */
    @Bean("hybridRagChatClient")
    public ChatClient hybridRagChatClient(
            OpenAiChatModel openAiChatModel,
            ChatMemory hybridChatMemory,
            RetrievalAugmentationAdvisor hybridRetrievalAugmentationAdvisor,
            SemanticCacheAdvisor semanticCacheAdvisor) {
        
//        Advisor loggerAdvisor = new SimpleLoggerAdvisor(); // This is a duplicate as we have already injected the respective advisor globally.
        Advisor memoryAdvisor = MessageChatMemoryAdvisor.builder(hybridChatMemory).build();
        
        return ChatClient.builder(openAiChatModel)
                .defaultAdvisors(List.of(
//                        loggerAdvisor,
                        memoryAdvisor,
//                        new TokenUsageAuditAdvisor(), // This is a duplicate as we have already injected the respective advisor globally.
                        hybridRetrievalAugmentationAdvisor,
                        semanticCacheAdvisor))
                .build();
    }

    /**
     * Ollama ChatClient bean for local model option
     */
    @Bean("hybridOllamaChatClient")
    public ChatClient hybridOllamaChatClient(OllamaChatModel ollamaChatModel) {
        return ChatClient.builder(ollamaChatModel).build();
    }
}
