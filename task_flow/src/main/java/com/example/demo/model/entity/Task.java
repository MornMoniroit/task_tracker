package com.example.demo.model.entity;

import com.example.demo.model.dto.TaskDto;
import com.example.demo.model.enums.TaskLevel;
import com.example.demo.model.enums.TaskStatus;

import com.example.demo.model.response.UserMemberResponse;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "tasks")
public class Task {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "task_title", nullable = false)
	private String taskTitle;

	@Enumerated(EnumType.STRING)
	private TaskLevel taskLevel;

	@Enumerated(EnumType.STRING)	
	private TaskStatus taskStatus;

    @Column(name = "create_date")
    private LocalDate createDate;
	
    @Column(name = "progress_percentage", nullable = false)
	private Integer progress_percentage;
    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;


    @ManyToOne
	@JoinColumn(name = "project_id")
	private Project project;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToMany
    @JoinTable(
            name = "task_assignees",
            joinColumns = @JoinColumn(name = "task_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> assignees = new HashSet<>();

    public TaskDto toDto(){
        Set<UserMemberResponse> usersId = this.assignees.stream().map(users ->  new UserMemberResponse(
                users.getId(),
                users.getUsername(),
                users.getUserImg()
                )
        ).collect(Collectors.toSet());
        UserMemberResponse ownerDetail = null;
        if (this.user != null) {
            ownerDetail = new UserMemberResponse(
                    this.user.getId(),
                    this.user.getUsername(),
                    this.user.getUserImg()
            );
        }
        return new TaskDto(this.id, this.taskTitle, this.taskLevel.name(), this.taskStatus.name(), this.createDate, this.progress_percentage,this.startDate,this.endDate, this.project.getId(),ownerDetail, usersId);
    }
	
}
