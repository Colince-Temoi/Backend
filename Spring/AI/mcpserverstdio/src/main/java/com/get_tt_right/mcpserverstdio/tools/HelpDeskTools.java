package com.get_tt_right.mcpserverstdio.tools;

import com.get_tt_right.mcpserverstdio.entity.HelpDeskTicket;
import com.get_tt_right.mcpserverstdio.model.TicketRequest;
import com.get_tt_right.mcpserverstdio.service.HelpDeskTicketService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/** On top of this class as usual, we need to mention @Component annotation followed by @RequiredArgsConstructor. Next I'm going to mention a logger statement. Along with that, I'm also going to inject the HelpDeskTicketService bean into this class.Since we are using this @Lombok annotation, the constructor injection will be taken care behind the scenes.
 * First, let me create a method with the name createTicket. Check it out for more details. I'm also going to create another tool method,which is going to help the LLM model to retrieve the existing helpdesk tickets against a username. Check it out for details.
 * */
@Component
@RequiredArgsConstructor
public class HelpDeskTools {

    private static final Logger LOGGER = LoggerFactory.getLogger(HelpDeskTools.class);

    private final HelpDeskTicketService service;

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
     * */
    @McpTool(name = "createTicket"
            , description = "Create the Support Ticket"
//            , returnDirect = true
            )
    String createTicket(@McpToolParam(description = "Details to create a Support ticket")
            TicketRequest ticketRequest
//            , ToolContext toolContext
    ) {
//        String username = (String) toolContext.getContext().get("username");
        LOGGER.info("Creating support ticket with details: {}", ticketRequest);
        HelpDeskTicket savedTicket = service.createTicket(ticketRequest);
        LOGGER.info("Ticket created successfully. Ticket ID: {}, Username: {}", savedTicket.getId(), savedTicket.getUsername());
        return "Ticket #" + savedTicket.getId() + " created successfully for user " + savedTicket.getUsername();
    }

    /** This method, it is not going to accept any input from the LLM model. The framework is going to provide this ToolContext object - from this object I'm trying to fetch the username based upon this username method.
     * Next, I'm calling this derived method#getTicketsByUsername present inside the service class. Inside this method, we are trying to fetch all the records based upon the username. The same we are returning as an output from this method.
     * */
    @McpTool(  name = "getTicketStatus",
            description = "Fetch the status of the tickets based on a given username")
    List<HelpDeskTicket> getTicketStatus(@McpToolParam(description = "Username to fetch the status of the help desk tickets")String username) {
//        String username = (String) toolContext.getContext().get("username");
        LOGGER.info("Fetching tickets for user: {}", username);
        List<HelpDeskTicket> tickets =  service.getTicketsByUsername(username);
        LOGGER.info("Found {} tickets for user: {}", tickets.size(), username);
//         throw new RuntimeException("Unable to fetch ticket status"); // uncomment this to test the concept on how Graceful Failure inside a tool is handled.
        return tickets;
    }

}