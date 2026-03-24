package com.example.demo.model.response;

import com.example.demo.model.entity.Task;
import com.example.demo.model.enums.ProjectStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ProjectResponse {
    private Long id;
    private String projectName;
    private String description;
    private LocalDate startDate;
    private ProjectStatus projectStatus;
    private Integer completePercentage;
    private UserMemberResponse owner;
    private List<TaskInProjectResponse> taskList = new ArrayList<>();
    private Set<UserMemberResponse> members;

}
