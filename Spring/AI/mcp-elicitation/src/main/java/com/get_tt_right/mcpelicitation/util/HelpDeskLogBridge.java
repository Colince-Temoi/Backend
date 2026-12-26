package com.get_tt_right.mcpelicitation.util;

import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpLogging;
import org.springframework.stereotype.Component;

/** The name of the class can be anything. On top of this class, I'm going to first mention @Component so that this class will be treated as a bean by the Spring framework. So first I have a logger statement. Using this log statement, we are going to perform the logging inside this class. So there is a method that I have defined with the name onServerLog(). Check it out.
 * */
@Component
public class HelpDeskLogBridge {

    private static final Logger log = LoggerFactory.getLogger(HelpDeskLogBridge.class);

    /**The method name does not matter here. And this method, it is accepting three input parameters. What is the logging level that the MCP server is trying to send? And what is the source? And what is the message?
     * But for these input parameters to receive the log push event details, you need to use one important annotation on top of this method. The annotation is @McpLogging. When using this annotation to the "clients" property, we need to pass the connection name, which we have defined in the application.properties of MCP client. If I go to the application.properties inside mcp-logging MCP client, in the property definition i.e.,spring.ai.mcp.client.streamable-http.connections.get_tt_right.url=http://localhost:8090, I have given the connection name as "get_tt_right"
     * So this connection is connecting to the same MCP server where I have defined all the logic related to the MCP log events pushing. So the same connection name has to be provided to the @McpLogging annotation by using this "clients" property. So with this, now my client application, they have access all the log event that is being pushed by my MCP server. And by taking those details, the client applications, they can write into your database or they can do the logging inside their own server console. It's up to them what they want to do. In my scenario, I'm simply writing the details into my server console as can be visualized below.
     * */
    @McpLogging(clients = "get_tt_right")
    public void onServerLog(McpSchema.LoggingLevel level,
            String source,
            String message) {
        log.info("Received log from server - Level: {}, Source: {}, Message: {}", level, source, message);
    }
}