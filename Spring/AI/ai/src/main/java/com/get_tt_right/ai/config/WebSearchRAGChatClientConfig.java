package com.get_tt_right.ai.config;


import com.get_tt_right.ai.advisors.TokenUsageAuditAdvisor;
import com.get_tt_right.ai.rag.WebSearchDocumentRetriever;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.util.List;

/**On top of this class, I'm going to mention @Configuration annotation. Inside this class, I'm going to paste a method, which is going to return me the bean of ChatClient named webSearchRAGChatClient. So far we created lot many bean of ChatClient - to make sure there is no ambiguity, I'm defining a name for my bean as webSearchRAGChatClient.
 * Here you may have a question, which is, we already have a bean that supports RAG inside the ChatMemoryChatClientConfig? Then why you're not using this? haha! So to this bean, we have configured the DocumentRetriever, which is VectorStoreDocumentRetriever - So when we use this bean inside our business logic, it is going to query the VectorStoreDatabase. But we want to build a new RAG flow that is capable of web search. So that's why I'm trying to build a separate bean with the name webSearchRAGChatClient.
 * If you closely observe this method, most of the logic we already discussed in the previous sessions - nothing new. So first I'm trying to create all the required advisors like loggerAdvisor, tokenUsageAdvisor, memoryAdvisor. But the important information that I want you to look is around this RetrievalAugmentationAdvisor. So while I'm creating the object of this advisor, this time to this documentRetriever() method, I'm passing the object of WebSearchDocumentRetriever. So here after the builder() method, we are invoking the restClientBuilder. And to this, I'm passing the restClientBuilder bean as an input.
 * So the bean of RestClient.Builder is going to be injected by the framework. The same I'm trying to provide as an input to this restClientBuilder. Fluently, using these maxResults, I'm setting 5 as a value, but feel free to change the same based upon your business requirements and towards the end, when we invoke this build() method. Behind the scenes, the constructor of this - WebSearchDocumentRetriever - class is going to be invoked and an object will be created. The same we're trying to provide as an input to the documentRetriever method. And finally, with this build() method, the object of this advisor is going to be created.
 * All these advisors we're trying to provide as an input to this defaultAdvisors() method. And towards the end, by invoking this build() method, we are returning a bean of ChatClient.
 * */
@Configuration
public class WebSearchRAGChatClientConfig {

    @Bean("webSearchRAGChatClient")
    public ChatClient chatClient(OpenAiChatModel openAiChatModel,
                                 ChatMemory chatMemory, RestClient.Builder restClientBuilder) {
//        Advisor loggerAdvisor = new SimpleLoggerAdvisor(); // This is a duplicate as we have already injected the respective advisor globally.
//        Advisor tokenUsageAdvisor = new TokenUsageAuditAdvisor(); // This is a duplicate as we have already injected the respective advisor globally.
        Advisor memoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();
        ChatClient.Builder chatClientBuilder = ChatClient.builder(openAiChatModel);
        var webSearchRAGAdvisor = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(WebSearchDocumentRetriever.builder()
                        .restClientBuilder(restClientBuilder).maxResults(5).build())
                .build();
        return chatClientBuilder
                .defaultAdvisors(List.of(
//                        loggerAdvisor,
                        memoryAdvisor,
//                        tokenUsageAdvisor,
                        webSearchRAGAdvisor))
                .build();
    }
}