package com.get_tt_right.mcpclient.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.*;

/** All this code you are already familiar with it.
 * I am trying to inject a Bean of ChatClient into this class as a dependency. By using the ChatClient.Builder, I'm trying to invoke the default advisors to this. I'm passing the object of SimpleLoggingAdvisor. And towards the end, I'm invoking the build method, which is going to give me a Bean of ChatClient. The same I'm trying to assign to the variable - chatClient. Next, we have a REST API with the path chat. Check it out.
 *To inject tools exposed by an MCP server, we need to use a bean of type ToolCallbackProvider. It is an interface which if you open, you will visualize that, "It is going to provide that tool callback instances for tools defined in different sources." When they say different sources, they are referring to the tools defined inside the MCP server. Behind the scenes, Spring AI framework is going to do all the heavy lifting and read those tools details from the MCP server. The bean of this interface implementation, we are trying to inject as a dependency into this controller.
 *Once this bean is injected into this controller, we need to invoke a method with the name defaultTools(). To this defaultTools() method, we need to pass that ToolCallbackProvider bean that we have injected into the constructor. Don't try to invoke this defaultToolCallbacks() because it is deprecated. Developers used to leverage this defaultToolCallbacks() method to pass the bean of ToolCallbackProvider, but that is deprecated. Right now, the recommendation is to leverage always defaultTools(), both to provide the tools details and ToolCallbackProvider.
 * */
@RestController
@RequestMapping("/api")
public class MCPClientController {

    private  final ChatClient chatClient;

    public MCPClientController(ChatClient.Builder chatClientBuilder
            ,ToolCallbackProvider toolCallbackProvider
    ) {
        this.chatClient = chatClientBuilder
                .defaultTools(toolCallbackProvider) // With this, what is going to happen behind the scenes? When my MCP client application is starting, behind the scenes, all the tools that are being exposed by my MCP server will be fed to the LLM model because when we are interacting with the LLM model, we're going to use this chat client bean.
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }

    /**This is a simple REST API. I'm not doing any fancy thing. We're not using any chat memory or tools invocation. For now, this should be fine. Whenever an end user invoking this REST API, whatever question that he sent will be forwarded to the LLM model. And once the LLM model provides a response, the same will be returned to the end user. There is nothing fancy happening here.
     *Building an MCP Server using STDIO contd:
     * -----------------------------------------
     * Inside this class, we're simply passing whatever message that we receive from the end user to the LLM model. But how will my LLM model know the username details so that the same username details, it can provide as an input to the tool invocation? To make this work end to end, we need to make sure that our REST API, it is accepting a header with the name username.
     * Just before this @RequestParam, I'm trying to accept another method input value by using @RequestHeader, the value will be username. And I'm trying to set required as false. The reason I'm setting this as an optional is, in case if you want to test other integrations like GitHub MCP server integration and filesystem, MCP server integration, under such scenarios, this username is not required, but for our own custom MCP server testing, this username input will be mandatory. Though it is marked as optional, please make sure you are passing this username details while you are trying to send the prompt, which is going to invoke the tools exposed by our custom MCP server.
     * So this username, I'm going to add/append to the message that is provided by the end user as can be visualized below. Simply I'm going to append a string to this message saying that my username is so-and-so value. So this value I'm going to receive from the request header. So let me save this. Do the build. Once the build is completed, we can restart or start our MCP client application. We don't have to do anything on the MCP server. Behind the scenes, this client application, it is going to start the MCP server based upon the instructions that we have given inside the mcp-servers.json file. So, to make this entire thing works, you need to make sure the Java is installed inside your system and all these Java path details and the jar path, everything should be correct.
     * Even if one of the path details are wrong, the integration between our MCP client and the MCP server is not going to work. Let me ask the same question, "who are you and how you can help me?" It will give you some details and if you review the for example in my case I visualized part of the respons stating, "....Integrated with tools that let me read and write files, interact with GitHub repos, and create or check support tickets — but I only run those when you ask....GitHub & support workflows (if you want): create issues/PRs, add comments, check ticket status, etc....." This is the point which confirms that the integration is working. Also as part of the response it has something related to GitHub, it also highlighted about files all a proof that the integration with our MCP servers (Both pre-define and cuustom) is working as expected.
     * Now, Let me give a message. "I am not able to access my cabin, the access card is not working." So this is the message. We know this message will result in invoking a tool exposed by our custom MCP server. That's why we need to make sure we are passing a request to header with the key name as username. Let me mention the value as JJ25 with this header and message. If I click on the send button behind the scenes, the LLM model, it is going to give instructions to the Spring AI application to invoke the tool that we have exposed. That's why we got a response saying that a support ticket has been created successfully for you regarding the issue with your access card. The ticket number is 9. You will be notified once there is an update. - like this you will get a response along such lines. Now let me test the other tool as well. I'm simply asking what is the status of my ticket. To this also, I'm passing the username as JJ25.
     * For this, we should get the response with two different ticket details. This ticket ID 8 we created by using the MCP inspector UI. Now coming to the ticket ID 9, this we just now created by using this Postman.  
     * */
    @GetMapping("/chat")
    public String chat(
            @RequestHeader(value = "username",required = false) String username,
            @RequestParam("message") String message) {
//        return chatClient.prompt().user(message)
        return chatClient.prompt().user(message+ " My username is " + username)
                .call().content();
    }

}