package com.example.demo.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthRequest {
    @jakarta.validation.constraints.NotBlank(message = "username or email is required")
    private String username;

    @jakarta.validation.constraints.NotBlank(message = "password is required")
    private String password;
}