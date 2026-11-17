package com.get_tt_right.ai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for Hybrid RAG Chat endpoint that combines:
 * - Local HR policy documents from VectorStore
 * - Dynamic web search results from Tavily API
 * 
 * This controller provides a new endpoint that leverages the composite retrieval strategy
 * to answer HR questions with both internal policies and external web resources.
 */
@RestController
@RequestMapping("/api/hybrid-rag")
public class HybridRagController {

    private final ChatClient hybridRagChatClient;
    private final PromptTemplate hybridRagPromptTemplate;

    public HybridRagController(
            @Qualifier("hybridRagChatClient") ChatClient hybridRagChatClient,
            @Value("classpath:promptTemplates/hybridRagSystemPromptTemplate.st") Resource hybridRagPromptTemplate) {
        this.hybridRagChatClient = hybridRagChatClient;
        this.hybridRagPromptTemplate = new PromptTemplate(hybridRagPromptTemplate);
    }

    /**
     * Hybrid RAG chat endpoint that answers questions using both local HR policies
     * and web search when needed.
     *
     * @param message The user's question or message
     * @param conversationId Optional conversation ID for maintaining chat context
     * @return The AI response based on hybrid retrieval
     * 
     * Usage:
     * GET /api/hybrid-rag/chat?message=What is the leave policy?&conversationId=user123
     */
    @GetMapping("/chat")
    public String chat(
            @RequestParam("message") String message,
            @RequestParam(value = "conversationId", required = false, defaultValue = "default") String conversationId) {
        
        // Create the system prompt from the template
        String systemPromptText = hybridRagPromptTemplate.render();
        
        return hybridRagChatClient
                .prompt()
                .system(systemPromptText)
                .user(message)
                .advisors(a -> a.param(CHAT_MEMORY_CONVERSATION_ID_KEY, conversationId))
                .call()
                .content();
    }

    private static final String CHAT_MEMORY_CONVERSATION_ID_KEY = "chat_memory_conversation_id_key";
}
