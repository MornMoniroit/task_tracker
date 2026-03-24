package com.example.demo.serviceImpl;

import com.example.demo.model.entity.Project;
import com.example.demo.model.entity.User;
import com.example.demo.model.request.UserRequest;
import com.example.demo.model.response.UserResponse;
import com.example.demo.model.response.UserUpdateResponse;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.webjars.NotFoundException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    @Override
    public User save(User user) {
        return userRepository.save(user);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public Optional<User> findByUsernameOrEmail(String username, String email) {
        return userRepository.findByUsernameOrEmail(username, email);
    }

    @Override
    public List<UserResponse> findAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream().map(this::mapToUserResponse).collect(Collectors.toList());
    }

    @Override
    public UserResponse getUserById (Long userId){
        User user = userRepository.findById(userId).orElseThrow(()-> new NotFoundException("userId not found"));
        return mapToUserResponse(user);
    }

    @Override
    public Optional<User> findById(Long userId) {
        return userRepository.findById(userId);
    }

    @Override
    public UserUpdateResponse updateUserById(Long userId, UserRequest userRequest) {
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isPresent()){
            User user = optionalUser.get();
            user.setUsername(userRequest.getUsername());
            user.setEmail(userRequest.getEmail());
            user.setRoles(userRequest.getRoles());
            User saveuser = userRepository.save(user);
            String newToken = jwtUtil.generateToken(saveuser.getUsername(),saveuser.getRoles());
            return mapToUserUpdateResponse(saveuser,newToken);
        }else {

            throw new RuntimeException("User not found");
        }

    }

    @Override
    public UserResponse getUserLogin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));
        return mapToUserResponse(user);
    }


    private UserResponse mapToUserResponse (User user){
        UserResponse userResponse = new UserResponse();
        userResponse.setId(user.getId());
        userResponse.setUsername(user.getUsername());
        userResponse.setEmail(user.getEmail());
        userResponse.setRoles(user.getRoles());
        if (user.getUserImg() != null && !user.getUserImg().isEmpty()) {
            String fileUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/api/files/")
                    .path(user.getUserImg())
                    .toUriString();
            userResponse.setUserImg(fileUrl);
        }

        return userResponse;
    }

    private UserUpdateResponse mapToUserUpdateResponse (User user,String token){
        UserUpdateResponse userResponse = new UserUpdateResponse();
        userResponse.setId(user.getId());
        userResponse.setUsername(user.getUsername());
        userResponse.setEmail(user.getEmail());
        userResponse.setRoles(user.getRoles());
        if (token!=null){
         userResponse.setToken(token);
        }
        if (user.getUserImg() != null && !user.getUserImg().isEmpty()) {
            String fileUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/api/files/")
                    .path(user.getUserImg())
                    .toUriString();
            userResponse.setUserImg(fileUrl);
        }

        return userResponse;
    }
}
