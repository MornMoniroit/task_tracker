package com.example.demo.service;

import com.example.demo.model.entity.User;
import com.example.demo.model.request.UserRequest;
import com.example.demo.model.response.UserResponse;
import com.example.demo.model.response.UserUpdateResponse;

import java.util.List;
import java.util.Optional;

public interface UserService {
    User save(User user);
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByUsernameOrEmail(String username, String email);
    List<UserResponse> findAllUsers();
    UserResponse getUserById(Long userId);
    UserResponse getUserLogin();
    Optional<User> findById(Long userId);
    UserUpdateResponse updateUserById(Long userId, UserRequest userRequest);
}
