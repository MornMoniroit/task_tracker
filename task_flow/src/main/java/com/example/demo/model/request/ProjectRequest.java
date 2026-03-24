package com.example.demo.model.request;

import java.time.LocalDate;

import java.util.HashSet;
import com.example.demo.model.entity.Project;
import com.example.demo.model.enums.ProjectStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ProjectRequest {
    private String projectName;
    private String description;
    private LocalDate startDate;
    private ProjectStatus projectStatus;

    public Project toEntity(){
        return new Project(null, this.projectName, this.description, this.startDate, this.projectStatus, 0, null, null, new HashSet<>());
    }
}
