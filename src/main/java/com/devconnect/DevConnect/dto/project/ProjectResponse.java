package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectMemberRole;
import java.time.LocalDateTime;
import java.util.List;

public record ProjectResponse(
        Long projectId,
        String projectTitle,
        String projectDescription,
        String gitHubUrl,
        Long projectOwnerId,
        List<String> skills,
        List<Long> techStackIds,
        List<MemberSummary> members,
        LocalDateTime projectCreatedAt
) {
    public record MemberSummary(Long developerId, ProjectMemberRole role, LocalDateTime joinedAt) {}
}
