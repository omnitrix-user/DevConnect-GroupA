package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    /** List all developers, one page at a time (sortBy: name, email, yearsOfExperience, createdAt, id). */
    PageResponseDTO<DeveloperResponseDTO> getAllDevelopers(int page, int size, String sortBy, String order);

    /** @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if the id does not exist */
    DeveloperResponseDTO getDeveloperById(Long developerId);

    /** Developers having the given skill (case-insensitive). Empty list when nobody matches. */
    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    /** @throws com.devconnect.DevConnect.exception.DuplicateResourceException on duplicate email / phone */
    DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO createDeveloperRequestDTO);

    /** PUT — full replacement of all client-editable fields. */
    DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO updateDeveloperRequestDTO);

    /** PATCH — only non-null fields are applied. */
    DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO patchDeveloperRequestDTO);
}
