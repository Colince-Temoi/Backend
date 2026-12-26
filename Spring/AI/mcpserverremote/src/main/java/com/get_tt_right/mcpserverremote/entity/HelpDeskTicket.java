package com.get_tt_right.mcpserverremote.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**On top of this class, I'm mentioning few Lombok and Spring data JPA annotations.
 * We also have a few Java fields representing the columns inside my database table.
 * Based upon this entity class, we want the Spring Data JPA framework to automatically create the required tables inside our h2 database. To achieve the same, we need to mention a property inside the application.properties file just below this h2 related dependencies I'm going to mention a new property with the key spring.jpa.hibernate.ddl.auto. Check it out.
 *
 * MCP Elicitation - When your tool needs to ask before it acts.
 * ---------------------------------------------------------------
 * As of now, whenever we are creating a helpdesk ticket inside the database, we're only populating the username issue status created at and ETA related fields. But apart from these columns, this time I'm going to introduce a couple of more columns just to show you the demonstration of elicitation.
 * So these columns are priority and contactPhone. So the priority, it is going to have valid values like low, medium, high, urgent. And you know what value we are going to have inside the contactPhone. So these details we will collect from the end user or from the MCP client application via MCP elicitation process.
 * */

@Entity // Since we want to treat this class as an entity, we need to make sure we are mentioning these @Entity annotation from the Spring Data JPA
@Getter // Lombok annotation
@Setter // Lombok annotation
@Builder // Lombok annotation
@NoArgsConstructor // Lombok annotation
@AllArgsConstructor // Lombok annotation
@Table(name = "helpdesk_tickets") // By using a table annotation, I'm trying to provide the actual table name.
public class HelpDeskTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //  So they'll be a column with the name id, which is going to act as a primary key value inside this table.

    private String username; // Column representing the username.

    private String issue; // Column representing the raised issue.

    private String status; // The valid values for the status will be OPEN, IN_PROGRESS, CLOSED.

    private String priority; // e.g., LOW, MEDIUM, HIGH, URGENT

    private String contactPhone; // collected from the user via MCP elicitation

    private LocalDateTime createdAt; // Metadata column.

    private LocalDateTime eta; // Column representing expected time for issue resolution

}