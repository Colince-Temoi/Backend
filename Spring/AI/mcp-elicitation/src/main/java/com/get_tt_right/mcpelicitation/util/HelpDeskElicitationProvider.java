package com.get_tt_right.mcpelicitation.util;

import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpElicitation;
import org.springframework.stereotype.Component;

import java.util.Map;
/** On top of this class, first I'm going to mention @Component annotation followed by I'm going to create a logger variable. Next I'm going to create a method#handleElicitationRequest which is going to handle the elicitation request that is coming from the MCP server. Check it out below for details.
 * */
@Component
public class HelpDeskElicitationProvider {

    private static final Logger LOGGER = LoggerFactory.getLogger(HelpDeskElicitationProvider.class);

    /**On top of this method, as usual, we need to use this @McpElicitation annotation along with the client connection name. So this method, it is going to receive the input in the form of ElicitRequest, whereas the result will be sent in the form of ElicitResult. Using this request object, I'm trying to read the message which I received from the MCP server. The same I'm trying to log.
     * Next by using this hardcoded logic, I'm trying to send the priority and the contact phone number which my MCP server tool is looking for. But this is not how the real enterprise applications handle elicitation request. In a typical enterprise applications, an end user will be polled as part of the MCP elicitation process. Based upon the message and the input data type that my elicitation request has, for example, there(CreateTicket tool) in our scenario we have TicketContactInfo, which is expecting priority and contact phone. By looking these two fields data, the MCP client application, it is going to figure out which information that my MCP server is looking at runtime by leveraging the elicitation process.
     * Accordingly, the MCP client application, it may forward the request to the UI application where a dynamically generated form will be displayed to the end user to provide information like priority or contact phone number. In some scenarios, a human intervention is not required because the MCP client application may already have access to the phone number of the end user as part of the current request. Under such scenarios, the MCP client application will straight away handle the elicitation request by itself without polling the human into the loop. Since we don't have a UI application for our testing, I'm going with this hardcoded values. Once a user response object is built, next by using the ElicitResult class, I'm invoking the builder() method. So this builder() method is going to accept what is the action that you're trying to confirm. You can navigate into it to visualize what I am talking about. So here I'm confirming the accept action followed by I am fluently invoking the content() method. So here the user response is being sent as a Map.
     * But by the time the response is sent back to the tool, the framework is going to take care of converting the data into this TicketContactInfo. So since we have the same variables like "priority" and "contactPhone" for the TicketContactInfo record class/object, the framework is going to figure out about the field mapping from the Map object that we are sending to the TicketContactInfo object and it is going to do the copying of the data from this user response into this object of type TicketContactInfo. Towards the end, I'm fluently invoking the build() method, which is going to create the object of type ElicitResult.
     * */
    @McpElicitation(clients = "get_tt_right")
    public McpSchema.ElicitResult handleElicitationRequest(McpSchema.ElicitRequest request) {
        LOGGER.info("Received MCP elicitation request from server: {}", request.message());
        // Simulate a human filling in the requested form. The keys here must match the
        // field names of the server's requested schema (TicketContactInfo: priority, contactPhone).
        Map<String, Object> userResponse = Map.of(
                "priority", "HIGH",
                "contactPhone", "+1-202-555-0185");

        LOGGER.info("Responding to elicitation with ACCEPT and data: {}", userResponse);
        return McpSchema.ElicitResult.builder(McpSchema.ElicitResult.Action.ACCEPT)
                .content(userResponse)
                .build();
    }
}