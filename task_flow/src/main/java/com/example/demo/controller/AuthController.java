package com.example.demo.controller;

import com.example.demo.model.entity.User;
import com.example.demo.model.enums.Role;
import com.example.demo.model.request.AuthRequest;
import com.example.demo.model.request.RegisterRequest;
import com.example.demo.model.response.ApiResponse;
import com.example.demo.model.response.AuthResponse;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody @jakarta.validation.Valid AuthRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(401).body(
                    ApiResponse.<AuthResponse>builder()
                            .message("Invalid credentials")
                            .timeStamp(LocalDateTime.now())
                            .build());
        }

        User user = userService.findByUsernameOrEmail(request.getUsername(), request.getUsername())
                .orElseThrow();
        String token = jwtUtil.generateToken(user.getUsername(), user.getRoles());
        AuthResponse authResponse = new AuthResponse(token);
        return ResponseEntity.ok(
                ApiResponse.<AuthResponse>builder()
                        .message("Login successful")
                        .payload(authResponse)
                        .timeStamp(LocalDateTime.now())
                        .build());
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(@RequestBody @jakarta.validation.Valid RegisterRequest request) {
        if (userService.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.<Void>builder()
                            .message("Username already exists")
                            .timeStamp(LocalDateTime.now())
                            .build());
        }
        if (userService.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.<Void>builder()
                            .message("Email already exists")
                            .timeStamp(LocalDateTime.now())
                            .build());
        }
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(Set.of(Role.ROLE_USER.name()))
                .enabled(true)
                .build();
        userService.save(user);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .message("User registered")
                        .timeStamp(LocalDateTime.now())
                        .build());
    }
}