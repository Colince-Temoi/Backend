package com.get_tt_right.ai.model;

/** Using this record, I'm going to accept about the issue faced by the end user. So as of now my record is accepting only one field, but if required you can accept a group of details as well under the request object. For our scenario, this one field should be more than enough.
 * */
public record TicketRequest(String issue) {
}