package com.example.demo.controller;

import com.example.demo.model.entity.User;
import com.example.demo.model.request.UserRequest;
import com.example.demo.model.response.ApiResponse;
import com.example.demo.model.response.UserResponse;
import com.example.demo.model.response.UserUpdateResponse;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserService;
import com.example.demo.serviceImpl.FileServiceImpl;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class UserController {
    private final UserService userService;
    private final FileServiceImpl fileService;
    private final UserRepository userRepository;

    @GetMapping
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> list() {
        return new ResponseEntity<>(new ApiResponse<>(
                "list all users successfully",
                userService.findAllUsers(),
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> me() {
        return new ResponseEntity<>(new ApiResponse<>(
                "Get login user successfully",
                userService.getUserLogin(),
                LocalDateTime.now()
        ),HttpStatus.OK);
    }

    @GetMapping("/get/{userId}")
    public ResponseEntity<ApiResponse<UserResponse>>getUserById(@RequestParam("userId")Long userId){
        return new ResponseEntity<>(new ApiResponse<>(
                "Get user by id successfully",
                userService.getUserById(userId),
                LocalDateTime.now()
        ),HttpStatus.OK);
    }

    @PostMapping(value = "/upload/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<String>>uploadUserImage(@PathVariable("id")Long id, @RequestParam("image")MultipartFile file){
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("Please select a file to upload.", null, LocalDateTime.now()));
        }
        User user = userRepository.findById(id).orElseThrow(()-> new RuntimeException("user not found"));
        String filename = fileService.saveFile(file);
        user.setUserImg(filename);
        userRepository.save(user);
        return new ResponseEntity<>(new ApiResponse<>(
                "Upload image successfully",
                filename,
                LocalDateTime.now()

        ),HttpStatus.OK);
    }

    @PutMapping("/update/{userId}")
    public ResponseEntity<ApiResponse<UserUpdateResponse>>updateUserByUserId(@PathVariable("userId")Long userId, UserRequest userRequest){
        return new ResponseEntity<>(new ApiResponse<>(
                "Update user successfully",
                userService.updateUserById(userId,userRequest),
                LocalDateTime.now()
        ),HttpStatus.OK);
    }


}
