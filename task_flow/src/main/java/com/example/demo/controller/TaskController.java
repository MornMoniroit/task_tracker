package com.example.demo.controller;

import com.example.demo.model.response.TaskCountResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.dto.TaskDto;
import com.example.demo.model.request.TaskRequest;
import com.example.demo.model.response.ApiResponse;
import com.example.demo.model.response.TaskResponse;
import com.example.demo.service.TaskService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;

import com.example.demo.model.enums.TaskStatus;




@RestController
@RequestMapping("/api/tasks")
@SecurityRequirement(name = "bearerAuth")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<TaskDto>> createTask(@RequestBody TaskRequest taskRequest) {
        return new ResponseEntity<>(new ApiResponse<>(
            "Task Created Successfully",
            taskService.createTask(taskRequest),
            LocalDateTime.now()
        ),HttpStatus.OK);
}

@GetMapping("/list")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<ApiResponse<List<TaskDto>>> getAllTasks() {
    return new ResponseEntity<>(new ApiResponse<>(
        "Tasks retrieved successfully",
        taskService.getAllTasks(),
        LocalDateTime.now()
    ), HttpStatus.OK);
}
//@GetMapping("/list/task/project/{projectId}")
//public ResponseEntity<ApiResponse<List<TaskDto>>> getTasksByProjectId(@PathVariable("projectId") Long projectId) {
//    return new ResponseEntity<>(new ApiResponse<>(
//        "Tasks retrieved successfully",
//        taskService.getTasksByProjectId(projectId),
//        LocalDateTime.now()
//    ), HttpStatus.OK);
//}

@PutMapping("/update/{id}")
public ResponseEntity<ApiResponse<TaskDto>> updateTask(@PathVariable("id") Long taskId, @RequestBody TaskResponse taskResponse) {
    return new ResponseEntity<>(new ApiResponse<>(
        "Task updated successfully",
        taskService.updateTaskDto(taskId, taskResponse),
        LocalDateTime.now()
    ), HttpStatus.OK);
}

@GetMapping("/get/{id}")
public ResponseEntity<ApiResponse<TaskDto>> getTaskById(@PathVariable("id") Long taskId) {
    return new ResponseEntity<>(new ApiResponse<>(
        "Task retrieved successfully",
        taskService.getTaskById(taskId),
        LocalDateTime.now()
    ), HttpStatus.OK);
}


 @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTaskById(@PathVariable("id") Long taskId) {
        taskService.deleteTaskById(taskId);
        return new ResponseEntity<>(new ApiResponse<>(
            "Task deleted successfully",
            null,
            LocalDateTime.now()
        ), HttpStatus.OK);
    }

    @PutMapping("/update/status/{id}")
    public ResponseEntity<ApiResponse<Void>> updateTaskStatus(@PathVariable("id") Long taskId, @RequestParam TaskStatus status) {
        taskService.updateTaskStatus(taskId, status);
        return new ResponseEntity<>(new ApiResponse<>(
            "Task status updated successfully",
            null,
            LocalDateTime.now()
        ), HttpStatus.OK);
}

    @PutMapping("/{taskId}/assignees/{userId}")
    public ResponseEntity<ApiResponse<TaskDto>> addAssigneeToTask(@PathVariable Long taskId, @RequestBody List<Long> userId) {
        return new ResponseEntity<>(new ApiResponse<>(
                "Add assignee to task successfully",
                taskService.assignUserToTask(taskId, userId),
                LocalDateTime.now()
        ), HttpStatus.OK);
    }
    
    @DeleteMapping("/{taskId}/remove/assignee/{userId}")
    public ResponseEntity<ApiResponse<Void>>removeAssigneeFromTask(@PathVariable("taskId") Long taskId, @PathVariable("userId") Long userId){
        taskService.removeAssignees(taskId, userId);
        return new ResponseEntity<>(new ApiResponse<>(
                "Remove assignee from task successfully",
                null,
                LocalDateTime.now()
        ),HttpStatus.OK);
    }

    @GetMapping("/statistic")
    public ResponseEntity<ApiResponse<TaskCountResponse>>getCountTaskStatus(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)LocalDate startDate,
                                                                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate){
        return new ResponseEntity<>(new ApiResponse<>(
                "Count task successfully",
                taskService.countTaskByStatus(startDate,endDate),
                LocalDateTime.now()
        ),HttpStatus.OK);
    }
}
