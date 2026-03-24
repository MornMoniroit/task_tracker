package com.example.demo.model.request;

import com.example.demo.model.entity.Project;
import com.example.demo.model.entity.Task;
import com.example.demo.model.enums.TaskLevel;
import com.example.demo.model.enums.TaskStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TaskRequest {
    private String taskTitle;
    private TaskLevel taskLevel;
    private LocalDate createDate;
    private Long projectId;
    private TaskStatus taskStatus;
    private Set<Long> assigneeIds;
    public Task toEntity(){
        Project project = new Project();
        project.setId(this.projectId);
        return new Task(null, this.taskTitle, this.taskLevel, this.taskStatus,this.createDate, 0, null,null, project,null, null);
    }
}

