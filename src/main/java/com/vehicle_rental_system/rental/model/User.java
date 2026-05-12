package com.vehicle_rental_system.rental.model;

import com.vehicle_rental_system.rental.model.enums.UserRole;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "users")  // MongoDB collection ka naam
@Data  // Lombok - getters, setters, toString, equals, hashCode sab ek saath
@NoArgsConstructor  // Empty constructor
@AllArgsConstructor  // Sab fields wala constructor
@Builder  // Builder pattern ke liye - object create karna easy
public class User {

    @Id
    private String id;  // MongoDB ka unique ID - automatically generate hoga

    @Indexed(unique = true)  // Unique index - duplicate email nahi aa sakta
    private String email;  // Login ke liye email

    private String password;  // Encrypted password store hoga

    private String name;  // User ka naam

    private String phoneNumber;  // Mobile number

    private UserRole role;  // CUSTOMER, AGENCY_OWNER, ya ADMIN

    private boolean isActive = true;  // Account active hai ya disabled

    private LocalDateTime createdAt;  // Kab register kiya

    private String profileImageUrl;  // Optional - profile picture

    // Ye method automatically call hoga object create hone se pehle
    // CreatedAt set karne ke liye
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}