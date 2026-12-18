package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request body for PUT /api/v1/projects/{id} — FULL replacement.
 *
 *  - projectTitle, description and techStack are required and replaced;
 *  - githubUrl omitted or null is CLEARED (set to null);
 *  - techStack replaces the whole list ([] removes all skills).
 * The owner is NOT part of this contract: ownership is fixed at creation
 * (ownership transfer is out of scope), so id, owner and createdAt are all preserved.
 * That difference is why this DTO is separate from CreateProjectRequestDTO.
 */
public class UpdateProjectRequestDTO {

    @NotBlank(message = "Project title is required and must not be blank")
    @Size(min = 2, max = 150, message = "Project title must be between 2 and 150 characters")
    private String projectTitle;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    @NotNull(message = "techStack is required for a full update (send [] for none)")
    @Size(max = 30, message = "A project can list at most 30 skills")
    private List<String> techStack;

    public UpdateProjectRequestDTO() {}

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

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

}
