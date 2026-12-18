package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;

public interface ProjectService {

    List<ProjectResponseDTO> getAllProjects();

    /** @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if the id does not exist */
    ProjectResponseDTO getProjectById(Long id);

    /** Projects whose tech stack contains the skill (case-insensitive). Empty list when none match. */
    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    /**
     * Projects the developer owns or is a member of.
     * @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if the developer does not exist
     */
    List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);

    /**
     * @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if ownerId does not exist
     * @throws com.devconnect.DevConnect.exception.DuplicateResourceException if the owner already has a project with this title
     */
    ProjectResponseDTO createProject(CreateProjectRequestDTO createProjectRequestDTO);

    /** PUT — full replacement of all client-editable fields (owner is fixed). */
    ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO updateProjectRequestDTO);

    /** PATCH — only non-null fields are applied. */
    ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO patchProjectRequestDTO);
}
