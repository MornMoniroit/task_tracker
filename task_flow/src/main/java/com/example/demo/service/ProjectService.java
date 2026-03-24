package com.example.demo.service;

import java.util.List;

import com.example.demo.model.dto.ProjectDto;
import com.example.demo.model.request.ProjectRequest;
import com.example.demo.model.response.ListProjectResponse;
import com.example.demo.model.response.ProjectResponse;
import com.example.demo.model.response.UserMemberResponse;


public interface ProjectService {
  ProjectDto createProject(ProjectRequest projectRequest);
  List<ListProjectResponse> listProject();
    ProjectResponse getProjectById(Long id);
  ProjectDto updateProject(Long id, ProjectRequest projectRequest);
  Void deleteProjectById(Long id);
  List<ListProjectResponse> listProjectsByUserId(Long userId);
    List<ListProjectResponse> listMyProjects();
    ProjectDto addUserToProject(Long projectId, List<Long> userId);

    List<UserMemberResponse> listMembersByProjectId(Long projectId);
    void removeMemberFromProject(Long projectId, Long userId);
}
