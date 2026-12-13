package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;
import java.util.List;

public record DeveloperWriteRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 255) String phoneNumber,
        @NotBlank @Size(max = 1000) String bio,
        @Size(max = 255) String city,
        @DecimalMin("0") @DecimalMax("60") Double yearsOfExperience,
        @Size(max = 255) String githubUrl,
        @Size(max = 255) String linkedInUrl,
        List<@NotNull @Positive Long> skillIds
) {}
