package com.get_tt_right.mcpelicitation.util;

import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.McpConnectionInfo;
import org.springframework.ai.mcp.McpToolFilter;
import org.springframework.stereotype.Component;

/**So this class, it is going to implement an interface with the name McpToolFilter. So this is an interface present inside the framework, which is going to help us in filtering. This interface if you can visualize,is extending BiPredicate, which is going to accept MCP connection info and MCP tools as an input.
 * Inside this class, I'm going to implement the method#test from the BiPredicate functional interface. Check the impl below for details.
 *On top of this class, I'm going to mention @Component annotation because I want the framework at start up to create the bean of this class. This bean is going to be detected by the Spring AI framework, and it is going to take care of executing this test method for each of the MCP tool that we are exposing to the LLM model.
 * So, the discussed below changes are the only changes that you have to do.
 *  */
@Component
public class McpServerToolFilter implements McpToolFilter {

    private static final Logger LOGGER = LoggerFactory.getLogger(McpServerToolFilter.class);

    /**So with this test method, we can take a decision whether a given MCP tool has to be exposed to the LLM model or not. And with that indirectly, we are going to save the number of tokens that the LLM model is going to charge us.
     * So this test method, it is going to get the input MCP connection info and tool details. Have Let me added logger statements so that we can do some logging. The logic inside this method is very simple logic. So first from the very first input variable, which is MCP connection info, I'm trying to get what is the MCP server which is exposing a given tool. While we were doing our demo in the mcpclient appn, we visualized with the setup that we had so far, we are exposing around 65 tools. So for each of the tool, this method is going to be invoked along with the tool details and the framework, it is also going to provide the MCP connection info object as well.
     * Inside McpConnectionInfo object, we are going to have the MCP server, which is exposing a given tool. So far our client application is connecting with the 3 different MCP servers. If you go and check the mcp-server.json file that we have inside this mcp-tool-filter client application,through this JSON, it is trying to connect two MCP servers. One is related to file system and the other one is related to GitHub. And apart from these two MCP servers, we're also connecting with an MCP server that we have developed by providing properties inside the application.properties file. If I go to this file, here you will be able to see we are connecting one MCP server that we started at the port 8090. So, those MCP server connection details will be available under the McpConnectionInfo object.
     * So that's why using this object, I have invoked the initializeResult.serverInfo(), which is going to give me entire MCP server details. But from this server info, I'm more interested in the name of the server. Next, from the tool object, I can also get the name of the tool. So this name of the tool will be decided by the MCP server. If you go to the class, which we developed with the name HelpDeskTools, there, for each tool, we are giving a name by using @McpTool annotation. Very similarly, the GitHub MCP server and file system related servers, they might have given a name to their respective tools. So the same name I'm trying to fetch by using this tool.name. So the  respective mcp server name and respective tool name, I'm trying to log by using the logger statement visualized below.
     * In the 1st if condition below, I have written a small logic, which is if the server name contains github, then don't expose any of its tools to the LLM model when my MCP client application is forwarding the request to it. With this single if condition, all the tools that are being exposed by the GitHub MCP server will be filtered inside this method. So here I hardcoded this GitHub directly server name, but in real enterprise application, you can inject the server name by reading from an environment variable or property with this kind of key like mcp-tool-filter.blocked-servers, as commented for your reference below. The key name can be anything and the values you can mention something like "github", etc - multiple values you can configure. So with this, you're going to get a control on which MCP servers you want to filter based upon certain properties or environments or Spring Boot profile configurations, billing, whatever. Possibilities are unlimitted.
     * Just a simple example, there might be a scenario where you may don't want to use a given MCP server inside a given environment because using that unnecessarily will charge you some amount. So that kind of control you can happily do by using this server name. In case if you want to restrict only a given tool, you can handle very similarly as visualized in the 2nd if block, there, if the tool name contains "write_", then I'm trying to filter that tool so that inside a given environment, I can  have control, such that, only the read only related tools are exposed to the LLM model, but not any write related tools. So this also I can control by using a property and some values as commented for your refernce below. So it's up to you how you want to play with this logic. For the stepping knowledge you have it now! You can creatively update this logic based upon your requirements. Like this as we have visualized, you have an option to filter out all the tools coming from a given server or you also have an option to filter a specific tool as well. In this sample logic of this class we're doing both of them.
     * So from the very first if condition, all the tools from the GitHub server will be filtered out. Whereas by using the second, if condition, I'm trying to filter tools that contain in their name(s) "write_". So based upon our logic,tools can be exposed by other MCP servers other than GitHub, because GitHub anyway, I'm filtering here in the 1st If condition haha! They will never reach to the second, if condition. The second, if condition will only be executed if a given tool is being exposed by some MCP server other than GitHub. In case if both of these, if conditions are not executed, then towards the end, I'm simply returning a true by having this logger statement saying that tool so-and-so is approved from the MCP server so-and-so. So inside these, if conditions, I have some warning related loggers indicating that so_and_so tool is rejected because it belongs to so-and-so blocked MCP server or so-and-so blocked tool list.
     * */
    @Override
    public boolean test(McpConnectionInfo mcpConnectionInfo, McpSchema.Tool tool) {
        String serverName = mcpConnectionInfo.initializeResult()
                .serverInfo()
                .name();

        String toolName = tool.name();

        LOGGER.info("Evaluating tool '{}' from MCP server '{}'", toolName, serverName);

        // Example: Block all tools from GitHub MCP server.
        // TIP: instead of the hard-coded "github", inject a configurable list, e.g.
        //   @Value("${mcp.tool-filter.blocked-servers:}") List<String> blockedServers;
        // so prod can block it while dev allows it (see class-level docs).
        if (serverName.toLowerCase().contains("github")) {
            LOGGER.warn(
                    "Tool '{}' rejected because it belongs to the blocked MCP server '{}'",
                    toolName, serverName
            );
            return false;
        }

        // Example: Block any "write"-style tool to keep this client read-only.
        // TIP: drive the prefixes from config, e.g.
        //   mcp.tool-filter.blocked-tool-prefixes=write_,delete_
        // and load them per profile (strict in prod, relaxed in dev).
        if (toolName.contains("write_")) {
            LOGGER.warn(
                    "Tool '{}' rejected because it belongs to the blocked list '{}'",
                    toolName, serverName
            );
            return false;
        }

        LOGGER.info(
                "Tool '{}' approved from MCP server '{}'",
                toolName, serverName
        );

        return true;
    }

}