package com.get_tt_right.mcpelicitation.util;

import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.mcp.annotation.McpSampling;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
/** This class is responsible to handle the sampling request that is coming from the MCP server tool. On top of this class, first, let me mention @Component annotation, followed by we need to define a method that will handle the sampling request. Check it out below for details.
 * */
/**
 * Handles MCP <b>sampling</b> requests. When a tool on the MCP server calls
 * {@code ctx.sample(...)}, the server forwards a {@link McpSchema.CreateMessageRequest}
 * to this client. We run the requested completion against our own LLM and return the
 * result, giving the server LLM access without it needing its own API key.
 * <p>
 * IMPORTANT: we inject the low-level {@link ChatModel} and NOT a {@code ChatClient}.
 * A {@code ChatClient} is wired up with the MCP tool callbacks, so using it here could
 * trigger another tool call that issues yet another sampling request -> infinite loop.
 */
@Component
public class HelpDeskSamplingProvider {

    private static final Logger LOGGER = LoggerFactory.getLogger(HelpDeskSamplingProvider.class); // I'm trying to create a logger variable because I want to perform some logging.

    /**Next I'm trying to inject the bean of ChatModel into this class. Since the client application is using OpenAI dependency, this chat model, it is going to represent the OpenAI chat model.
     * If you open/navigate to this ChatModel, as of now, we will have only a single implementation class as you can visualize, which is OpenAiChatModel. The same is going to be leveraged inside this class to forward the request to the LLM model. Here you may have a question, JJ, why are you not using ChatClient bean?
     * There is a valid reason. If I use the ChatClient bean as a dependency to forward the request to the LLM model, my ChatClient bean, they're going to have access to my MCP server tools. And with that, there is a very good chance, even the sampling request may go to the tool and from the tool again, the sampling request may come back to this sampling provider. With that, we will end up creating an infinite loop. To avoid that infinite loop, I will leverage the chat model to forward the sampling request directly to the LLM model. When we do the communication directly by using chat model, the framework will not be aware about any of the MCP server tools. With this ex[planation you should now be crisp clear.
     * */
    private final ChatModel chatModel;

    public HelpDeskSamplingProvider(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /** Next, I have created a method with the name handleSamplingRequest(). On top of this method, we need to add an annotation. Can you guess what is that annotation? Yes, it is @McpSampling haha! with the clients as "get_tt_right". So this method, it should accept the request by using CreateMessageRequest. This class, it is always going to represent the input request that we are getting from the sampling, whereas the response of the sampling should send by using CreateMessageResult.
     * First we are logging, we received so-and-so system prompt by simply invoking systemPrompt method against to this request object. The same system prompt, I will try to add to the messages list object.
     * */
    @McpSampling(clients = "get_tt_right")
    public McpSchema.CreateMessageResult handleSamplingRequest(McpSchema.CreateMessageRequest request) {
        LOGGER.info("Received MCP sampling request from server. System prompt: {}", request.systemPrompt());

        // Translate the MCP sampling messages into Spring AI prompt messages.
        List<Message> messages = new ArrayList<>();//At the starting, this list messages object will be empty. All the system prompt and the user prompt messages I'm going to add into this list based upon the data present inside the request.
//        Using this if condition, I'm checking whether the system prompt is not null and if the system prompt is not blank, if yes, then I'm simply adding a system message object into this messages list object.
//        We know system messages "SystemMessage", they represent the system prompt.
        if (request.systemPrompt() != null && !request.systemPrompt().isBlank()) {
            messages.add(new SystemMessage(request.systemPrompt()));
        }
//        Next by using the same request object, I'm invoking messages method and this method, it is going to give me list of messages that are sent by my MCP server as part of sampling request. Each of these messages I'm going to stream and during the filtering logic, I'm going to simply look whether the input to message role name is "USER" and if the message content is instance of "TextContent", then I'm going to allow the filtering.
//        After the filter, during the map execution, I'm going to retrieve the message content by invoking that text() method that is available under this TextContent class. In our scenario, we're going to receive only a single user message if you go to the help desk tools inside mcp server remote appn you can be able to visualize this. There, whatever ticket data that we built, the same we are trying to send when we are invoking the sample() method. So there, by invoking the method#message(), I'm passing a single message. The same, is trying to reach you here by using these filter and map condition.
//        Whatever user text that we received from this logic, the same I'm trying to convert that into a user message by using this UserMessage constructor. The same I'm trying to add to the messages list.
        String userText = request.messages().stream()
                .filter(m -> m.content() instanceof McpSchema.TextContent
                        && m.role().name().equalsIgnoreCase(McpSchema.Role.USER.name()))
                .map(m -> ((McpSchema.TextContent) m.content()).text())
                .collect(Collectors.joining("\n"));
        messages.add(new UserMessage(userText));

        // Call the LLM directly via ChatModel to avoid re-triggering MCP tools.
//        So all the messages that we received like SystemMessage and UserMessage by using them, I will try to build a prompt object because the call() method of the chat model, it is going to accept only the Prompt object here to the constructor of Prompt I'm simply passing the messages.
//        So at this line of code, when the Prompt object is passed to the call() method, the actual LLM invocation is going to happen on the client side as part of the sampling request. And whatever LLM responded back the same we are going to forward to the MCP server tool. So first I'm checking whether the response.getResult() is null.
//        If yes, I'm going to throw this IllegalStateException. Otherwise, I'll try to retrieve the actual response generated by the LLM model by invoking response.getResult().getOutput().getText().
        ChatResponse response = chatModel.call(new Prompt(messages));
        if (response.getResult() == null) {
            throw new IllegalStateException("LLM returned no result for the MCP sampling request");
        }
        String generatedText = Objects.requireNonNullElse(response.getResult().getOutput().getText(), "");
        String model = response.getMetadata().getModel(); // Along with the generated output. I'm also going to check what is the model that helped me in handling my sampling request. The model details I can get by using these response.getMetadata().getModel().
        LOGGER.info("LLM produced sampling response using model '{}': {}", model, generatedText);
// And towards the end, I need to send the sampling response by using the object of CreateMessageResult. So inside the CreateMessageResult, we have a builder() method, which is going to accept three input parameters. What is the role? What is the text content? And what is the model that we have used as part of the sampling request? You can navigate to it and see. The role here I'm mentioning assistant because whatever output generated by the LLM model, it is going to be leveraged by the tool on the MCP server side. That's why I need to mention assistant role here, followed by generated text from the LLM model and the model details. And towards the end, I need to invoke the build() method, which is going to return the object of CreateMessageResult.
//        The same is what we are trying to catch there in our tool logic. Here, we are simply invoking this builder() method. And to this method as a second input, we're simply passing the generated text, which is a String object. But behind the scenes, it is going to be converted into a TextContent object. If you navigate to this builder method you will see some other builder() method/logic i.e.,return builder(role, TextContent.builder(textContent).build(), model); That's why, in order to really get the actual content, we should always leverage the text() method that is available under this TextContent.
        return McpSchema.CreateMessageResult.builder(McpSchema.Role.ASSISTANT,generatedText,model)
                .build();
    }
}