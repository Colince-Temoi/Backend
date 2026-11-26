package com.get_tt_right.ai.config;

import com.get_tt_right.ai.advisors.TokenUsageAuditAdvisor;
import org.springframework.ai.chat.client.ChatClientBuilderCustomizer;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** On top of this class I'm going to mention @Configuration annotation. Now inside this class, I'm going to create a beans of type ChatClientBuilderCustomizer. The 1st one is loggerAdvisor(), 2nd  auditAdvisor(). Like this the methods will act as the bean names.
 * You may have a question, why did you create two different methods for each advisor instead of one? Like you should have simply passed the object of TokenUsageAuditAdvisor inside the very first method itself as this method#defaultAdvisors(), it is capable of accepting any number of advisors. Reason: I have not done that intentionally because I want to bring modularity inside my chat client related configurations.
 * So this way, if I have 10 different advisors that I'm planning to use inside my application, I can create the beans/methods for all of them and write similar code. Once I created this kind of methods/beans, on top of these methods, now I have an option to use a Spring Boot annotation with the name ConditionalOnProperty. With this, what I'm telling to the Spring AI framework is, inject this TokenUsageAuditAdvisor or SimpleLoggerAdvisor or any other bean that we will have defined inside this ChatClientBuilderCustomizerConfig class and added this annotation, into my ChatClient beans only if this property is present inside my application.properties with a value as true.
 * In case if the value is false, then my TokenUsageAuditAdvisor will never be available as part of the ChatClientBuilderCustomizer and with that, what is the advantage that I'm getting? I'm getting a flexibility to control the customizations that I can pass to the ChatClient beans based upon properties or based upon environment values. Maybe inside a lower environment, I don't have a requirement to track my token usage because I might be using some local LLM model deployed in my own infrastructure. Under such scenarios, I can simply pass false value to this property. I know you have some questions. Let me show you the power of these customizations. Before that, I need to create this property inside application.properties file with the value as true.
 * Now I can go to all the places where I'm trying to create that ChatClient beans. - you can check respective docstrings of them out.
 * */
@Configuration
public class ChatClientBuilderCustomizerConfig {

    /**The method name can be anything - make it meaningful. Since ChatClientBuilderCustomizer is a functional interface, it is going to accept whatever customizers of ChatClient we want to provide in the form of lambda expression.
     * So,we need to write a lambda expression matching with the abstract method/rule that is present inside this ChatClientBuilderCustomizer functional interface. We're going to receive ChatClientBuilder object by using the same, we need to perform the customizations.
     * From this method, I'm going to return a lambda expression that accept ChatClientBuilder as an input. By using the same builder, I can invoke all the methods that are supported by ChatClientBuilder like defaultTools(), defaultAdvisors(). For my requirement, I'm  invoking defaultAdvisors() and to this I'm going to pass the object of SimpleLoggerAdvisor.
     * */
    @Bean
    ChatClientBuilderCustomizer loggerAdvisor(){
        return (chatBuilder)->
            chatBuilder.defaultAdvisors(new SimpleLoggerAdvisor());
    }

    @Bean
    @ConditionalOnProperty(name="audit.token-usage.enabled", havingValue = "true")
    ChatClientBuilderCustomizer auditAdvisor(){
        return (chatBuilder)->
                chatBuilder.defaultAdvisors(new TokenUsageAuditAdvisor());
    }
}
