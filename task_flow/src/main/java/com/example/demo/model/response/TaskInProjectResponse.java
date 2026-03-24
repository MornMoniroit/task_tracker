package com.example.demo.model.response;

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
public class TaskInProjectResponse {
    private Long id;
    private String taskTitle;
    private TaskLevel taskLevel;
    private TaskStatus taskStatus;
    private Set<UserMemberResponse> assignees ;
}
