package com.example.demo.model.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.example.demo.model.dto.ProjectDto;
import com.example.demo.model.enums.ProjectStatus;


import com.example.demo.model.response.ListProjectResponse;
import com.example.demo.model.response.ProjectResponse;
import com.example.demo.model.response.TaskInProjectResponse;
import com.example.demo.model.response.UserMemberResponse;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "projects")
public class Project {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "project_name", nullable = false)
	private String projectName;

	@Column(columnDefinition = "TEXT")
	private String description;

	@Column(name = "start_date")
	private LocalDate startDate;

	@Enumerated(EnumType.STRING)
	private ProjectStatus projectStatus;

	@Column(name = "complete_percentage")
	private Integer completePercentage;

	@OneToMany(mappedBy= "project", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Task> tasks = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToMany
    @JoinTable(
            name = "project_members",
            joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> members = new HashSet<>();


    public ProjectDto toDto(){
        Set<UserMemberResponse> memberDetails = this.members.stream()
                .map(user -> new UserMemberResponse(
                        user.getId(),
                        user.getUsername(),
                        user.getUserImg()
                ))
                .collect(Collectors.toSet());

// 2. Map the single owner (User -> UserMemberResponse)
        UserMemberResponse ownerDetail = null;
        if (this.user != null) {
            ownerDetail = new UserMemberResponse(
                    this.user.getId(),
                    this.user.getUsername(),
                    this.user.getUserImg()
            );
        }
        return new ProjectDto(this.id, this.projectName, this.description, this.startDate, this.projectStatus, this.completePercentage, ownerDetail , memberDetails);
    }

    public ProjectResponse toResponse(){
        Set<UserMemberResponse> memberDetails = this.members.stream()
                .map(user -> new UserMemberResponse(
                        user.getId(),
                        user.getUsername(),
                        user.getUserImg()
                ))
                .collect(Collectors.toSet());

// 2. Map the single owner (User -> UserMemberResponse)
        UserMemberResponse ownerDetail = null;
        if (this.user != null) {
            ownerDetail = new UserMemberResponse(
                    this.user.getId(),
                    this.user.getUsername(),
                    this.user.getUserImg()
            );
        }
        List<TaskInProjectResponse> taskDetails = this.tasks.stream()
                .map(task -> new TaskInProjectResponse(
                        task.getId(),
                        task.getTaskTitle(),
                        task.getTaskLevel(),
                        task.getTaskStatus(),
                        task.toDto().getAssignees()
                ))
                .collect(Collectors.toList());
        return new ProjectResponse(this.id, this.projectName, this.description, this.startDate, this.projectStatus, this.completePercentage, ownerDetail , taskDetails,memberDetails);
    }

  public   ListProjectResponse toListProjectResponse(){
        Integer memberCount = (this.members !=null) ? this.members.size() : 0;
        return new ListProjectResponse(this.id, this.projectName,this.description,this.projectStatus,this.completePercentage,memberCount);
    }

	
}
