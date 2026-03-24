package com.example.demo.model.dto;

import com.example.demo.model.enums.ProjectStatus;
import com.example.demo.model.response.UserMemberResponse;
import com.example.demo.model.response.UserResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ProjectDto {
    private Long id;
    private String projectName;
    private String description;
    private LocalDate startDate;
    private ProjectStatus projectStatus;
    private Integer completePercentage;
    private UserMemberResponse owner;
    private Set<UserMemberResponse> members;
}
