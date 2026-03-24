package com.example.demo.repository;

import java.awt.print.Pageable;
import java.time.LocalDate;
import java.util.List;

import com.example.demo.model.entity.Project;
import com.example.demo.service.TaskCountCalculation;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.model.entity.Task;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    // used to compute progress percentages for a project
    List<Task> findByProjectId(Long projectId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query(value = "DELETE FROM task_assignees WHERE task_id = :taskId AND user_id = :userId", nativeQuery = true)
    void deleteAssigneeLink(@Param("taskId") Long taskId, @Param("userId") Long userId);


    @Query("SELECT COUNT(t) FROM Task t where t.taskStatus = 'IN_PROGRESS' " +
            "AND t.startDate BETWEEN :start_date AND :end_date")
    Integer countInProgressTasks(@Param("start_date")LocalDate start_date, @Param("end_date")LocalDate end_date);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.taskStatus = 'DONE'" +
            "AND t.endDate BETWEEN :start_date AND :end_date")
    Integer countDoneTasks(@Param("start_date")LocalDate start_date, @Param("end_date") LocalDate end_date);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.taskStatus = 'TODO' " +
            "AND t.createDate BETWEEN :start_date AND :end_date")
    Integer countToDoTasks(@Param("start_date")LocalDate start_date, @Param("end_date") LocalDate end_date);



//    @Query(value = "SELECT " +
//            "SUM(CASE WHEN task_status = 'IN_PROGRESS' AND end_date BETWEEN :start_date AND :end_date THEN 1 ELSE 0 END) AS progress_count, " +
//            "SUM(CASE WHEN task_status = 'DONE' AND end_date BETWEEN :start_date AND :end_date THEN 1 ELSE 0 END) AS done_count, " +
//            "SUM(CASE WHEN task_status = 'TODO' AND start_date BETWEEN :start_date AND :end_date THEN 1 ELSE 0 END) AS todo_count " +
//            "FROM tasks", nativeQuery = true)
//    TaskCountCalculation countTasksByStatusAnDate(@Param("start_date")LocalDate start_date, @Param("end_date") LocalDate end_date);

}
