package com.get_tt_right.springaitesting.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatClient chatClient;

    @Value("classpath:/promptTemplates/hrPolicy.st")
    Resource hrPolicyTemplate;

    public ChatController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }

    /** Here,I'm simply passing whatever prompt that I'm receiving to the LLM model by using the ChatClient bean.
     * That bean is created inside the constructor of this class above. So, basically by invoking this chat REST API, we should be able to ask any kind of questions to the LLM model.
     * */
    @GetMapping("/chat")
    public String chat(@RequestParam("message") String message) {
        return chatClient.prompt().user(message)
                .call().content();
    }

    /** Coming to this second REST API, which has a path "/prompt-stuffing", to this path, we are trying to provide a system message by loading the data present inside this HR policy template.
     * So, there is a template available inside the resources folder with the name hrPolicy.st. Inside this file, I have given some HR policy related data. By using the same, the LLM model will try to respond to the questions that I'm forwarding to this REST API path.
     * Basically this second REST API, it is going to act as a RAG scenario where we are trying to provide enough context details to the LLM model to answer a given question.
     * */
    @GetMapping("/prompt-stuffing")
    public String promptStuffing(@RequestParam("message") String message) {
        return chatClient
                .prompt().system(hrPolicyTemplate)
                .user(message)
                .call().content();
    }

}
