package com.get_tt_right.ai.config;

import com.get_tt_right.ai.advisors.TokenUsageAuditAdvisor;
import com.get_tt_right.ai.tools.HelpDeskTools;
import com.get_tt_right.ai.tools.TimeTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.ToolCallingAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.tool.execution.DefaultToolExecutionExceptionProcessor;
import org.springframework.ai.tool.execution.ToolExecutionExceptionProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.util.List;

/**The reason why I'm creating a separate ChatClient Bean for the HelpDesk is I want to provide a separate system prompt message for this scenario alone. That's why I'm making sure that I'm building a separate ChatClient Bean. The bean name I'll try to mention it as helpDeskChatClient.
 * **/
@Configuration
public class HelpDeskChatClientConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger(HelpDeskChatClientConfig.class);

//    Reading the message from this file into the Java class by using @Value annotation and storing it into a Secondary attribute of type Resource.
    @Value("classpath:/promptTemplates/helpDeskSystemPromptTemplate.st")
    Resource systemPromptTemplate;

    /** Inside this bean we are injecting the beans of OpenAiChatModel, ChatMemory, and TimeTools.
     * This TimeTools we are passing under the defaultTools. But whatever new tools that we are going to build to perform the database interactions, those tools I'm going to pass directly by using the tools method in the specific REST API method(s) that we are going to build - this is while we are prompting the message to the LLM model from the controller class specific REST API method(s).
     * To this bean also, I am adding a new system message to provide. To achieve I am creating a prompt template - helpDeskSystemPromptTemplate - under the resources >> promptTemplates folder. Inside this template file I'm trying to provide the system message.- You can read it to gain crisp clarity on wat we are trying to achieve. Basically, with this system message I'm giving clear instructions to the LLM model that it can try to offer creating new tickets or fetching the status of the existing helpdesk tickets along with the other instructions.
     * We are injecting the system prompt into the HelpDeskChatClientConfig as can be seen. Then we are passing the systemPromptTemplate variable as an input to the defaultSystem() method.
     *
     * Graceful Failure - Customizing Tool Error Response inside Spring AI.
     * -----------------------------------------------------------------------
     * In Spring AI 2.0 the tool-calling loop runs inside a ToolCallingAdvisor at the ChatClient layer, not inside the ChatModel. When we create a ChatClient with ChatClient.builder(model), that advisor builds its own ToolCallingManager with a default DefaultToolExecutionExceptionProcessor, where alwaysThrow is false. Because of this, our custom ToolExecutionExceptionProcessor bean is ignored and the tool exception is sent back to the LLM as text, which is why we kept getting the friendly reply instead of the 500.
     * To fix this, I'm injecting the Spring-managed ToolCallingManager into this bean. That manager is wired with our ToolExecutionExceptionProcessor bean. Then I'm creating a ToolCallingAdvisor with ToolCallingAdvisor.builder() and passing this manager through toolCallingManager(). Finally, the advisor is added along with the other advisors in defaultAdvisors().
     * With this in place, the processor bean decides how tool errors are handled. If it is created with true, the exception is thrown back to the client and we get a 500. If the bean is absent or created with false, the exception details go to the LLM and it replies gracefully, which is the recommended default.
     * I confirmed this by putting a breakpoint inside DefaultToolExecutionExceptionProcessor#process and checking the call stack. The same advisor setup needs to be applied to any other ChatClient bean where we want this behaviour.
     * But this should not worry you that much unless the business requires you to. So, I am commenting out these changes that we have discussed.
     * */
    @Bean("helpDeskChatClient")
    public ChatClient chatClient(OpenAiChatModel openAiChatModel
                                 , ChatMemory chatMemory
                                 , TimeTools timeTools
//                                , ToolCallingManager toolCallingManager
                                ) {
        ChatClient.Builder chatClientBuilder = ChatClient.builder(openAiChatModel);

//        Advisor toolAdvisor = ToolCallingAdvisor.builder()
//                .toolCallingManager(toolCallingManager)
//                .build();

//        Advisor loggerAdvisor = new SimpleLoggerAdvisor(); // This is a duplicate as we have already injected the respective advisor globally.
//        Advisor tokenUsageAdvisor = new TokenUsageAuditAdvisor(); // This is a duplicate as we have already injected the respective advisor globally.
        Advisor memoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();
        return chatClientBuilder
                .defaultSystem(systemPromptTemplate)
                .defaultTools(timeTools)
                .defaultAdvisors(List.of(
//                        loggerAdvisor,
                        memoryAdvisor
//                        ,toolAdvisor
//                        tokenUsageAdvisor
                ))
                .build();
    }

    /**Inside this method I need to create an object of this interface implementation which is DefaultToolExecutionExceptionProcessor. If you open the interface yoy should be able to visualize this when you click on the f(x).
     * To its constructor I'm going to pass true. You can try to open that constructor and visualize what it does. So here this boolean indicates whether we want to throw the exception arising inside any tool we have defined back to the client or not.
     * Note: in Spring AI 2.0, this bean alone is not enough for the exception to reach the client. Check the docstring on the helpDeskChatClient bean for the reason and the workaround.
     * But this should not worry you that much unless the business requires you to.
     * */
//    @Bean
//    ToolExecutionExceptionProcessor toolExecutionExceptionProcessor() {
//        return new DefaultToolExecutionExceptionProcessor(true);
//    }



}