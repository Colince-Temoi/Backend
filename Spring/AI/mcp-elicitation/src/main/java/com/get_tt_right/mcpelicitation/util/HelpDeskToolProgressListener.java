package com.get_tt_right.mcpelicitation.util;

import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpProgress;
import org.springframework.stereotype.Component;

/**I need to make this class as a Spring Bean by mentioning Component annotation followed by I'm introducing a logger variable using which I'll try to perform some logging. Next I'm introducing a small method.
 * On top of this method, we need to make sure to use the annotation McpProgress. So, this is an annotation which is going to do all the magic of listening to the progress notification events that are coming from the MCP server.
 * So as we discussed during the MCP logging for this also, we need to pass the "clients" property/attribute with the "client connection name" that we have defined inside the application.properties. i.e.,spring.ai.mcp.client.streamable-http.connections.get_tt_right.url=http://localhost:8090
 * So there in that attribute inside application.properties file we have defined the connection name as "get_tt_right", the same client connection name I have mentioned here. Next, the method name can be anything. To this method, we are going to accept an object of type ProgressNotification.
 * Inside this ProgressNotification, we know we are going to have details like "progressToken", progress "total", "message", and other meta related information. By using the same notification object, I'm trying to simply perform a logging statement, like progress update with so-and-so value, complete received for request ID with so-and-so message.
 * In my case, I'm simply doing some logging. But in your real enterprise applications, if you have a UI client application, which is waiting for a response, you can share the progress notification object back to the UI application. And on the UI side, the UI developers, they can do some magic of displaying some progress bar like 10%, 20% so that the end user can be keep informed about the progress that is happening on the MCP server side.
 * */
@Component
public class HelpDeskToolProgressListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(HelpDeskToolProgressListener.class);

    @McpProgress(clients = "get_tt_right")
    public void onProgress(McpSchema.ProgressNotification notification) {
        LOGGER.info("Progress update - {}% complete received for Request ID {}: Message: {}",
                notification.progress(),
                notification.progressToken(),
                notification.message());
    }
}