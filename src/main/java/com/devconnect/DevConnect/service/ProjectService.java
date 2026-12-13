package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.ProjectPatchRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectWriteRequest;
import java.util.List;

public interface ProjectService {
    List<ProjectResponse> getAllProjects();

    ProjectResponse getProjectById(Long projectId);

    List<ProjectResponse> getProjectBySkill(String skill);

    List<ProjectResponse> getProjectByDeveloperId(Long developerId);

    ProjectResponse createProject(ProjectWriteRequest request);

    ProjectResponse replaceProject(Long projectId, ProjectWriteRequest request);

    ProjectResponse updateProject(Long projectId, ProjectPatchRequest request);
}
