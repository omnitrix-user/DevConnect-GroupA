package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.util.List;


/**
 * Request body for PUT /api/v1/developers/{id} — FULL replacement.
 *
 * Every client-editable field is replaced with the value sent:
 *  - required fields (name, email, phoneNumber, bio, yearsOfExperience, skills) must be present;
 *  - optional fields (githubUrl, linkedInUrl) that are omitted or null are CLEARED (set to null);
 *  - skills replaces the whole skill list ([] removes all skills).
 * id, createdAt and updatedAt are server-controlled and cannot be changed.
 *
 * Kept separate from CreateDeveloperRequestDTO because the contracts differ:
 * skills is required here (a full replacement must state the final skill list), optional on create.
 */
public class UpdateDeveloperRequestDTO {

    @NotBlank(message = "Name is required and must not be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Email is required and must not be blank")
    @Email(message = "Email must be a valid email address.")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @NotBlank(message = "Phone is required and must not be blank")
    @Pattern(
            regexp = "^\\+[1-9]\\d{6,14}$",
            message = "Phone number must be in valid E.164 international format (e.g., +919876543210)"
    )
    private String phoneNumber;

    @NotBlank(message = "Bio is required and must not be empty")
    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    @URL(message = "Please enter a valid URL")
    private String linkedInUrl;

    @NotNull(message = "Years of experience is required")
    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    @NotNull(message = "Skills are required for a full update (send [] for no skills)")
    @Size(max = 50, message = "A developer can list at most 50 skills")
    private List<String> skills;

    public UpdateDeveloperRequestDTO() {}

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

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

}
