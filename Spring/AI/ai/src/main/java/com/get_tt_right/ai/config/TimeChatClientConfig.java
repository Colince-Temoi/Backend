package com.get_tt_right.ai.config;

import com.get_tt_right.ai.advisors.TokenUsageAuditAdvisor;
import com.get_tt_right.ai.tools.TimeTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
/** No need to maintain Chat Memory related configurations/bean in this class. I'm going to reuse what we have defined inside ChatMemoryChatClientConfig. As you can see we are injecting it as "ChatMemory chatMemory" inside this bean.
 * No need of RAG related configurations here as well - as we want to focus on the Tools Calling. I am naming this @Bean as "timeChatClient". To this chat client we are trying to inject the advisors like loggerAdvisor, TokenUserAdvisor and MemoryAdvisor.
 * Just like how we are injecting the advisors in the very similar lines we have a default method using which we can inject that tools. So the method name is defaultTools(). To this defaultTools() I need to provide the bean where I have defined all my tools. So first let me inject the bean TimeTools into this method.
 * This timeTools bean we need to provide as an input to defaultTools method that we are fluently invoking on top of the chatClientBuilder. In case if you want to provide the tools which are specific to a Rest API, then you also have an option/alternative of providing the tools directly when you are trying to prompt the question to the LLM. For example if you go to any REST API in any controller you can fluently invoke a method#tools and to this method you can provide the bean of the class where we have defined the tools that we want specific to this REST API. Same way we are fluently invoking methods like advisors, user, etc. We're going to explore this method in the coming sessions.
 * For now, we should be fine to test our scenario.
 * */
@Configuration
public class TimeChatClientConfig {

    @Bean("timeChatClient")
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder
//                                 ,OpenAiChatModel openAiChatModel
                                 ,ChatMemory chatMemory
                                 ,TimeTools timeTools
    ) {
//        ChatClient.Builder chatClientBuilder = ChatClient.builder(openAiChatModel);
//        Advisor loggerAdvisor = new SimpleLoggerAdvisor(); // This is a duplicate as we have already injected the respective advisor globally.
//        Advisor tokenUsageAdvisor = new TokenUsageAuditAdvisor(); // This is a duplicate as we have already injected the respective advisor globally.
        Advisor memoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();
        return chatClientBuilder
                .defaultTools(timeTools)
                .defaultAdvisors(List.of(
//                        loggerAdvisor,
                        memoryAdvisor
//                        tokenUsageAdvisor
                ))
                .build();
    }
}