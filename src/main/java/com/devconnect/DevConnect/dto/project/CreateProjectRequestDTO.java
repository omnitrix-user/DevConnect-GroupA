package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request body for POST /api/v1/projects.
 *
 * ownerId is the id of an existing Developer. The service resolves it through
 * DeveloperRepository (404 if it does not exist) and also records the owner as a
 * ProjectMember with role OWNER.
 * techStack is a list of skill names, resolved/created like developer skills. Optional; defaults to [].
 * id and createdAt are server-controlled.
 */
public class CreateProjectRequestDTO {

    @NotBlank(message = "Project title is required and must not be blank")
    @Size(min = 2, max = 150, message = "Project title must be between 2 and 150 characters")
    private String projectTitle;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    @NotNull(message = "ownerId is required")
    @Positive(message = "ownerId must be a positive number")
    private Long ownerId;

    @Size(max = 30, message = "A project can list at most 30 skills")
    private List<String> techStack;

    public CreateProjectRequestDTO() {}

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

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

}
