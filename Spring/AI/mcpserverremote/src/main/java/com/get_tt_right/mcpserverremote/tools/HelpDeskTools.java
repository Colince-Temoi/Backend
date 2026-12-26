package com.get_tt_right.mcpserverremote.tools;

import com.get_tt_right.mcpserverremote.entity.HelpDeskTicket;
import com.get_tt_right.mcpserverremote.model.TicketContactInfo;
import com.get_tt_right.mcpserverremote.model.TicketRequest;
import com.get_tt_right.mcpserverremote.service.HelpDeskTicketService;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.ai.mcp.annotation.context.StructuredElicitResult;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/** On top of this class as usual, we need to mention @Component annotation followed by @RequiredArgsConstructor. Next I'm going to mention a logger statement. Along with that, I'm also going to inject the HelpDeskTicketService bean into this class.Since we are using this @Lombok annotation, the constructor injection will be taken care behind the scenes.
 * First, let me create a method with the name createTicket. Check it out for more details. I'm also going to create another tool method,which is going to help the LLM model to retrieve the existing helpdesk tickets against a username. Check it out for details.
 *
 * Inside the Black Box, Streaming MCP server Logs into your Client.
 * ------------------------------------------------------------------
 * Here, let's imagine I want to push some log events to my MCP client applications from my one of the tool, which is getTicketStatus. As of now, this method, which is getTicketStatus, it is only having a single parameter with the name McpToolParam. After this first parameter, I'm going to accept one more parameter with the name McpSyncRequestContext. Let me mention the variable name as ctx. Using this context objects, the MCP servers, they can push the log events. So here, as of now, this MCP server, they are doing their own logging like fetching tickets for user username and found so-and-so tickets for a given user. So these are the logs that are going to be printed inside the MCP server console.
 * But the same, let's imagine we want to push onto the MCP client side as well. It's very simple! I just have to invoke a method like info(), debug(), error() based upon my requirement on top of the McpSyncRequestContext object as all the log levels are supported on it. For our example, I'm invoking the info() method. So these methods, they are going to simply accept the log message. So I just have to mention the complete message fetching tickets for user for so-and-so username. As can be visualized, So I can't use the string formatting here, I just have to do the string concatenation so that this entire log message will go as a single String object. That is the drill! So these are the only changes that you have to do on the server side. Of course, instead of info, you can push only the error events or warning events. It's up to you. You just have to change the log level.
 *  */
@Component
@RequiredArgsConstructor
public class HelpDeskTools {

    private static final Logger LOGGER = LoggerFactory.getLogger(HelpDeskTools.class);

    private final HelpDeskTicketService service;

    private static final String DEFAULT_PRIORITY = "MEDIUM";
    private static final String NO_PHONE_PROVIDED = "N/A";

    /**This method it is going to accept an input, That's why I need to mention @ToolParam annotation. To this annotation we need to mention required as true, since it is a default value I'm not mentioning. Coming to the description attribute, we can say something like; details to create a support ticket. After this annotation we need to mention that TicketRequest which is a class name using which we are going to accept the issue details from the LLM model. Inside the body we are going to write the logic of creating the ticket details into the database.
     * In order to create the ticket, we need two details - The first one is the object of TicketRequest, which we are going to receive from the LLM model. The other one is the username. We can ask the LLM also to populate this username, but instead we can use a concept to called ToolContext to get these username information. So that's why as a second input parameter to this create ticket method I'm going to mention ToolContext. This ToolContext is available inside the framework. The object of the ToolContext is not going to be populated by the LLM model. It is the framework which is going to populate the information into this ToolContext. When we are starting the conversation with the LLM model for the first time, we can populate some information into this ToolContext. The same information we can try to retrieve at later point of time when we are executing the logic inside the actions.
     * This is like a session inside web applications. I can store whatever information I want inside this ToolContext. The same I can retrieve during the tool execution. This gives an option to me to not rely on the LLM model for all kind of information. For example, here the username is one classic example. I don't want to rely on the LLM model to populate the username because if I can store that information somehow inside this ToolContext, the same I can retrieve during the tool execution as well. We're going to populate the information into this ToolContext from our controller class - you can check it out on how we did that. But before that, inside this method let's assume you're going to have some information around the username in this ToolContext object. The same I'll try to read with as can be visualized below. So from the ToolContext object I'm trying to invoke the getContext() method, from the getContext() I'm trying to invoke the get() method. To this get() method I'm passing the username as a key. So whatever value that we stored against this key, the same we are going to get. Since we are going to store the string value, that's what I'm trying to typecast here and catch with the variable name username here.
     * So this username and that ticketRequest object that we receive both of them I'm passing as an input to the createTicket method of the service object. And at last we are going to get the saved ticket details as an output from the service layer. Inside the saved ticket object, we are going to have the primary key ID value, the same value I'm trying to read with the getId() method and from this method I'm trying to return a string value saying that ticket number with so-and-so id created successfully for user with the so-and-so username. Since this method is going to act as a tool, we need to make sure we are mentioning @Tool annotation followed by name attribute which I am mentioning as "createTicket". Coming to the description, we need to make sure we are providing a detailed explanation about the tool. Let me mention the description as create the support ticket. You can try to be more descriptive as well if required.
     *
     * Bypass the model - returning tool results directly to the end-user.
     * --------------------------------------------------------------------
     * Whenever you set this returnDirect flag as true, whatever the output that is being returned from your tool will be directly sent back to the client application or to the end user. We need to use this configuration in the scenarios where when the tool generates a final and a human-readable message, you don't want the model to alter, summarize, or continue the reasoning after the tool execution or in the scenario where you want to reduce latency by skipping the post-processing steps on the LLM model.
     * So here, whatever statement that I'm trying to prepare as part of that tool output, it is also going to make sense to the end user. That is why there is no harm sending directly this as an output to the postman or to the end user. Let's try to make this configuration and see a demo. Against to this @Tool annotation just like how we are populating the name and description properties in the similar lines we can also invoke a flag/attribute with a name returnDirect. By default,/implicitly, it is going to have the false as a value. Let me set the same with the true value.
     * So from now onwards, whenever this tool is being invoked by the LLM model the output from that tool is not going to be sent to the LLM. Instead, the client application is going to receive the exact output as a response.
     *
     * MCP Elicitation - When your tool needs to ask before it acts.
     * -------------------------------------------------------------
     * As of now, whenever we are creating a helpdesk ticket inside the database, we're only populating the username issue status created at and ETA related fields - Check with the entity class HelpDeskTicket for more details and further changes. Next, here in my tools class Whenever we want to create a helpdesk ticket, we are trying to invoke this method#createTicket inside the service class. You can navigate into that and there we are going to make some few changes as well. Check that out. Next I'm going to create a new record class under the model package. The name of this class is TicketContactInfo. Let me create this class as a record. This record is going to have a couple of fields, priority and contactPhone. This record I'm going to use as part of the MCP elicitation process.
     * Back here in my tools logic, I am going to create 2 constant primary fields with the default priority and no phone provided value - Check them above. In case if the MCP elicitation process is failing due to actions like decline and cancel, then under those scenarios, I will try to leverage these default values so that ticket creation will not fail inside my createTicket() method. I'm trying to declare a couple of method level variables, priority and contactPhone with these default values as can be visualized below. The same, I'm trying to pass them to this service method, but we can try to overwrite them with our elicitation logic. To trigger the elicitation request, first we need to accept McpSyncRequestContext object, as an input to this tool method as can be visualized below.
     * Now just above the service method#createTicket invocation logic, I'm going to define my elicitation related logic. Check that out below for details and discussion.
     * So these are the changes that we have to do on the remote side.
     *  */
    @McpTool(name = "createTicket"
            , description = "Create the Support Ticket"
//            , returnDirect = true
            )
    String createTicket(@McpToolParam(description = "Details to create a Support ticket")
            TicketRequest ticketRequest
//            , ToolContext toolContext
            ,McpSyncRequestContext ctx
    ) {
//        String username = (String) toolContext.getContext().get("username");
        LOGGER.info("Creating support ticket with details: {}", ticketRequest); // Own mcp server log
        String priority = DEFAULT_PRIORITY;
        String contactPhone = NO_PHONE_PROVIDED;

/**First I'm checking whether the elicitation is enabled by using this method followed by using the context object, I'm pushing some logging events to the client side. Next using the context object, I'm invoking the elicit() method. If you navigate to it you can visualize that this elicit() method, it is going to accept the "ElicitationSpec" as an input. As part of this ElicitationSpec class/object, we can provide message, meta related data etc. All this you can visualize if yiu can navigate to this class.
 * Here I have written a lambda expression using the spec, I'm invoking the method#message. By using this message, I'm telling to my MCP client application, before we try to open your support ticket, please choose a priority like low, medium, high or urgent and share a contact phone number so our team can reach you. So, this is a message that we are sending as part of the elicit request. The MCP client application, it can display the same message to the end user or it can consume by itself. Apart from these elicit specifications, <T> StructuredElicitResult<T> elicit(Consumer<ElicitationSpec> params, Class<T> returnType);,  as a second input parameter, we should also define what is the return type that the client application should use to send the data. Here I'm using the TicketContactInfo class, which is a record class just now we created.
 * So that's why on the left hand side, I'm catching the output by using StructuredElicitResult and with the TicketContactInfo as a return data type. i.e., StructuredElicitResult<TicketContactInfo>.
 * */
        if (ctx.elicitEnabled()) {
            ctx.info("Asking you for a few extra details before opening this ticket...");
            LOGGER.info("Requesting additional ticket details from the MCP client via elicitation..."); // This is my regular log statement.

            // The TicketContactInfo record is turned into the JSON 'requestedSchema' the
            // client should fill in. Spring AI maps the client's answer back into the record.
            StructuredElicitResult<TicketContactInfo> elicitResult = ctx.elicit(
                    spec -> spec.message("Before we open your support ticket, please choose a priority "
                            + "(LOW, MEDIUM, HIGH or URGENT) and share a contact phone number so our "
                            + "team can reach you."),
                    TicketContactInfo.class);

            LOGGER.info("Elicitation finished with action: {}", elicitResult.action());

/**By using this elicitResult object, first I'm going to check the action(). If it is having accept action, then I'm going to read the structuredContent(). We know the structuredContent() is going to have the data in the form of TicketContactInfo. The same I'm trying to catch.
 * Next by using the same I'm checking what is the priority. If it has some value, I'm trying to overwrite this initial default value that we have defined at the top of the method. The same applies for the contactPhone as well.
 * Next, I'm pushing a log event by using this ctx.info.. as can be visualized below.
 * */
            if (elicitResult.action() == McpSchema.ElicitResult.Action.ACCEPT
                    && elicitResult.structuredContent() != null) {
                TicketContactInfo info = elicitResult.structuredContent();
                if (info.priority() != null && !info.priority().isBlank()) {
                    priority = info.priority();
                }
                if (info.contactPhone() != null && !info.contactPhone().isBlank()) {
                    contactPhone = info.contactPhone();
                }
                ctx.info("Thanks! Using priority '" + priority + "' and contact phone '" + contactPhone + "'.");
            } else { // In case if the action is not accept, then we are going with the default priority and default contact number. that's what we are trying to convey back to the MCP client application by using the below log event.
                // DECLINE or CANCEL -> proceed gracefully with defaults.
                ctx.info("No extra details provided. Opening the ticket with default priority '"
                        + DEFAULT_PRIORITY + "'.");
            }
        } else { // In case if the elicitation is completely disabled, then the above if condition will not be executed. We will straight away go to the else statement here where we are simply logging a warning message. So regardless of the elicitation output, the ticket creation will completed either by using default values or by using the values provided by the MCP client application.
            LOGGER.warn("Connected MCP client does not support elicitation. Using default ticket details.");
        }
        HelpDeskTicket savedTicket = service.createTicket(ticketRequest,priority,contactPhone);
//Based upon the new logic above, let me update the below logger statement and return statement.
        LOGGER.info("Ticket created successfully. Ticket ID: {}, Username: {}, Priority: {}",
                savedTicket.getId(), savedTicket.getUsername(), savedTicket.getPriority()); // Own mcp server log
//        So now as part of the return statement, we are returning a ticket is created with so-and-so ID, with so-and-so username, priority and phone number.
        return "Ticket #" + savedTicket.getId() + " created successfully for user "
                + savedTicket.getUsername() + " with priority " + savedTicket.getPriority()
                + " (contact phone: " + savedTicket.getContactPhone() + ").";
    }

    /** This method, it is not going to accept any input from the LLM model. The framework is going to provide this ToolContext object - from this object I'm trying to fetch the username based upon this username method.
     * Next, I'm calling this derived method#getTicketsByUsername present inside the service class. Inside this method, we are trying to fetch all the records based upon the username. The same we are returning as an output from this method.
     *
     * MCP Tool Progress - A Delivery tracker for your tools.
     * --------------------------------------------------------
     * So just like how we are invoking the info method to share the MCP logging to the client applications very similarly this time, by using the same ctx variable, which belongs to McpSyncRequestContext we need to invoke the progress method. So there are multiple overloaded methods. If you are simply looking to share the progress number, you can invoke the very first, otherwise by invoking either second method or third method, you can share multiple other details as well. For example, this third method, it is expecting an object of ProgressNotification. So let's try to open this ProgressNotification class. This is the class which will be leveraged by the MCP server to share the progress notification details.
     * As can be visualized in its attributes, it is going to share back the "progressToken" that client sent as part of the request followed by what is our current "progress"  right now, what will be the "total" progress? Most of the time the "total" progress will be a hundred percent. Next we can also send some "message". If required, we can also send some metadata, "_meta" related data as well by using the defined map object. What I'm going to do is I will try to add some code using which I will try to slow my tool processing capacity. So as of now, we are getting the response within two or three seconds. Let me increase that to 10 seconds and inside these 10 seconds, while my tool is executing its business logic, I'm going to share the progress notification back to the MCP client application.
     * Check the simple for loop below.
     * */
    @McpTool(  name = "getTicketStatus",
            description = "Fetch the status of the tickets based on a given username")
    List<HelpDeskTicket> getTicketStatus(@McpToolParam(description = "Username to fetch the status of the help desk tickets")String username
                                         ,McpSyncRequestContext ctx
                                         ) throws InterruptedException {
//        String username = (String) toolContext.getContext().get("username");
        LOGGER.info("Fetching tickets for user: {}", username); // Own mcp server log -- These are the logs that are going to be printed inside the MCP server console.
        ctx.info("Fetching tickets for user: " + username); // log event pushed to MCP client(s)
        List<HelpDeskTicket> tickets =  service.getTicketsByUsername(username);
        LOGGER.info("Found {} tickets for user: {}", tickets.size(), username); // Own mcp server log -- these are the logs that are going to be printed inside the MCP server console.
        ctx.info("Found " +tickets.size()+ " tickets for user: " + username); // log event pushed to MCP client(s)
//        This is a simple for loop and this for loop is going to iterate 10 times, during each iteration I'm creating a delay of one second. So here I'm getting a compilation error because I have to add the throw statement to the method.
//        So during each iteration, I am sharing the percentage by using this formula. So during the very first iteration, it will be zero followed by 10, 20, 30, 40, 50, and so on. Based upon this percentage value that I calculated during each iteration, I'm invoking the progress method to this progress method I can pass the object of ProgressNotification, or I can pass a lambda expression using which I can invoke the progress method to the same I'm passing the current progress number followed by I'm invoking the message method to this message method I'm passing a message, fetching tickets for user. So_and_so So percentage completed as of now.
//        If required, I can invoke many other methods like we have meta method, total method, but most of the time we should be fine sending the details by using this progress and message. In case, if you are looking to send some additional details, please leverage this meta method, total, I don't think we need to pass because we know in a typical progress percentage, 100% is always the total value. So these are the changes that we need to do on the server side.
        for (int i = 0; i < 10; i++) {
            Thread.sleep(1000);
            int percent = (i * 100) / 10;
            ctx.progress(spec -> spec.progress(percent)
                    .message("Fetching tickets for user: " + username + " - " + percent + "% complete"));
        }
//         throw new RuntimeException("Unable to fetch ticket status"); // uncomment this to test the concept on how Graceful Failure inside a tool is handled.
        return tickets;
    }

    /** This piece of code may look very complex, but it's very simple to understand. You already know the purpose of this @McpTool annotation. Using this, I'm trying to create a tool with the name summarizeTickets. And this is a description, "generate a friendly natural language summary of all the support tickets that belongs to a given username."
     * For the method#summarizeTickets signature, the return type is String, To this method, we are passing two input details. The first one is username, which we are expecting from the MCP client application. That's why I'm using this @McpToolParam annotation. The other one, which is McpSyncRequestContext, which is going to be injected by the Spring AI framework. So, first I'm trying to fetch all the ticket details of an end user by invoking this service.getTicketsByUsername().
     * This is simple Spring Data JPA logic. If the tickets list is empty, then we are going to simply return, no support tickets were found for given user. Otherwise, we are going to perform the sampling. So first we need to check whether the sampling is enabled by the client application. How do we know that? Using these McpSyncRequest object, we can invoke the method#sampleEnabled. If this method is returning true, that means sampling is enabled. Otherwise, we are going to simply log a warning log message saying that "connected MCP client does not support sampling, returning raw ticket data instead" So we're just going to return tickets.toString() as a response from my tool.
     * In case if the sampling is enabled, first we're trying to build a ticket data by streaming all these tickets. So during the streaming for each ticket, I'm trying to execute this map, inside this map, I have a logic to generate a string value with the ticket ID. What is the issue? What is the status and what is the ETA? Once all the ticket details are converted into a string towards the end, I'm trying to collect into a single string in between all tickets data I'm trying to separate them by using newline symbol. So this ticket data string, it is going to represent the raw data that we fetched from the database. Next I have a system prompt. You can check it out and more comments on what is happening in our logic below.
     * I know you may have a question, JJ haha!, we can perform the summarizing on the client side itself, right? Because the tool can simply return the ticket details without needing the Sampling part and on the client side, I can have some extra logic to summarize by using the LLM model. Yes, I agree with you. That is completely possible. But I'm following this lengthy approach just to show you the demo of MCP sampling. In real enterprise applications, you may have some real scenarios where your tool may need real intelligence of the LLM before it produces the final output. Under those scenarios, MCP sampling will be mandatory to leverage. Since my request is going to travel to and fro between server and client multiple times and to the LLM model couple of times, there is a good chance your request may take a good amount of time to process completely. That's why what I'll do is inside the application.properties on the MCP client side, I'm going to increase this timeout from 30 seconds to 60 seconds.
     * */
    @McpTool(name = "summarizeTickets", description = "Generate a friendly, natural-language summary of all the " +
            "support tickets that belong to a given username")
    String summarizeTickets(@McpToolParam(description = "Username to summarize the help desk tickets for")
                            String username, McpSyncRequestContext ctx) {
        LOGGER.info("Generating ticket summary for user: {}", username);
        List<HelpDeskTicket> tickets = service.getTicketsByUsername(username);

        if (tickets.isEmpty()) {
            return "No support tickets were found for user " + username + ".";
        }

        // MCP Sampling lets this server ask the connected client to run an LLM
        // completion on its behalf. First make sure the client actually advertised
        // the sampling capability during initialization.
        if (!ctx.sampleEnabled()) {
            LOGGER.warn("Connected MCP client does not support sampling. Returning raw ticket data instead.");
            return tickets.toString();
        }

        String ticketData = tickets.stream()
                .map(t -> "Ticket #" + t.getId() + " | Issue: " + t.getIssue()
                        + " | Status: " + t.getStatus() + " | ETA: " + t.getEta())
                .collect(Collectors.joining("\n"));

        String systemPrompt = """
                You are a friendly help desk assistant. Using ONLY the ticket data provided by the user,
                write a short, warm summary for the customer about the status of their support tickets.
                Mention how many tickets they have in total, group them by status (OPEN, IN_PROGRESS, CLOSED),
                and reassure them about the ones that are still being worked on. Keep it under 120 words and
                do not invent any information that is not present in the ticket data.
                """;

        LOGGER.info("Requesting LLM completion from the MCP client via sampling...");
        ctx.info("Asking your AI assistant to summarize " + tickets.size() + " ticket(s) for " + username); // By using this context object, I'm simply trying to push a log event onto the client application.

        /**This is where the actual magic is going to happen. So using the context object, we are going to invoke the sample() method to this sample() method. We need to pass a lambda expression. So let's try to understand what is this spec return data type.
         *If I open the method#sample, you'll be able to see by using this consumer lambda expression - CreateMessageResult sample(Consumer<SamplingSpec> samplingSpec); - the framework is trying to accept details around the sampling specification. If you go into this SamplingSpec you will notice that it accepts various details like message, model preference, system prompt, temperature, metadata, max tokens, and all other required details by my LLM model.
         *So using this spec, I'm simply invoking the systemPrompt() to which I'm passing my system prompt. Now coming to the actual message i.e., "Here are the support tickets for the username", and whatever ticket data that we built above, I'm trying to pass that by invoking this message() method. So this message() method, if you go into it and see it's logic, you should VISUALIZE that it is going to convert my entire text data that I'm sending into a "TextContent" object. So please remember this TextContent, because on the client side, we need to look for this object and from this object, we need to extract the actual message that sent by my MCP server sampling request.
         *So when this method#sample is invoked with this sampling specification data "SamplingSpec", the request will be sent to the client application and the client application, they are going to take help from the LLM provider and whatever LLM provides as a response, the same they are going to return by using the object of CreateMessageResult. Using this result object, I need to invoke the content() method. So this content() method, I need to typecast to TextContent. If you open this content() method, you will be able to visualize there is an interface with the name Content and it has many implementations like AudioContent, ImageContent, TextContent. Since right now we are dealing with the text, the framework will send all the response data by using TextContent. So, that's why here I'm trying to typecast the content object into a TextContent. So using this TextContent object, I need to invoke the text() method to read the actual text data that's sent by my client application.
         *The same I'm trying to catch with a variable name summary and this summary value I'm trying to return from this MCP tool as an output. So this is the logic that we need to write on the server side. Similarly, we need to make some changes on the client side as well. I know you have too many questions. Don't worry, when you see the demo, everything is going to be clear. Let's continue this discussion in the next session.
         * */
        McpSchema.CreateMessageResult result = ctx.sample(spec -> spec
                .systemPrompt(systemPrompt) // As part of this systemPrompt, I'm trying to send the system message
                .message("Here are the support tickets for " + username + ":\n" + ticketData)); // As part of this message, I'm trying to send user message

//        From this result, we are trying to get the LLM response by invoking the content() method. This content() method is going to give me an object of TextContent. So to get the actual text, I need to invoke this text() method.
//        If you check with our HelpDeskSamplingProvider,the we're simply invoking this builder() method i.e.,return McpSchema.CreateMessageResult.builder(McpSchema.Role.ASSISTANT,generatedText,model).build. But behind the scenes, it is going to be converted into a TextContent object by using some builder() logic there i.e., i.e.,return builder(role, TextContent.builder(textContent).build(), model); That's why, in order to really get the actual content, we should always leverage the text() method that is available under this TextContent. You can navigate to that and check.
        String summary = ((McpSchema.TextContent) result.content()).text();
        LOGGER.info("Sampling response received. Model used by client: {}", result.model());
//        So whatever summary that we received from the LLM model, we're trying to return as an output from this "summarizeTickets" tool.
        return summary;
    }

}