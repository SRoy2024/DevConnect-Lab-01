package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperWriteRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public DeveloperResponse getDeveloperById(Long id) {
        return toResponse(findDeveloper(id));
    }

    @Override
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(DeveloperWriteRequest request) {
        return writeProfile(new Developer(), request);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, DeveloperWriteRequest request) {
        return writeProfile(findDeveloper(id), request);
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, DeveloperPatchRequest request) {
        Developer developer = findDeveloper(id);
        String email = Objects.requireNonNullElse(request.email(), developer.getEmail());
        String phoneNumber = Objects.requireNonNullElse(request.phoneNumber(), developer.getPhoneNumber());
        checkDuplicates(id, email, phoneNumber);

        if (request.skillIds() != null) {
            replaceSkills(developer, request.skillIds());
        }
        developer.setEmail(email);
        developer.setPhoneNumber(phoneNumber);
        if (request.name() != null) developer.setName(request.name());
        if (request.bio() != null) developer.setBio(request.bio());
        if (request.city() != null) developer.setCity(request.city());
        if (request.yearsOfExperience() != null) developer.setYearsOfExperience(request.yearsOfExperience());
        if (request.githubUrl() != null) developer.setGithubInURL(request.githubUrl());
        if (request.linkedInUrl() != null) developer.setLinkedInURL(request.linkedInUrl());

        return save(developer);
    }

    private DeveloperResponse writeProfile(Developer developer, DeveloperWriteRequest request) {
        checkDuplicates(developer.getId(), request.email(), request.phoneNumber());
        replaceSkills(developer, request.skillIds() == null ? List.of() : request.skillIds());
        developer.setName(request.name());
        developer.setEmail(request.email());
        developer.setPhoneNumber(request.phoneNumber());
        developer.setBio(request.bio());
        developer.setCity(request.city());
        developer.setYearsOfExperience(request.yearsOfExperience());
        developer.setGithubInURL(request.githubUrl());
        developer.setLinkedInURL(request.linkedInUrl());
        return save(developer);
    }

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found: " + id));
    }

    private void replaceSkills(Developer developer, List<Long> requestedIds) {
        List<Long> ids = requestedIds.stream().distinct().toList();
        List<Skill> skills = skillRepository.findAllById(ids);
        if (skills.size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more skill IDs do not exist");
        }
        developer.getSkills().clear();
        developer.getSkills().addAll(skills);
    }

    private void checkDuplicates(Long id, String email, String phoneNumber) {
        if (developerRepository.findByEmail(email).filter(other -> !other.getId().equals(id)).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }
        if (developerRepository.findByPhoneNumber(phoneNumber)
                .filter(other -> !other.getId().equals(id)).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number is already registered");
        }
    }

    private DeveloperResponse save(Developer developer) {
        try {
            return toResponse(developerRepository.saveAndFlush(developer));
        } catch (DataIntegrityViolationException exception) {
            // PostgreSQL also enforces uniqueness when simultaneous requests pass the pre-check.
            if (exception.getMostSpecificCause() instanceof SQLException cause
                    && "23505".equals(cause.getSQLState())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer already exists", exception);
            }
            throw exception;
        }
    }

    private DeveloperResponse toResponse(Developer developer) {
        return new DeveloperResponse(
                developer.getId(), developer.getName(), developer.getEmail(), developer.getPhoneNumber(),
                developer.getBio(), developer.getCity(), developer.getYearsOfExperience(),
                developer.getGithubInURL(), developer.getLinkedInURL(),
                developer.getSkills().stream().map(Skill::getId).distinct().sorted().toList(),
                developer.getCreatedAt(), developer.getUpdatedAt());
    }
}
