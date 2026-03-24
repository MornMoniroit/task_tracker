package com.example.demo.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.model.entity.Project;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    @Query("SELECT p FROM Project p LEFT JOIN FETCH p.tasks WHERE p.id = :id")
    Project findWithTasksById(@Param("id") Long id);

    List<Project> findByUserId(Long userId);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM project_members WHERE project_id= :projectId AND user_id= :userId", nativeQuery = true)
    void deleteMemberProject(@Param("projectId")Long projectId, @Param("userId")Long userId);



}
