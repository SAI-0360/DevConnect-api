package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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
        return developerRepository.findAll().stream()
                .map(DeveloperResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public DeveloperResponse getDeveloperById(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return DeveloperResponse.from(developer);
    }

    @Override
    public List<DeveloperResponse> getDevelopersBySkill(String skill) {
        List<Developer> developers = isBlank(skill)
                ? developerRepository.findAll()
                : developerRepository.findDevelopersBySkill(skill);

        return developers.stream()
                .map(DeveloperResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        if (request == null || isBlank(request.getName()) || isBlank(request.getEmail())
                || isBlank(request.getPhoneNumber()) || isBlank(request.getBio())) {
            throw new IllegalArgumentException("name, email, phoneNumber, and bio are required");
        }

        validateUniqueFields(
                request.getEmail(),
                request.getPhoneNumber(),
                request.getLinkedInURL(),
                request.getGithubInURL(),
                null
        );

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setLinkedInURL(request.getLinkedInURL());
        developer.setGithubInURL(request.getGithubInURL());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolveSkills(request.getSkillIds()));

        Developer saved = developerRepository.save(developer);
        return DeveloperResponse.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long developerId, UpdateDeveloperRequest request) {
        Developer existing = findDeveloperOrThrow(developerId);

        if (request == null || isBlank(request.getName()) || isBlank(request.getEmail())
                || isBlank(request.getPhoneNumber()) || isBlank(request.getBio())) {
            throw new IllegalArgumentException("name, email, phoneNumber, and bio are required for PUT");
        }

        validateUniqueFields(
                request.getEmail(),
                request.getPhoneNumber(),
                request.getLinkedInURL(),
                request.getGithubInURL(),
                developerId
        );

        existing.setName(request.getName());
        existing.setEmail(request.getEmail());
        existing.setPhoneNumber(request.getPhoneNumber());
        existing.setBio(request.getBio());
        existing.setCity(request.getCity());
        existing.setLinkedInURL(request.getLinkedInURL());
        existing.setGithubInURL(request.getGithubInURL());
        existing.setYearsOfExperience(request.getYearsOfExperience());
        existing.setSkills(resolveSkills(request.getSkillIds()));

        Developer saved = developerRepository.save(existing);
        return DeveloperResponse.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long developerId, PatchDeveloperRequest request) {
        Developer existing = findDeveloperOrThrow(developerId);

        if (request != null) {
            validateUniqueFields(
                    request.getEmail(),
                    request.getPhoneNumber(),
                    request.getLinkedInURL(),
                    request.getGithubInURL(),
                    developerId
            );

            if (request.getName() != null) {
                if (request.getName().isBlank()) {
                    throw new IllegalArgumentException("name cannot be blank");
                }
                existing.setName(request.getName());
            }
            if (request.getEmail() != null) {
                if (request.getEmail().isBlank()) {
                    throw new IllegalArgumentException("email cannot be blank");
                }
                existing.setEmail(request.getEmail());
            }
            if (request.getPhoneNumber() != null) {
                if (request.getPhoneNumber().isBlank()) {
                    throw new IllegalArgumentException("phoneNumber cannot be blank");
                }
                existing.setPhoneNumber(request.getPhoneNumber());
            }
            if (request.getBio() != null) {
                if (request.getBio().isBlank()) {
                    throw new IllegalArgumentException("bio cannot be blank");
                }
                existing.setBio(request.getBio());
            }
            if (request.getCity() != null) {
                existing.setCity(request.getCity());
            }
            if (request.getLinkedInURL() != null) {
                existing.setLinkedInURL(request.getLinkedInURL());
            }
            if (request.getGithubInURL() != null) {
                existing.setGithubInURL(request.getGithubInURL());
            }
            if (request.getYearsOfExperience() != null) {
                existing.setYearsOfExperience(request.getYearsOfExperience());
            }
            if (request.getSkillIds() != null) {
                existing.setSkills(resolveSkills(request.getSkillIds()));
            }
        }

        Developer saved = developerRepository.save(existing);
        return DeveloperResponse.from(saved);
    }

    @Override
    @Transactional
    public void deleteDeveloper(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new EntityNotFoundException("Developer not found with id: " + developerId);
        }
        developerRepository.deleteById(developerId);
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new EntityNotFoundException("Developer not found with id: " + developerId));
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> uniqueIds = skillIds.stream().distinct().collect(Collectors.toList());
        List<Skill> skills = skillRepository.findAllById(uniqueIds);
        if (skills.size() != uniqueIds.size()) {
            throw new EntityNotFoundException("One or more skill IDs not found");
        }
        return skills;
    }

    private void validateUniqueFields(
            String email,
            String phoneNumber,
            String linkedInURL,
            String githubInURL,
            Long currentDeveloperId) {
        if (email != null) {
            checkConflict(developerRepository.findByEmail(email), currentDeveloperId, "Email already in use");
        }
        if (phoneNumber != null) {
            checkConflict(developerRepository.findByPhoneNumber(phoneNumber), currentDeveloperId, "Phone number already in use");
        }
        if (linkedInURL != null && !linkedInURL.isBlank()) {
            checkConflict(developerRepository.findByLinkedInURL(linkedInURL), currentDeveloperId, "LinkedIn URL already in use");
        }
        if (githubInURL != null && !githubInURL.isBlank()) {
            checkConflict(developerRepository.findByGithubInURL(githubInURL), currentDeveloperId, "GitHub URL already in use");
        }
    }

    private void checkConflict(Optional<Developer> match, Long currentDeveloperId, String message) {
        if (match.isPresent() && !match.get().getDeveloperId().equals(currentDeveloperId)) {
            throw new IllegalStateException(message);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
