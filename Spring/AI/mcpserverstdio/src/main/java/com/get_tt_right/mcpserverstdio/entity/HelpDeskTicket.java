package com.get_tt_right.mcpserverstdio.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**On top of this class, I'm mentioning few Lombok and Spring data JPA annotations.
 * We also have a few Java fields representing the columns inside my database table.
 * Based upon this entity class, we want the Spring Data JPA framework to automatically create the required tables inside our h2 database. To achieve the same, we need to mention a property inside the application.properties file just below this h2 related dependencies I'm going to mention a new property with the key spring.jpa.hibernate.ddl.auto. Check it out.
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

    private LocalDateTime createdAt; // Metadata column.

    private LocalDateTime eta; // Column representing expected time for issue resolution

}