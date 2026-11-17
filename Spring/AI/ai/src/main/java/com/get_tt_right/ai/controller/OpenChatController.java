package com.get_tt_right.ai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**First mention a couple of annotations related to REST API. By using the constructor injection, I'm trying to do the auto wiring. So here I have mentioned the qualifier name, which is openChatClient.
 *Next I need to define a REST API method#chat - check it out for more details.
 *
 * */
@RestController
@RequestMapping("/api")
public class OpenChatController {

    private final ChatClient openAiChatClient;

    public OpenChatController(@Qualifier("openChatClient") ChatClient openAiChatClient) {
        this.openAiChatClient = openAiChatClient;
    }

    /**This REST API method is a very simple one. So whatever message that we receive from end user, we are going to pass to the LLM model and the response we are going to return as an output.
     * Let me save all these changes to the build followed by, I'm going to start my application.
     * */
    @GetMapping("/open-chat")
    public String chat(@RequestParam("message") String message) {
        return openAiChatClient
                .prompt()
                .user(message)
                .call().content();
    }


}