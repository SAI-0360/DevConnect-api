package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class ProjectResponse {

    private Long projectId;
    private String title;
    private String description;
    private ProjectStatus status;
    private Long ownerId;
    private String ownerName;
    private List<MemberSummary> members;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static class MemberSummary {
        private Long developerId;
        private String developerName;
        private MemberRole memberRole;
        private LocalDateTime joinedAt;

        public MemberSummary() {
        }

        public static MemberSummary from(ProjectMember member) {
            MemberSummary summary = new MemberSummary();
            summary.developerId = member.getDeveloper().getDeveloperId();
            summary.developerName = member.getDeveloper().getName();
            summary.memberRole = member.getMemberRole();
            summary.joinedAt = member.getJoinedAt();
            return summary;
        }

        public Long getDeveloperId() {
            return developerId;
        }

        public String getDeveloperName() {
            return developerName;
        }

        public MemberRole getMemberRole() {
            return memberRole;
        }

        public LocalDateTime getJoinedAt() {
            return joinedAt;
        }
    }

    public ProjectResponse() {
    }

    public static ProjectResponse from(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.projectId = project.getProjectId();
        response.title = project.getTitle();
        response.description = project.getDescription();
        response.status = project.getStatus();
        response.ownerId = project.getOwner().getDeveloperId();
        response.ownerName = project.getOwner().getName();

        if (project.getMembers() != null) {
            response.members = project.getMembers().stream()
                    .map(MemberSummary::from)
                    .collect(Collectors.toList());
        } else {
            response.members = List.of();
        }

        response.createdAt = project.getCreatedAt();
        response.updatedAt = project.getUpdatedAt();
        return response;
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public List<MemberSummary> getMembers() {
        return members;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
