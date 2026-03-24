package com.example.demo.model.response;

import com.example.demo.model.enums.ProjectStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ListProjectResponse {
    private Long id;
    private String projectName;
    private String description;
    private ProjectStatus projectStatus;
    private Integer completePercentage;
    private Integer membersCount;
}
