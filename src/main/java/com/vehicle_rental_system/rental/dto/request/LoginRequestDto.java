package com.vehicle_rental_system.rental.dto.request;

import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Data  // Lombok - getters, setters sab
public class LoginRequestDto {

    @NotBlank(message = "Email dena zaroori hai bhai")
    @Email(message = "Sahi email daalo jaise example@gmail.com")
    private String email;

    @NotBlank(message = "Password toh dalna padega")
    private String password;
}