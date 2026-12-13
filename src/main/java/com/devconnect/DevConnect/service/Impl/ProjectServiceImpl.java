package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        if (request == null || isBlank(request.getTitle()) || isBlank(request.getDescription()) || request.getOwnerId() == null) {
            throw new IllegalArgumentException("title, description, and ownerId are required");
        }

        Developer owner = resolveDeveloper(request.getOwnerId());

        Project project = new Project();
        project.setTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setStatus(request.getStatus() != null ? request.getStatus() : ProjectStatus.OPEN);
        project.setOwner(owner);

        Project saved = projectRepository.save(project);
        return ProjectResponse.from(saved);
    }

    @Override
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public ProjectResponse getProjectById(Long projectId) {
        Project project = findProjectOrThrow(projectId);
        return ProjectResponse.from(project);
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, UpdateProjectRequest request) {
        Project existing = findProjectOrThrow(projectId);

        if (request == null || isBlank(request.getTitle()) || isBlank(request.getDescription())
                || request.getStatus() == null || request.getOwnerId() == null) {
            throw new IllegalArgumentException("title, description, status, and ownerId are required for PUT");
        }

        Developer owner = resolveDeveloper(request.getOwnerId());

        existing.setTitle(request.getTitle());
        existing.setDescription(request.getDescription());
        existing.setStatus(request.getStatus());
        existing.setOwner(owner);

        Project saved = projectRepository.save(existing);
        return ProjectResponse.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project existing = findProjectOrThrow(projectId);

        if (request != null) {
            if (request.getTitle() != null) {
                if (request.getTitle().isBlank()) {
                    throw new IllegalArgumentException("title cannot be blank");
                }
                existing.setTitle(request.getTitle());
            }
            if (request.getDescription() != null) {
                if (request.getDescription().isBlank()) {
                    throw new IllegalArgumentException("description cannot be blank");
                }
                existing.setDescription(request.getDescription());
            }
            if (request.getStatus() != null) {
                existing.setStatus(request.getStatus());
            }
            if (request.getOwnerId() != null) {
                existing.setOwner(resolveDeveloper(request.getOwnerId()));
            }
        }

        Project saved = projectRepository.save(existing);
        return ProjectResponse.from(saved);
    }

    @Override
    @Transactional
    public void deleteProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new EntityNotFoundException("Project not found with id: " + projectId);
        }
        projectRepository.deleteById(projectId);
    }

    @Override
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        List<Project> projects = isBlank(skill)
                ? projectRepository.findAll()
                : projectRepository.findProjectsBySkill(skill);

        return projects.stream()
                .map(ProjectResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjectResponse> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new EntityNotFoundException("Developer not found with id: " + developerId);
        }

        return projectRepository.findProjectsByDeveloperId(developerId).stream()
                .map(ProjectResponse::from)
                .collect(Collectors.toList());
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + projectId));
    }

    private Developer resolveDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new EntityNotFoundException("Developer not found with id: " + developerId));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
