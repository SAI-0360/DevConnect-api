package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class DeveloperResponse {

    private Long developerId;
    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private String linkedInURL;
    private String githubInURL;
    private Double yearsOfExperience;
    private List<String> skills;
    private List<Long> ownedProjectIds;
    private List<Long> enrolledProjectIds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DeveloperResponse() {
    }

    public static DeveloperResponse from(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.developerId = developer.getDeveloperId();
        response.name = developer.getName();
        response.email = developer.getEmail();
        response.phoneNumber = developer.getPhoneNumber();
        response.bio = developer.getBio();
        response.city = developer.getCity();
        response.linkedInURL = developer.getLinkedInURL();
        response.githubInURL = developer.getGithubInURL();
        response.yearsOfExperience = developer.getYearsOfExperience();

        if (developer.getSkills() != null) {
            response.skills = developer.getSkills().stream()
                    .map(Skill::getName)
                    .sorted()
                    .collect(Collectors.toList());
        } else {
            response.skills = List.of();
        }

        if (developer.getOwnedProjects() != null) {
            response.ownedProjectIds = developer.getOwnedProjects().stream()
                    .map(project -> project.getProjectId())
                    .collect(Collectors.toList());
        } else {
            response.ownedProjectIds = List.of();
        }

        if (developer.getEnrolledProjects() != null) {
            response.enrolledProjectIds = developer.getEnrolledProjects().stream()
                    .map(pm -> pm.getProject().getProjectId())
                    .collect(Collectors.toList());
        } else {
            response.enrolledProjectIds = List.of();
        }

        response.createdAt = developer.getCreatedAt();
        response.updatedAt = developer.getUpdatedAt();
        return response;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public String getCity() {
        return city;
    }

    public String getLinkedInURL() {
        return linkedInURL;
    }

    public String getGithubInURL() {
        return githubInURL;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public List<String> getSkills() {
        return skills;
    }

    public List<Long> getOwnedProjectIds() {
        return ownedProjectIds;
    }

    public List<Long> getEnrolledProjectIds() {
        return enrolledProjectIds;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
