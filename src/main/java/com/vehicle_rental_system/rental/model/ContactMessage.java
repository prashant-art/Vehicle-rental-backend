
package com.vehicle_rental_system.rental.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "contact_messages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContactMessage {

    @Id
    private String id;

    private String name;

    private String email;

    private String message;

    private LocalDateTime createdAt;

    private boolean isRead;
}