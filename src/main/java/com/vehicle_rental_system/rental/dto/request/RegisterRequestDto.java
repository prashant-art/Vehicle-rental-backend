package com.vehicle_rental_system.rental.dto.request;

import com.vehicle_rental_system.rental.model.enums.UserRole;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequestDto {

    @NotBlank(message = "Naam toh batao yaar")
    @Size(min = 2, max = 50, message = "Naam 2 se 50 characters ke beech mein hona chahiye")
    private String name;

    @NotBlank(message = "Email dena zaroori hai")
    @Email(message = "Email sahi nahi hai")
    private String email;

    @NotBlank(message = "Password dalna padega")
    @Size(min = 6, max = 20, message = "Password 6-20 characters ka hona chahiye")
    private String password;

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number 10 digits ka hona chahiye")
    private String phoneNumber;

    @NotNull(message = "Role select karna padega")
    private UserRole role;  // CUSTOMER, AGENCY_OWNER, ADMIN

    private String profileImageUrl;  // Optional hai ye
}