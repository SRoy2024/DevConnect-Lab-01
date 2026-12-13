package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;
import java.util.List;

// A null value has the same effect as omitting the field.
public record DeveloperPatchRequest(
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 100) String name,
        @Pattern(regexp = "(?s).*\\S.*") @Email @Size(max = 255) String email,
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 255) String phoneNumber,
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 1000) String bio,
        @Size(max = 255) String city,
        @DecimalMin("0") @DecimalMax("60") Double yearsOfExperience,
        @Size(max = 255) String githubUrl,
        @Size(max = 255) String linkedInUrl,
        List<@NotNull @Positive Long> skillIds
) {}
