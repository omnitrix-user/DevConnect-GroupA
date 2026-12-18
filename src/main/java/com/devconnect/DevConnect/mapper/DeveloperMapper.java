package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Converts between Developer entities and developer DTOs.
 * Used only by the service layer; controllers never see entities.
 *
 * Relationship fields (skills) are NOT set here — the service resolves skill
 * names through SkillRepository first and then assigns the managed entities.
 */
@Component
public class DeveloperMapper {

    /** Create DTO → new (unsaved) entity. id / timestamps are left for JPA to set. */
    public Developer toNewEntity(CreateDeveloperRequestDTO dto) {
        Developer developer = new Developer();
        developer.setName(dto.getName().trim());
        developer.setEmail(dto.getEmail().trim());
        developer.setPhoneNumber(dto.getPhoneNumber().trim());
        developer.setBio(dto.getBio());
        developer.setGitHubURL(dto.getGithubUrl());
        developer.setLinkedInURL(dto.getLinkedInUrl());
        developer.setYearsOfExperience(dto.getYearsOfExperience());
        return developer;
    }

    /**
     * PUT: overwrite every client-editable field of an existing entity.
     * id, createdAt are untouched; updatedAt is refreshed by @PreUpdate.
     */
    public void applyFullUpdate(Developer developer, UpdateDeveloperRequestDTO dto) {
        developer.setName(dto.getName().trim());
        developer.setEmail(dto.getEmail().trim());
        developer.setPhoneNumber(dto.getPhoneNumber().trim());
        developer.setBio(dto.getBio());
        developer.setGitHubURL(dto.getGithubUrl());       // null clears it — full replacement
        developer.setLinkedInURL(dto.getLinkedInUrl());   // null clears it — full replacement
        developer.setYearsOfExperience(dto.getYearsOfExperience());
    }

    /** Entity → response DTO. Must be called inside a transaction (skills / projects are LAZY). */
    public DeveloperResponseDTO toResponse(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setId(developer.getDeveloperId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGitHubURL());
        response.setLinkedinUrl(developer.getLinkedInURL());

        List<Skill> skills = developer.getSkills();
        response.setSkills(skills == null ? List.of() : skills.stream()
                .map(Skill::getName)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList());

        response.setActiveProjectCount(developer.getActiveProjectCount());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }

    public List<DeveloperResponseDTO> toResponseList(List<Developer> developers) {
        return developers.stream().map(this::toResponse).toList();
    }

    /** Entity → bounded summary used inside other resources' responses. */
    public DeveloperSummaryDTO toSummary(Developer developer) {
        if (developer == null) {
            return null;
        }
        return new DeveloperSummaryDTO(
                developer.getDeveloperId(), developer.getName(), developer.getEmail());
    }
}
