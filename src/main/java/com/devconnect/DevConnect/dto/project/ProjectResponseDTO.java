package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response body for every endpoint that returns a project (single object or inside a list).
 * Built by ProjectMapper in the service layer.
 */
public class ProjectResponseDTO {

    private Long id;

    private String projectTitle;

    private String description;

    private String githubUrl;

    // Owner as a bounded summary (id, name, email) — not the Developer entity
    private DeveloperSummaryDTO owner;

    // Flattened from List<Skill> — sorted skill names
    private List<String> techStack;

    // Members as bounded summaries (developer id, name, role)
    private List<ProjectMemberSummaryDTO> members;

    // Server-managed
    private LocalDateTime createdAt;

    public ProjectResponseDTO() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public DeveloperSummaryDTO getOwner() {
        return owner;
    }

    public void setOwner(DeveloperSummaryDTO owner) {
        this.owner = owner;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

    public List<ProjectMemberSummaryDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberSummaryDTO> members) {
        this.members = members;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

}
