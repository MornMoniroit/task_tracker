package com.example.demo.serviceImpl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.example.demo.model.dto.ProjectDto;
import com.example.demo.model.response.ListProjectResponse;
import com.example.demo.model.response.ProjectResponse;
import com.example.demo.model.response.UserMemberResponse;
import com.example.demo.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.demo.model.entity.Project;
import com.example.demo.model.entity.User;
import com.example.demo.model.request.ProjectRequest;
import com.example.demo.repository.ProjectRepository;
import com.example.demo.service.ProjectService;
import com.example.demo.service.UserService;
import org.webjars.NotFoundException;

@Service
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final UserService userService;
    private final UserRepository userRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, UserService userService, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userService = userService;
        this.userRepository = userRepository;
    }
    @Override
    public ProjectDto createProject(ProjectRequest projectRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));

        Project project = projectRequest.toEntity();
        project.setUser(user);
        return projectRepository.save(project).toDto();
    }
    @Override
    public List<ListProjectResponse> listProject() {
        return projectRepository.findAll().stream().map(p -> {
            // recalc before converting, in case database value is stale
            if (p.getTasks() != null && !p.getTasks().isEmpty()) {
                int sum = p.getTasks().stream().mapToInt(t -> t.getProgress_percentage() == null ? 0 : t.getProgress_percentage()).sum();
                p.setCompletePercentage(sum / p.getTasks().size());
            } else {
                p.setCompletePercentage(0);
            }
            return p.toListProjectResponse();
        }).collect(Collectors.toList());
    }
    @Override
    public ProjectResponse getProjectById(Long id) {
        Project p = projectRepository.findById(id).orElseThrow(() -> new RuntimeException("Project not found"));
        if (p.getTasks() != null && !p.getTasks().isEmpty()) {
            int sum = p.getTasks().stream().mapToInt(t -> t.getProgress_percentage() == null ? 0 : t.getProgress_percentage()).sum();
            p.setCompletePercentage(sum / p.getTasks().size());
        } else {
            p.setCompletePercentage(0);
        }
        return p.toResponse();
    }
     @Override
     public ProjectDto updateProject(Long id, ProjectRequest projectRequest) {
         Optional<Project> optionalProject = projectRepository.findById(id);
         if (optionalProject.isPresent()) {
             Project project = optionalProject.get();
             Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
             String username = authentication.getName();
             if (!project.getUser().getUsername().equals(username)){
                 throw new RuntimeException("You do not have permission to update this project");
             }
             project.setProjectName(projectRequest.getProjectName());
             project.setDescription(projectRequest.getDescription());
             project.setStartDate(projectRequest.getStartDate());
             project.setProjectStatus(projectRequest.getProjectStatus());
             return projectRepository.save(project).toDto();
         } else {
             throw new RuntimeException("Project not found with id: " + id);
         }
     }
     @Override
     public Void deleteProjectById(Long id) {
            Project project = projectRepository.findById(id).orElseThrow(()-> new RuntimeException("Project not found with id: " + id));
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
         if (!project.getUser().getUsername().equals(username)) {
             throw new RuntimeException("You do not have permission to delete this project");
         }
            projectRepository.deleteById(project.getId());
            return null;
     }
     @Override
     public List<ListProjectResponse> listMyProjects() {
         Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
         String username = authentication.getName();
         User user = userService.findByUsername(username)
                 .orElseThrow(() -> new RuntimeException("User not found with username: " + username));
         return projectRepository.findByUserId(user.getId()).stream()
                 .map(Project::toListProjectResponse)
                 .collect(Collectors.toList());
     }
     @Override
     public List<ListProjectResponse> listProjectsByUserId(Long userId) {
        return projectRepository.findByUserId(userId).stream()
                .map(Project::toListProjectResponse)
                .collect(Collectors.toList());
     }

     @Override
     public ProjectDto addUserToProject(Long projectId, List<Long> userId) {
         Project project = projectRepository.findById(projectId)
                 .orElseThrow(() -> new RuntimeException("Project not found with id: " + projectId));

         List<User> usersToAdd = userRepository.findAllById(userId);

         project.getMembers().addAll(usersToAdd);
         return projectRepository.save(project).toDto();
     }

    @Override
    public List<UserMemberResponse> listMembersByProjectId(Long projectId) {

        Project project = projectRepository.findById(projectId).orElseThrow(()-> new NotFoundException("Project not found"));

        List<User> memberList = userRepository.findMembersByProject(project.getId());
        return memberList.stream().map(members -> new UserMemberResponse(
                members.getId(),
                members.getUsername(),
                members.getUserImg()
        )).collect(Collectors.toList());
    }

    @Override
    public void removeMemberFromProject(Long projectId, Long userId) {
        Project project = projectRepository.findById(projectId).orElseThrow(()-> new EntityNotFoundException("Project not found"));
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        if (!project.getUser().getUsername().equals(username)){
            throw new RuntimeException("You do not have permission to remove or add member to this project");
        }
        projectRepository.deleteMemberProject(project.getId(), userId);
    }
}
