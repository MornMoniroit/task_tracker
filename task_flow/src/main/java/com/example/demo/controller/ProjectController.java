package com.example.demo.controller;

import java.time.LocalDateTime;
import java.util.List;

import com.example.demo.model.dto.ProjectDto;
import com.example.demo.model.response.ListProjectResponse;
import com.example.demo.model.response.ProjectResponse;
import com.example.demo.model.response.UserMemberResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.request.ProjectRequest;
import com.example.demo.model.response.ApiResponse;
import com.example.demo.service.ProjectService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;







@RestController
@RequestMapping("/api/projects")
@SecurityRequirement(name = "bearerAuth")
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }
   

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<ProjectDto>> createProject(@RequestBody ProjectRequest projectRequest) {
        return ResponseEntity.ok(new ApiResponse<>(
            "Project Created Successfully",
            projectService.createProject(projectRequest),
            LocalDateTime.now()
        ));
    }


    @GetMapping("/list")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<ListProjectResponse>>> listAllProjects() {
        return ResponseEntity.ok(new ApiResponse<>(
            "Project List Retrieved Successfully",
            projectService.listProject(),
            LocalDateTime.now()
        ));
    }
    @GetMapping("/get/{id}")
    public ResponseEntity<ApiResponse<ProjectResponse>> getProjectById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(new ApiResponse<>(
            "Project Retrieved Successfully",
            projectService.getProjectById(id),
            LocalDateTime.now()
        ));
    }

     @PutMapping("/update/{id}")
     public ResponseEntity<ApiResponse<ProjectDto>> updateProject(@PathVariable("id") Long id, @RequestBody ProjectRequest projectRequest) {
         return ResponseEntity.ok(new ApiResponse<>(
             "Project Updated Successfully",
             projectService.updateProject(id, projectRequest),
             LocalDateTime.now()
         ));
     }
    
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProject(@PathVariable("id") Long id) {
        projectService.deleteProjectById(id);
        return ResponseEntity.ok(new ApiResponse<>(
            "Project Deleted Successfully",
            null,
            LocalDateTime.now()
        ));
    }

    @GetMapping("/my-projects")
    public ResponseEntity<ApiResponse<List<ListProjectResponse>>> listMyProjects() {
        return ResponseEntity.ok(new ApiResponse<>(
            "My Projects Retrieved Successfully",
            projectService.listMyProjects(),
            LocalDateTime.now()
        ));
    }


    @GetMapping("/get/user/{userId}")
    public ResponseEntity<ApiResponse<List<ListProjectResponse>>> listProjectsByUserId(@PathVariable("userId") Long userId) {
        return ResponseEntity.ok(new ApiResponse<>(
            "Projects Retrieved Successfully",
            projectService.listProjectsByUserId(userId),
            LocalDateTime.now()
        ));
    }

    @PostMapping("/{projectId}/members/{userId}")
    public ResponseEntity<ApiResponse<ProjectDto>> addUserToProject(@PathVariable Long projectId, @RequestBody List<Long> userId) {
        return ResponseEntity.ok(new ApiResponse<>(
            "User Added to Project Successfully",
            projectService.addUserToProject(projectId, userId),
            LocalDateTime.now()
        ));
    }


    @GetMapping("/list/member/{projectId}")
    public ResponseEntity<ApiResponse<List<UserMemberResponse>>>listMemberByProjectId(@PathVariable("projectId") Long projectId){
        return new ResponseEntity<>(new ApiResponse<>(
                "Get list members by projectId successfully",
                projectService.listMembersByProjectId(projectId),
                LocalDateTime.now()
        ), HttpStatus.OK);
    }


    @DeleteMapping("/{projectId}/removeMember/{userId}")
    public ResponseEntity<ApiResponse<Void>>removeMemberFromProject(@PathVariable("projectId") Long projectId, @PathVariable("userId")Long userId){
        projectService.removeMemberFromProject(projectId, userId);
        return new ResponseEntity<>(new ApiResponse<>(
                "Remove member successfully",
                null,
                LocalDateTime.now()
        ),HttpStatus.OK);
    }
    
    
}