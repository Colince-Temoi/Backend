package com.get_tt_right.ai.service;

import com.get_tt_right.ai.entity.HelpDeskTicket;
import com.get_tt_right.ai.model.TicketRequest;
import com.get_tt_right.ai.repository.HelpDeskTicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**On top of this class I'm going to mention @Service annotation followed by @RequiredArgsConstructor. Into this class I'm going to inject a bean of type HelpDeskTicketRepository.
 * So since I have used this @RequiredArgsConstructor behind the scenes the Lombok is going to generate a constructor by taking this HelpDeskTicketRepository as a dependency. With this, the dependency injection will also be taken care behind the scenes. In this class I'm going to define two Java methods. Check them out for more details.
 * Before I try to define these two methods, I want to create a pojo class, which I'm going to use to accept the input from the LLM model around the issue faced by the end user. Let me create a new Java package with the name model. Inside this model package, I'm going to create a new Java class with the name TicketRequest. Maybe instead of creating this as a class, I'll try to create this as a record. Check it out for details. These are all the basics of SpringBoot, I'm not focusing a lot on them since the intention of these sessions is to get crisp clarity you around the Spring AI concepts, I'm putting less efforts around the logic in this service class. Reason:  You're already good at building the logic based upon your use cases.
 * */

@Service
@RequiredArgsConstructor
public class HelpDeskTicketService {

    private final HelpDeskTicketRepository helpDeskTicketRepository;

    /**This method, it is going to take the helpDeskTicket details - This is going to have the issue details. - as an input and create a new ticket in the database.
     * Apart from this object, it is also going to expect the username details. We're not going to ask the LLM to send the username details. Instead, we are going to get this username details by using one of the advanced concept inside the ToolsCalling. How? We will discuss. Worry less!
     * From the received information, we're trying to create an object of HelpDeskTicket entity class. So the issue we are going to get from the ticketInput and username from username input. By default the status will be open during the creation of the record. createdAt will be populated by using local date time.now. Coming to the eta we're going to add seven days to the current date. That means for every ticket, I'm trying to give the eta as seven days to close the ticket.
     * In real applications you'll have many other parameters like severity, criticality of the issue, etc. And accordingly the eta is going to change/vary. For now, I kept the logic very simple. Once we have these object is ready I'm trying to pass the same to the save method of the repository.
     *
     * */
    public HelpDeskTicket createTicket(TicketRequest ticketInput, String username) {
        HelpDeskTicket ticket = HelpDeskTicket.builder()
                .issue(ticketInput.issue())
                .username(username)
                .status("OPEN")
                .createdAt(LocalDateTime.now())
                .eta(LocalDateTime.now().plusDays(7))
                .build();
        return helpDeskTicketRepository.save(ticket); // So with this line, the entire new record of the helpDeskTicket will be saved into the database and returned.
    }

    /**This method is going to accept the username as an input based upon the username it is going to fetch all the tickets of an end user.
     * By using the username, it is going to invoke the derived findByUsername method which we have defined inside HelpDeskTicketRepository. And this method It is going to return list of records as an output.
     * */
    public List<HelpDeskTicket> getTicketsByUsername(String username) {
        return helpDeskTicketRepository.findByUsername(username);
    }

}