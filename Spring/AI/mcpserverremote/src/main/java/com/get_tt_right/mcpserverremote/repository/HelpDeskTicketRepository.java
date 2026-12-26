package com.get_tt_right.mcpserverremote.repository;

import com.get_tt_right.mcpserverremote.entity.HelpDeskTicket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**This interface should extends JpaRepository. To the JpaRepository I need to pass the entity name and the data type of the primary key column.
 * Inside this interface I'm going to define a derived method with the method name as finedByUserName. So based upon this method name whenever I invoke this method the framework is going to query the HelpDeskTicket table based upon the username and provide with all the HelpDeskTicket records.
 * Like this - we have our repository class ready.
 * */
public interface HelpDeskTicketRepository extends JpaRepository<HelpDeskTicket, Long> {

    List<HelpDeskTicket> findByUsername(String username);
}