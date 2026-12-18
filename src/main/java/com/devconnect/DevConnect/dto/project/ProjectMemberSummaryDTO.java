package com.devconnect.DevConnect.dto.project;

import java.time.LocalDateTime;

/**
 * Bounded summary of one ProjectMember row, shown inside ProjectResponseDTO.
 */
public class ProjectMemberSummaryDTO {

    private Long developerId;

    private String developerName;

    // OWNER / ADMIN / MENTOR / CONTRIBUTOR
    private String role;

    private LocalDateTime joinedAt;

    public ProjectMemberSummaryDTO() {}

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public String getDeveloperName() {
        return developerName;
    }

    public void setDeveloperName(String developerName) {
        this.developerName = developerName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }

}
