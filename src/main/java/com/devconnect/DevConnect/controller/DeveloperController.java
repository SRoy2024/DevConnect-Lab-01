package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperWriteRequest;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {
    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @GetMapping
    public List<DeveloperResponse> getAllDevelopers() {
        return developerService.getAllDevelopers();
    }

    @GetMapping("/{id}")
    public DeveloperResponse getDeveloperById(@PathVariable Long id) {
        return developerService.getDeveloperById(id);
    }

    @GetMapping("/search")
    public List<DeveloperResponse> getDevelopersBySkill(@RequestParam String skill) {
        return developerService.getDeveloperBySkill(skill);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeveloperResponse createDeveloper(@Valid @RequestBody DeveloperWriteRequest request) {
        return developerService.createDeveloper(request);
    }

    @PutMapping("/{id}")
    public DeveloperResponse replaceDeveloper(
            @PathVariable Long id, @Valid @RequestBody DeveloperWriteRequest request) {
        return developerService.replaceDeveloper(id, request);
    }

    @PatchMapping("/{id}")
    public DeveloperResponse updateDeveloper(
            @PathVariable Long id, @Valid @RequestBody DeveloperPatchRequest request) {
        return developerService.updateDeveloper(id, request);
    }
}
