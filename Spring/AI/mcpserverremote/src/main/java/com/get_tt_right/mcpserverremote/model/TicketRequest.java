package com.get_tt_right.mcpserverremote.model;

/** Using this record, I'm going to accept about the issue faced by the end user as well as the username. So as of now my record is accepting only 2 fields, but if required you can accept a group of details as well under the request object. For our scenario, this two fields should be more than enough.
 * In the previous sessions - "ai" appn, when we created this TicketRequest record, we only accepted the issue, but not the username. Reason: Because the username information, we fetched it from the tool context. And we can use the tool context only in the scenarios where the tools logic is present in the same Spring AI application. But right now we are moving all the tools logic into a separate MCP server. That's why here we can't use the tool context to fetch the username details. That's why I'm asking the LLM model itself to populate the issue details and the username. By using both these details, I should be able to create a brand-new ticket by using the Java logic inside the service layer.
 * */
public record TicketRequest(String issue, String userName) {
}