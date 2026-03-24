package com.example.demo.configuration;

import com.example.demo.model.entity.User;
import com.example.demo.model.enums.Role;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner seed() {
        return args -> {
            if (userService.findByUsername("admin").isEmpty()) {
                User admin = User.builder()
                        .username("admin")
                        .email("admin@example.com")
                        .password(passwordEncoder.encode("admin123"))
                        .roles(Set.of(Role.ROLE_ADMIN.name(), Role.ROLE_USER.name()))
                        .enabled(true)
                        .build();
                userService.save(admin);
            }
        };
    }
}