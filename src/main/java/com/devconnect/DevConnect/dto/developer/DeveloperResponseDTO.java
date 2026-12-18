package com.devconnect.DevConnect.dto.developer;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response body for every endpoint that returns a developer (single object or inside a list/page).
 * Built by DeveloperMapper in the service layer — never exposes the Developer entity,
 * its project collections or the Skill entity graph.
 */
public class DeveloperResponseDTO {

    private Long id;

    private String name;

    private String email;

    private String phoneNumber;

    private String bio;

    private Double yearsOfExperience;

    private String githubUrl;

    private String linkedinUrl;

    // Flattened from List<Skill> — client gets sorted skill names only
    private List<String> skills;

    // Computed field — number of projects this developer owns (not a column)
    private int activeProjectCount;

    // Server-managed timestamps
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public DeveloperResponseDTO() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public void setLinkedinUrl(String linkedinUrl) {
        this.linkedinUrl = linkedinUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public int getActiveProjectCount() {
        return activeProjectCount;
    }

    public void setActiveProjectCount(int activeProjectCount) {
        this.activeProjectCount = activeProjectCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

}
