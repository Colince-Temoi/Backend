package com.get_tt_right.ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientBuilderCustomizer;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

@Configuration
public class ChatClientBuilderConfig {

    @Bean
    @Scope("prototype")
    ChatClient.Builder chatClientBuilder(OpenAiChatModel openAiChatModel,
                                         ObjectProvider<ChatClientBuilderCustomizer> customizers) {
        ChatClient.Builder builder = ChatClient.builder(openAiChatModel);
        customizers.orderedStream().forEach(c -> c.customize(builder));
        return builder;
    }
}