package com.get_tt_right.ai.controller;

import com.get_tt_right.ai.tools.HelpDeskTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** I am mentioning the below annotations. Next, I'm going to inject the ChatClientBean and HelpDeskTools into this class
 * Let me create a new rest API inside this class. The rest API is going to have a path "help-desk" of type @GetMapping. Check it out for details.
 * */
import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

@RestController
@RequestMapping("/api/tools")
public class HelpDeskController {

    private final ChatClient chatClient;
    private final HelpDeskTools helpDeskTools;

    /**So the ChatClientBean with the bean name helpDeskChatClient I'm trying to inject by using this @Qualifier annotation. And since we have defined the tools inside this class - HelpDeskTools, the same I'm trying to inject also into this controller class.
     * */
    public HelpDeskController(@Qualifier("helpDeskChatClient") ChatClient chatClient,
            HelpDeskTools helpDeskTools) {
        this.chatClient = chatClient;
        this.helpDeskTools = helpDeskTools;
    }

    /**It is going to accept username under the request header and the message as a @RequestParam. Here most of the logic you are aware, but two important information that I want to highlight is this tools method. Here by invoking this tools method, I'm trying to pass the bean of helpDeskTools. So this is how you can inject the tools which are specific to a Rest API.
     * While you are trying to send the prompt data to the LLM model.After the tools I am fluently invoking toolContext() method. To this method, I can pass a hash map as an input. Inside the hash map, I stored only a single key and value. The key is username and the value is whatever username that I receive under this request header. The same toolContext details we are trying to access inside these HelpDeskTools class as we visualized.
     * So here also I have mentioned the same key name which is "username". So, this is how you can populate the extra information inside that toolContext. And the same can be leveraged while you are executing the actual tools based upon the instructions from the LLM model. Sometimes LLM models, they may not be capable of sending the information that you are looking, like sessionId. In all these kind of scenarios, you can happily leverage the toolContext.
     * */
    @GetMapping("/help-desk")
    public ResponseEntity<String> helpDesk(@RequestHeader("username") String username,
            @RequestParam("message") String message) {
        String answer = chatClient.prompt()
                .advisors(a -> a.param(CONVERSATION_ID, username))
                .user(message)
                .tools(helpDeskTools)
                .toolContext(Map.of("username", username))
                .call().content();
        return ResponseEntity.ok(answer);
    }
}