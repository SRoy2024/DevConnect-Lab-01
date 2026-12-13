package com.devconnect.DevConnect.dto.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

// Null values and omitted fields leave the current value unchanged.
public record ProjectPatchRequest(
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 255) String projectTitle,
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 255) String projectDescription,
        @Size(max = 255) String gitHubUrl,
        @Positive Long projectOwnerId,
        List<@NotBlank @Size(max = 255) String> skills,
        List<@NotNull @Positive Long> techStackIds,
        List<@NotNull @Valid ProjectMemberRequest> members
) {}
