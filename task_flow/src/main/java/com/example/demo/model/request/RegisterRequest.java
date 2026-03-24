package com.example.demo.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {
    @jakarta.validation.constraints.NotBlank(message = "username is required")
    private String username;

    @jakarta.validation.constraints.Email(message = "email must be valid")
    @jakarta.validation.constraints.NotBlank(message = "email is required")
    private String email;

    @jakarta.validation.constraints.NotBlank(message = "password is required")
    private String password;
}