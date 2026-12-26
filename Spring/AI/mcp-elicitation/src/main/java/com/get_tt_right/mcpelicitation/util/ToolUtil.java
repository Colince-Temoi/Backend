package com.get_tt_right.mcpelicitation.util;

import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.ai.mcp.SyncMcpToolCallback;
import org.springframework.ai.tool.ToolCallback;

import java.util.List;
/** Inside this class, I'm going to define some static methods. Check them out for details. Their logic is also very simple.
 * */
public class ToolUtil {

    /**To this method, my controller methods or REST API methods, they are going to pass three different input parameters. The first one is the list of mcp-client connection objects. i.e., List<McpSyncClient> mcpClients. They represent what are the list of MCP servers that my mcp-client application is connected to and the tools that are associated for each of the MCP server. So all those details will be present inside this McpSyncClient object.
     * Next I'm trying to pass server name and tool name as a second and third parameter. So I'm giving an option to my controller method. Whenever you are invoking this method, please tell me what is the server name and tool name based upon which the filtering should happen. So using the mcpClients, since it is a List object i.e., List<McpSyncClient>, I'm invoking the stream() method followed by I'm executing this flatMap() method. So by using each of the client object first, we are trying to understand what are the list of tools i.e., List<Tool> that are being exposed by a given MCP server and each of the tools we are trying to stream. And when we are trying to stream each tool, we're trying to filter the tool details by using the server name provided and the tool name. So here against each tool object, we are invoking this matches() method. This matches() method is a utility method that I have written here inside this class. So to this method, we're going to pass what is the server name that I have inside my client object followed by what is the server name that my controller method sent. If both these names are matching, then the boolean will be true, otherwise false. The same I'm doing for the tool name as well. So whatever tool name that I have received from the controller layer and whatever tool name that I have from these mcp client object. So if both these tool names are matches, then that specific tool will be filtered and passed on to the next map() method. In case if either of this tool name or the server name are null, we are still sending the boolean as true here. So with this, we are giving a flexibility to the controller layer. You can filter the tool definition details by using either MCP server name or by using the tool name or by using both of them. Once the required tools are filtered, then by using these map() method, we are trying to populate ToolCallbackObject. So inside Spring AI framework, each of the final tool(s) that pass, that we are going to expose to the LLM model, they are going to be represented by using these ToolCallback object. So that's why by taking each of the filtered tool, we are trying to invoke the builder() method from this class, SyncMcpToolCallback,  followed by we are passing the client details, the tool detail and towards the end, we are invoking the build() method, which is going to give me the object of ToolCallback. So here I'm trying to do the casting once the casting is completed and this map() method is executed for all that filtered tools towards the end, I'm trying to collect all the tool callback objects into an array by using this toArray() collector method. So that's why the return type of this method is array of tool callback.
     * In a nutshell, I am flattening a list of lists of tools: List<McpSyncClient> → List<List<Tool>> .Each McpSyncClient contributes its own List<Tool>, and flatMap merges all those tool lists into one stream before filtering and mapping them into ToolCallback objects.
     *Sometimes the controller layer, they may want to send multiple tools to the LLM model. That's why I have considered this,ToolCallback[], array as a return type of this method. So, this is all the logic that we have in the ToolUtil. Next, we will visualize the magic on how to use this class and achieve the filtering in the controller layer. Check that out.
     *
     * Keeps only the tools whose MCP server name and tool name match the given hints.
     * A null/blank hint means "match everything", same idea as the global
     * {@link McpServerToolFilter}, but applied per request.
     */
    public static ToolCallback[] selectToolsFor(List<McpSyncClient> mcpClients,
            String serverName, String toolName) {
//        So using the mcpClients, since it is a list object, I'm invoking the stream() method followed by I am fluently invoking/executing this flatMap() method.
        return mcpClients.stream()
//                Here, the flatMap flattens all those inner List<Tool> streams from each mcp server(Variable name is "client") into one continuous stream of tools.
                .flatMap(client -> client.listTools().tools().stream()
                        // getServerInfo().name() is the same value the global filter reads
                        .filter(tool -> matches(client.getServerInfo().name(), serverName)
                                && matches(tool.name(), toolName)) // filtering the tools
//                        Mapping the filtered tools
                        .map(tool -> (ToolCallback) SyncMcpToolCallback.builder()
                                .mcpClient(client) // Mcp Server name(s)
                                .tool(tool) // Filtered tool(s)
                                .build()))
                .toArray(ToolCallback[]::new); // Finally, collecting the final flattened structure i.e., Stream<ToolCallback> into the ToolCallback[]::new
    }

    private static boolean matches(String actual, String hint) {
        return hint == null || hint.isBlank()
                || actual.toLowerCase().contains(hint.toLowerCase());
    }
}