package com.example.demo.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserUpdateResponse {
    private Long id;
    private String username;
    private String email;
    private Set<String> roles;
    private String userImg;
    private String token;
}
