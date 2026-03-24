package com.example.demo.service;

import java.time.LocalDate;
import java.util.List;

import com.example.demo.model.dto.TaskDto;
import com.example.demo.model.enums.TaskStatus;
import com.example.demo.model.request.TaskRequest;
import com.example.demo.model.response.TaskCountResponse;
import com.example.demo.model.response.TaskResponse;

public interface TaskService {

     TaskDto createTask(TaskRequest taskRequest);
     List<TaskDto> getAllTasks();
    // List<TaskDto> getTasksByProjectId(Long projectId);
     TaskDto updateTaskDto(Long taskId, TaskResponse taskResponse);
     TaskDto getTaskById(Long taskId);
     Void deleteTaskById(Long taskId);
     Void updateTaskStatus(Long taskId, TaskStatus status);
     TaskDto assignUserToTask(Long taskId, List<Long> userId);
     void removeAssignees(Long taskId, Long userId);
     TaskCountResponse countTaskByStatus(LocalDate startDate, LocalDate endDate);
}
