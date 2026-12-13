package com.devconnect.DevConnect.dto.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record ProjectWriteRequest(
        @NotBlank @Size(max = 255) String projectTitle,
        @NotBlank @Size(max = 255) String projectDescription,
        @Size(max = 255) String gitHubUrl,
        @NotNull @Positive Long projectOwnerId,
        List<@NotBlank @Size(max = 255) String> skills,
        List<@NotNull @Positive Long> techStackIds,
        List<@NotNull @Valid ProjectMemberRequest> members
) {}
