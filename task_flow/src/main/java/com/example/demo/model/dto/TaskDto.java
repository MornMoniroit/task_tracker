package com.example.demo.model.dto;

import com.example.demo.model.response.UserMemberResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TaskDto {

    private Long id;
    private String taskTitle;
    private String taskLevel;
    private String taskStatus;
    private LocalDate createDate;
    private Integer progress_percentage;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long projectId;
    private UserMemberResponse owner;
    private Set<UserMemberResponse> assignees ;

}
