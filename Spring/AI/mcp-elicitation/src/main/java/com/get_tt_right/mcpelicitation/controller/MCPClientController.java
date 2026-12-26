package com.get_tt_right.mcpelicitation.controller;

import com.get_tt_right.mcpelicitation.util.ToolUtil;
import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** All this code you are already familiar with it.
 * I am trying to inject a Bean of ChatClient into this class as a dependency. By using the ChatClient.Builder, I'm trying to invoke the default advisors to this. I'm passing the object of SimpleLoggingAdvisor. And towards the end, I'm invoking the build method, which is going to give me a Bean of ChatClient. The same I'm trying to assign to the variable - chatClient. Next, we have a REST API with the path chat. Check it out.
 *To inject tools exposed by an MCP server, we need to use a bean of type ToolCallbackProvider. It is an interface which if you open, you will visualize that, "It is going to provide that tool callback instances for tools defined in different sources." When they say different sources, they are referring to the tools defined inside the MCP server. Behind the scenes, Spring AI framework is going to do all the heavy lifting and read those tools details from the MCP server. The bean of this interface implementation, we are trying to inject as a dependency into this controller.
 *Once this bean is injected into this controller, we need to invoke a method with the name defaultTools(). To this defaultTools() method, we need to pass that ToolCallbackProvider bean that we have injected into the constructor. Don't try to invoke this defaultToolCallbacks() because it is deprecated. Developers used to leverage this defaultToolCallbacks() method to pass the bean of ToolCallbackProvider, but that is deprecated. Right now, the recommendation is to leverage always defaultTools(), both to provide the tools details and ToolCallbackProvider.
 *
 * Filtering tools dynamically at request level.
 * ----------------------------------------------
 * As of now, whatever MCP tools that the mcp-client-application is trying to expose to the LLM model, we are trying to inject them to the chat client bean by using this method#defaultTools of ChatClient.Builder and passing/injecting ToolCallbackProvider bean. So by the time this injection is happening, the logic that we have written inside the McpServerToolFilter class will be executed. Only the filtered tools will be injected into the chatClient bean. But with this, what is the problem that we face? All the REST APIs or all the places where this chat client bean is being used, inside all of them, ONLY all the 13 tools that passed the filtering logic will be fed to the LLM model. We don't want that to happen. We want the filtering should happen at the request level. So that's why what I'll do is I will comment this defaultTools method invocation that we have done. Similarly, I don't need this ToolCallbackProvider bean as well - so comment it also for your future reference.
 * Instead of injecting this ToolCallbackProvider this time, what I'll do is I'll try to inject the list of mcp-client-connection details into the controller class. Nothing but List<McpSyncClient> mcpClients; Since our mcp-client application is connected to multiple MCP servers, we are going to have list of client-connection objects. The same I'm trying to inject as a bean into this class. So to the constructor of this controller, I'm passing the mcp-clients connection objects as a dependency. By the time this constructor is being executed, the Spring AI framework, it is going to inject the required mcp-client connection objects list into this constructor. Next, by using this mcp-clients connection objects details, I should be able to do the filtering at the request level or at the scenario level. Let's imagine this REST API i.e., "/chat" is handling only a single scenario, which is always getting the status of a ticket for a given username. With that, it is very obvious when we are sending the prompt to the LLM model using the chat client, it will be a wise decision to expose only a single MCP tool to the LLM model, which is going to help my LLM model to retrieve the status of a ticket for a given username. So that's what we are going to implement by the end of this session.
 * First, what I'll do is I'm going to write a util logic. So this logic, I'll keep it in a separate class so that this common logic can be leveraged by multiple REST API methods. The class name, I'll keep it as ToolUtil. This name can be anything. Check it out for more details.
 *
 *  MCP Sampling - Let your MCP Server Tool Borrow the Client's brain
 *  ------------------------------------------------------------------
 *  Here as of now, we have a simple REST API, which is going to accept the username and a user message. I can leverage this REST API to test this entire MCP sampling. But instead of that, I want to build a new REST API so that in the future, whenever I want to test the MCP sampling, I'm going to simply rely on this new REST API. The REST API path is summarize-tickets. Check it out for details.
 *  */
@RestController
@RequestMapping("/api")
public class MCPClientController {

    private  final ChatClient chatClient;
    private final List<McpSyncClient> mcpClients; // Since our mcp-client application is connected to multiple MCP servers, we are going to have list of client-connection objects. The same I'm trying to inject as a bean into this class.

    public MCPClientController(ChatClient.Builder chatClientBuilder
                               ,List<McpSyncClient> mcpClients
            /*,ToolCallbackProvider toolCallbackProvider*/
    ) {
        this.chatClient = chatClientBuilder
                /*.defaultTools(toolCallbackProvider)*/ // With this, what is going to happen behind the scenes? When my MCP client application is starting, behind the scenes, all the tools that are being exposed by my MCP server will be fed to the LLM model because when we are interacting with the LLM model, we're going to use this chat client bean.
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
        this.mcpClients = mcpClients;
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
     *
     * Filtering tools dynamically at request level.
     * ---------------------------------------------
     * What I'll do is just at the very first line of the method/API, I'm going to invoke the ToolUtil and whatever static method that we have written inside this method#selectToolsFor. I'm passing these mcpClients bean that we have injected inside the constructor followed by the MCP server name i.e., "helpdesk-mcp-server" - This is the MCP server name that we have given to our MCP server. Followed by for the tool name, I'm providing the null value, but if required, I can give that specific tool name as well. Let me go to the class HelpdeskTools. In my case, I don't need this createTicket tool for this REST API. That's why I can simply pass this "getTicketStatus" tool as an input. So, if I go to the controller here, instead of "null", if I simply mention "getTicketStatus", then only one tool will be exposed by the framework, which is coming from "helpdesk-mcp-server" MCP server. If I pass null value here, then all the tools that are being exposed by "helpdesk-mcp-server" MCP server will be fed to the LLM model. For now, I'll go with the "null" because I just wanted to show you even the "null" scenario is also going to work.
     * But for your real enterprise scenario, if you know a given scenario requires only a given tool, then you can pass the exact tool name as well. But if the scenario requires multiple tools from a given single MCP server, then you can simply pass the MCP server name, but not the tool name. So that's what we are doing here. So the output from this method, we know it's an array of tool callbacks, which represents all the tools that we want to expose to the LLM model. So just after these user() method, this time, what I'll do is I'll fluently invoke the tools() method to which I will pass these "toolCallbacks" variable that I have here. These are the only changes that we needed to make. From next time onwards, If I have a scenario where I want to filter list of tools in a different scenario or in a different REST API, I can simply leverage the static method#selectToolsFor that I have defined inside that ToolUtil.
     *
     * MCP Tool Progress - A Delivery tracker for your tools.
     * ------------------------------------------------------
     * Here, while we are sending the request to the LLM model, after the method#tools, I'm going to invoke the toolContext method. To this method, I'm passing context data by using a map object. The key has to be "progressToken". Don't try to change this key value, because if you open the ProgressNotification class here, the framework is always expecting the progress token by using the highlighted key. The same, we need to pass it here to this key.
     * I'm passing a random UUID value by using this piece of logic. With the help of this logic, I'm going to generate a unique identifier for each request that my client application is sending to the MCP server. In real enterprise applications, based upon your business requirements, you can change this progress token to some username or user email or some customer mobile number - whatvere will be unique for each request. It's up to you, but please make sure that multiple requests at the same time should not have same progress token value. Otherwise, you cannot differentiate to which request a given progress belongs to. So these are the only changes that we have to do inside the controller. Now on the client side, we should also build a listener or a handler, which is going to listen for the server notifications that are coming. So just like how we built an utility class "HelpDeskLogBridge" to handle the MCP logging, very similarly this time, I'm going to create one more class with the name HelpdeskToolProgressListener.  Check it out for details.
     * Let me save all these changes. Do the build. Once the build is completed, I will start both my MCP server and MCP client applications. From the Postman, I'm trying to invoke this REST API. Let me mention the username as JJ51. If I click on the send button, we know we're going to get the response after at least 10+ seconds. Meanwhile, the progress notifications are being shared back to my client application. So finally, after some seconds i.e.24 in my case, I got the response. Let's check whether the MCP client application console logs has progress notification details by searching against the class name "HelpDeskToolProgressListener". Yes they are there!! As you can see, first, we received 0% update for a given progress ID. And this is the message that MCP server sent. Next, if I keep scrolling, I have 10%, 20%, 30%, 40% and so on. I hope you're crips clear with all the changes that we have done around the MCP tool progress. I have also done a quick refernce documentation in our beautiful slide which you can check out.
     *
     *
     * */
    @GetMapping("/chat")
    public String chat(
            @RequestHeader(value = "username",required = false) String username,
            @RequestParam("message") String message) {
//        return chatClient.prompt().user(message)
        // filter by MCP server name (connection name) and tool name
        ToolCallback[] toolCallbacks = ToolUtil.selectToolsFor(mcpClients, "helpdesk-mcp-server", null);
        return chatClient.prompt().user(message+ " My username is " + username)
                .tools(toolCallbacks)
                .toolContext(Map.of("progressToken", UUID.randomUUID().toString()))
                .call()
                .content();
    }

    /**This REST API method, it is only going to expect the username from the client applications who are trying to invoke this API. There is no need of any prompt here. And this username should present under the request header.
     * So first by using these MCP tool filtering logic, I'm trying to filter the tools related to helpdesk MCP server. So this is MCP tool filtering, which you already know and we have discussed with crisp clarity and detail.
     * So once the tools are filtered, the same I'm trying to pass to the tools method, and I'm also trying to pass the progress token related details as well, because I want to leverage MCP progress for this API as well. By invoking the user() method, I'm simply sending a prompt, "summarize all of my support tickets my username is so-and-so value." So with this, what is going to happen, MCP client applications, when it forwarded this request to the LLM model, the LLM model will decide which MCP server tool that it has to invoke.
     * Once a request is forwarded to the tool inside the tool logic, we are doing the MCP sampling. So once the MCP sampling generates a final response, the same is going to be sent back to the client application. When my client application receives the final response from the tool, I don't want my MCP client again to summarize the response received from the tool, because it's already summarized in a very good manner by leveraging the LLM. So that's why here, to stop that further summarizing or optimizing on the client side before sending the final response to the user, what I have done is I'm providing this system prompt.
     * I'm telling to the MCP client application, you just invoke the summarize tickets tool. When the tool already returns a complete customer ready summary that was generated for this exact request, return that tool output to the user exactly as is. Don't reformat, don't shorten, don't expand or rephrase or add any commentary of your own. Your reply must be the verbatim tool response and nothing else.
     * */
    /**
     * Dedicated endpoint for the MCP sampling demo. We still let the chat LLM drive: it sees
     * the {@code summarizeTickets} tool and decides to call it. That tool runs on the server,
     * which then calls back into this client's {@code @McpSampling} handler to generate the
     * natural-language summary. The controller never invokes the tool directly.
     */
    @GetMapping("/summarize-tickets")
    public String summarizeTickets(@RequestHeader("username") String username) {
        ToolCallback[] toolCallbacks = ToolUtil.selectToolsFor(mcpClients, "helpdesk-mcp-server", null);
        return chatClient.prompt()
                .system("""
                        You orchestrate the 'summarizeTickets' tool. The tool already returns a complete,
                        customer-ready summary that was generated for this exact request. Return that tool
                        output to the user EXACTLY as-is: do not rewrite, reformat, shorten, expand,
                        rephrase, or add any commentary of your own. Your reply must be the verbatim tool
                        response and nothing else.
                        """)
                .user("Summarize all of my support tickets. My username is " + username)
                .tools(toolCallbacks)
                .toolContext(Map.of("progressToken", UUID.randomUUID().toString()))
                .call().content();
    }

}