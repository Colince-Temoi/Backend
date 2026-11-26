package com.get_tt_right.ai.config;

import com.get_tt_right.ai.advisors.TokenUsageAuditAdvisor;
import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**I have given the name of this config class as open chat because using the ChatClient that I'm going to create inside this config class, I should be able to ask any open questions to the LLM model.
 * Whereas for the other ChatClient beans that we have created, I can only ask some RAG related questions. Since I want to show you a demo around a non-RAG scenario, I'm trying to create a ChatClient, which is going to allow me to ask any kind of questions.
 * */
@Configuration
public class OpenChatClientConfig {

    /**So this method is going to give me a ChatClient bean with the name openChatClient. So to this method, I'm trying to inject ChatClient.Builder, which you already aware, followed by the semantic caching advisor that we have created in the SemanticCacheConfig class.
     * So this advisor, along with the SimpleLoggingAdvisor, TokenUsageAuditAdvisor, I'm trying to provide to the defaultAdvisors() method. So with this, what is going to happen wherever I'm trying to use this bean? In all those places - this semantic caching advisor will start working. I'll go to the controller package here also, i'll try to create a new Java class with the name OpenChatController - check it out for more details.
     * */
    @Bean("openChatClient")
    public ChatClient chatClient(OpenAiChatModel openAiChatModel,
                                 SemanticCacheAdvisor semanticCacheAdvisor) {
        ChatClient.Builder chatClientBuilder = ChatClient.builder(openAiChatModel);
        return chatClientBuilder
                .defaultAdvisors(List.of(
//                        new SimpleLoggerAdvisor(), // This is a duplicate as we have already injected the respective advisor globally.
//                        new TokenUsageAuditAdvisor(), // This is a duplicate as we have already injected the respective advisor globally.
                        semanticCacheAdvisor))
                .build();
    }
}