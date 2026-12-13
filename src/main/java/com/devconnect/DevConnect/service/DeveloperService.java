package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperWriteRequest;
import java.util.List;

public interface DeveloperService {
    List<DeveloperResponse> getAllDevelopers();

    DeveloperResponse getDeveloperById(Long id);

    List<DeveloperResponse> getDeveloperBySkill(String skill);

    DeveloperResponse createDeveloper(DeveloperWriteRequest request);

    DeveloperResponse replaceDeveloper(Long id, DeveloperWriteRequest request);

    DeveloperResponse updateDeveloper(Long id, DeveloperPatchRequest request);
}
