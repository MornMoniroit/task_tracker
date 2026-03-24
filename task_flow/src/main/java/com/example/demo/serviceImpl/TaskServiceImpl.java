package com.example.demo.serviceImpl;

import com.example.demo.model.dto.TaskDto;
import com.example.demo.model.entity.Project;
import com.example.demo.model.entity.Task;
import com.example.demo.model.entity.User;
import com.example.demo.model.request.TaskRequest;
import com.example.demo.model.response.TaskCountResponse;
import com.example.demo.model.response.TaskResponse;
import com.example.demo.repository.TaskRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.TaskCountCalculation;
import com.example.demo.service.TaskService;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.demo.model.enums.TaskStatus;
import com.example.demo.repository.ProjectRepository;
import org.webjars.NotFoundException;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private  final UserRepository userRepository;

    public TaskServiceImpl(TaskRepository taskRepository, ProjectRepository projectRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }


    private void recalcProjectCompletion(Long projectId) {
        List<Task> tasks = taskRepository.findByProjectId(projectId);
        int percent;
        if (!tasks.isEmpty()) {
            int sum = tasks.stream().mapToInt(Task::getProgress_percentage).sum();
            percent = sum / tasks.size();
        } else {
            percent = 0;
        }
        projectRepository.findById(projectId).ifPresent(p -> {
            p.setCompletePercentage(percent);
            projectRepository.save(p);
        });
    }

    @Override
    public TaskDto createTask(TaskRequest taskRequest) {
        Project project = projectRepository.findById(taskRequest.getProjectId())
                .orElseThrow(() -> new RuntimeException("Project not found with id: " + taskRequest.getProjectId()));
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));
        Task task = new Task();
        task.setTaskTitle(taskRequest.getTaskTitle());
        task.setTaskLevel(taskRequest.getTaskLevel());
        task.setTaskStatus(taskRequest.getTaskStatus());
        task.setCreateDate(taskRequest.getCreateDate());
        // determine progress based on enum value instead of comparing to string literals
        switch (taskRequest.getTaskStatus()) {
            case DONE:
                task.setProgress_percentage(100);
                break;
            case IN_PROGRESS:
                task.setProgress_percentage(50);
                break;
            default:
                task.setProgress_percentage(0);
        }
        task.setProject(project);
        task.setUser(user);
        List<User> assignees = userRepository.findAllById(taskRequest.getAssigneeIds());
        task.setAssignees(new HashSet<>(assignees));
        Task saved = taskRepository.save(task);
        // recompute completion for related project after persisting
        recalcProjectCompletion(project.getId());
        return saved.toDto();
    }

    @Override
    public List<TaskDto> getAllTasks() {
        return taskRepository.findAll().stream().map(Task::toDto).collect(Collectors.toList());
    }

//    @Override
//    public List<TaskDto> getTasksByProjectId(Long projectId) {
//        Optional<Project> project = projectRepository.findById(projectId);
//        if (project.isPresent()) {
//            return project.get().getTasks().stream().map(Task::toDto).collect(Collectors.toList());
//        } else {
//            throw new RuntimeException("Project not found with id: " + projectId);
//        }
//    }

    @Override
    public TaskDto updateTaskDto(Long taskId, TaskResponse taskResponse) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + taskId));
          Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
          String username = authentication.getName();
          if (!task.getUser().getUsername().equals(username)){
              throw new RuntimeException("You do not have permission to edit this task");
          }
        task.setTaskTitle(taskResponse.getTaskTitle());
        task.setTaskLevel(taskResponse.getTaskLevel());
        task.setTaskStatus(taskResponse.getTaskStatus());
       // task.setStartDate(taskResponse.getStartDate());
        // set progress based on enum constant
        switch (taskResponse.getTaskStatus()) {
            case DONE:
                task.setProgress_percentage(100);
                break;
            case IN_PROGRESS:
                task.setProgress_percentage(50);
                break;
            default:
                task.setProgress_percentage(0);
        }

        List<User> users = userRepository.findAllById(taskResponse.getAssigneeIds());
        task.setAssignees(new HashSet<>(users));
        Task saved = taskRepository.save(task);
        recalcProjectCompletion(task.getProject().getId());
        return saved.toDto();
    }

    @Override
    public TaskDto getTaskById(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + taskId)).toDto();
    }

    @Override
    public Void deleteTaskById(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + taskId));
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        if (task.getUser().getUsername().equals(username)){
            throw new RuntimeException("You do not have permission to delete this task");
        }
        taskRepository.deleteById(task.getId());
        recalcProjectCompletion(task.getProject().getId());
        return null;
    }

    @Override
    public Void updateTaskStatus(Long taskId, TaskStatus status) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + taskId));
        // set progress based on enum constant
        switch (status) {
            case DONE:
                task.setProgress_percentage(100);
                task.setEndDate(LocalDate.now());
                break;
            case IN_PROGRESS:
                task.setProgress_percentage(50);
                task.setStartDate(LocalDate.now());
                break;
            default:
                task.setProgress_percentage(0);
               // task.setCreateDate(null);
        }
        task.setTaskStatus(status);

         taskRepository.save(task);
        recalcProjectCompletion(task.getProject().getId());
        return null;
    }

    @Override
    public TaskDto assignUserToTask(Long taskId, List<Long> userId) {
        Task task = taskRepository.findById(taskId).orElseThrow(()->new NotFoundException("Task not found"));

        List<User> users = userRepository.findAllById(userId);
        task.getAssignees().clear();
        task.getAssignees().addAll(users);
        return taskRepository.save(task).toDto();
    }

    @Override
    public void removeAssignees(Long taskId, Long userId) {
        if (!taskRepository.existsById(taskId)) {
            throw new EntityNotFoundException("Task not found");
        }

        taskRepository.deleteAssigneeLink(taskId,userId);

    }

    @Override
    public TaskCountResponse countTaskByStatus(LocalDate startDate, LocalDate endDate) {
        //TaskCountCalculation countCalculation = taskRepository.countTasksByStatusAnDate(startDate,endDate);
        Integer progressCount = taskRepository.countInProgressTasks(startDate,endDate);
        Integer completeCount = taskRepository.countDoneTasks(startDate,endDate);
        Integer toDoCount = taskRepository.countToDoTasks(startDate,endDate);
        TaskCountResponse taskCountResponse = new TaskCountResponse();
        taskCountResponse.setProgress_count(progressCount);
        taskCountResponse.setComplete_count(completeCount);
        taskCountResponse.setTodo_count(toDoCount);
//        taskCountResponse.setProgress_count(countCalculation.getProgressCount() != null ? countCalculation.getProgressCount() : 0);
//        taskCountResponse.setComplete_count(countCalculation.getCompleteCount() !=null ? countCalculation.getCompleteCount() : 0);
//        taskCountResponse.setTodo_count(countCalculation.getTodoCount() !=null ? countCalculation.getTodoCount() : 0);
        return taskCountResponse;
    }
}
