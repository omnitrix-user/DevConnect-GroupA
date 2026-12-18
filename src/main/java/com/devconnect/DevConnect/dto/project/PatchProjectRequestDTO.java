package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request body for PATCH /api/v1/projects/{id} — PARTIAL update.
 *
 * Null handling (documented contract):
 *  - A field that is omitted OR sent as null is left UNCHANGED.
 *  - To CLEAR githubUrl send an empty string "".
 *  - projectTitle and description cannot be cleared: "" or blank → 400.
 *  - techStack: omitted/null → unchanged; [] → remove all; [..] → replace the list.
 * id, owner and createdAt are server-controlled and cannot be changed here.
 */
public class PatchProjectRequestDTO {

    @Size(min = 2, max = 150, message = "Project title must be between 2 and 150 characters")
    private String projectTitle;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    @Size(max = 30, message = "A project can list at most 30 skills")
    private List<String> techStack;

    public PatchProjectRequestDTO() {}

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
