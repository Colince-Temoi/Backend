package com.get_tt_right.ai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

/** On top of this, I mentioned the required annotations. But before that, I want to create a separate ChatClientBean - timeChatClient - for this controller alone. Check TimeChatClientConfig class for more details.
 *Next, I am building a new rest API "/local-time" - check it out for more details.
 * */
@RestController
@RequestMapping("/api/tools")
public class TimeController {

    private final ChatClient chatClient;

//    Controller Dependency Injection. Like this our TimeController class is having the right dependency of ChatClient.
    public TimeController(@Qualifier("timeChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /** This is a simple Rest API where based upon the end user message it is going to forward the request to the LLM and whatever LLM response the same it is going to return as an output. The path of this rest API is local-time and the method name is localTime. I have not configured any system prompt. That means right now with this Rest API, I should be able to ask any questions to my LLM model but let's try to restrict our question to only related to the current time.
     *
     * */
    @GetMapping("/local-time")
    public ResponseEntity<String> localTime(@RequestHeader("username") String username,
            @RequestParam("message") String message) {
        String answer = chatClient.prompt()
                .advisors(a -> a.param(CONVERSATION_ID, username))
                .user(message)
                .call().content();
        return ResponseEntity.ok(answer);
    }
}