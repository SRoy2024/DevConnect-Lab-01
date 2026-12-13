package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.ProjectMemberRequest;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectWriteRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public ProjectResponse getProjectById(Long projectId) {
        return toResponse(findProject(projectId));
    }

    @Override
    public List<ProjectResponse> getProjectBySkill(String skill) {
        return projectRepository.findBySkillName(skill).stream().map(this::toResponse).toList();
    }

    @Override
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found: " + developerId);
        }
        return projectRepository.findByDeveloperId(developerId).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(ProjectWriteRequest request) {
        return writeProject(new Project(), request);
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, ProjectWriteRequest request) {
        return writeProject(findProject(projectId), request);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, ProjectPatchRequest request) {
        Project project = findProject(projectId);
        if (request.projectTitle() != null) {
            project.setProjectTitle(request.projectTitle());
        }
        if (request.projectDescription() != null) {
            project.setProjectDescription(request.projectDescription());
        }
        if (request.gitHubUrl() != null) {
            project.setGitHubUrl(request.gitHubUrl());
        }
        if (request.projectOwnerId() != null) {
            project.setProjectOwner(findReferencedDeveloper(request.projectOwnerId()));
        }
        if (request.skills() != null) {
            replaceSkillNames(project, request.skills());
        }
        if (request.techStackIds() != null) {
            replaceTechStack(project, request.techStackIds());
        }
        if (request.members() != null) {
            replaceMembers(project, request.members());
        }
        return save(project);
    }

    private ProjectResponse writeProject(Project project, ProjectWriteRequest request) {
        project.setProjectTitle(request.projectTitle());
        project.setProjectDescription(request.projectDescription());
        project.setGitHubUrl(request.gitHubUrl());
        project.setProjectOwner(findReferencedDeveloper(request.projectOwnerId()));
        replaceSkillNames(project, request.skills() == null ? List.of() : request.skills());
        replaceTechStack(project, request.techStackIds() == null ? List.of() : request.techStackIds());
        replaceMembers(project, request.members() == null ? List.of() : request.members());
        return save(project);
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found: " + id));
    }

    private Developer findReferencedDeveloper(Long id) {
        return developerRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown developer ID: " + id));
    }

    private void replaceSkillNames(Project project, List<String> names) {
        List<String> skills = names.stream().map(String::strip).distinct().toList();
        project.getSkills().clear();
        project.getSkills().addAll(skills);
    }

    private void replaceTechStack(Project project, List<Long> requestedIds) {
        List<Long> ids = requestedIds.stream().distinct().toList();
        List<Skill> skills = skillRepository.findAllById(ids);
        if (skills.size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more tech stack IDs do not exist");
        }
        project.getTechStack().clear();
        project.getTechStack().addAll(skills);
    }

    private void replaceMembers(Project project, List<ProjectMemberRequest> requests) {
        Map<Long, ProjectMemberRequest> desired = new LinkedHashMap<>();
        for (ProjectMemberRequest request : requests) {
            if (desired.putIfAbsent(request.developerId(), request) != null) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Developer appears more than once in members: " + request.developerId());
            }
        }

        Map<Long, Developer> developers = new HashMap<>();
        for (Developer developer : developerRepository.findAllById(desired.keySet())) {
            developers.put(developer.getId(), developer);
        }
        if (developers.size() != desired.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more member IDs do not exist");
        }

        Map<Long, ProjectMember> existing = new HashMap<>();
        for (ProjectMember member : project.getMembers()) {
            existing.put(member.getDeveloper().getId(), member);
        }
        project.getMembers().removeIf(member -> !desired.containsKey(member.getDeveloper().getId()));

        for (ProjectMemberRequest request : desired.values()) {
            ProjectMember member = existing.get(request.developerId());
            if (member == null) {
                member = new ProjectMember();
                member.setProject(project);
                member.setDeveloper(developers.get(request.developerId()));
                member.setRole(request.role());
                project.getMembers().add(member);
            } else {
                member.setRole(request.role());
            }
        }
    }

    private ProjectResponse save(Project project) {
        try {
            return toResponse(projectRepository.saveAndFlush(project));
        } catch (DataIntegrityViolationException exception) {
            if (exception.getMostSpecificCause() instanceof SQLException cause
                    && "23505".equals(cause.getSQLState())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Project membership already exists", exception);
            }
            throw exception;
        }
    }

    private ProjectResponse toResponse(Project project) {
        List<ProjectResponse.MemberSummary> members = project.getMembers().stream()
                .map(member -> new ProjectResponse.MemberSummary(
                        member.getDeveloper().getId(), member.getRole(), member.getJoinedAt()))
                .sorted(Comparator.comparing(ProjectResponse.MemberSummary::developerId))
                .toList();
        return new ProjectResponse(
                project.getProjectId(), project.getProjectTitle(), project.getProjectDescription(),
                project.getGitHubUrl(), project.getProjectOwner().getId(),
                project.getSkills().stream().sorted().toList(),
                project.getTechStack().stream().map(Skill::getId).distinct().sorted().toList(),
                members, project.getProjectCreatedAt());
    }
}
