package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              ProjectMapper projectMapper,
                              SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectMapper.toResponseList(
                projectRepository.findAll(Sort.by("projectId").ascending()));
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        return projectMapper.toResponse(findProjectOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new IllegalArgumentException("Skill cannot be null or empty");
        }
        return projectMapper.toResponseList(projectRepository.findBySkillName(skill.trim()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        // Unknown developer → 404; known developer with no projects → 200 []
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return projectMapper.toResponseList(projectRepository.findAllByDeveloperId(developerId));
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO dto) {
        // Resolve the owner id through the repository before assigning the relationship
        Developer owner = developerRepository.findById(dto.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", dto.getOwnerId()));

        String title = dto.getProjectTitle().trim();
        if (projectRepository.existsByOwnerDeveloperIdAndProjectTitleIgnoreCase(owner.getDeveloperId(), title)) {
            throw new DuplicateResourceException("Project", "projectTitle (for this owner)", title);
        }

        Project project = projectMapper.toNewEntity(dto);
        project.setOwner(owner);
        project.setTechStack(skillResolver.resolve(dto.getTechStack()));
        // The owner is also recorded as a member with role OWNER (cascade = ALL on Project.members)
        project.addMember(new ProjectMember(owner, project, ProjectMemberRole.OWNER));

        Project saved = projectRepository.saveAndFlush(project);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO dto) {
        Project project = findProjectOrThrow(id);
        checkTitleAvailable(project, dto.getProjectTitle().trim());

        projectMapper.applyFullUpdate(project, dto);
        project.setTechStack(skillResolver.resolve(dto.getTechStack()));

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO dto) {
        Project project = findProjectOrThrow(id);

        // Rule: null / omitted → unchanged
        if (dto.getProjectTitle() != null) {
            String title = requireNotBlank(dto.getProjectTitle(), "projectTitle");
            checkTitleAvailable(project, title);
            project.setProjectTitle(title);
        }
        if (dto.getDescription() != null) {
            project.setDescription(requireNotBlank(dto.getDescription(), "description"));
        }
        if (dto.getGithubUrl() != null) {
            // "" clears the optional URL
            project.setGithubUrl(dto.getGithubUrl().isBlank() ? null : dto.getGithubUrl().trim());
        }
        if (dto.getTechStack() != null) {
            project.setTechStack(skillResolver.resolve(dto.getTechStack()));
        }

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    // ─── helpers ──────────────────────────────────────────────────

    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private void checkTitleAvailable(Project project, String title) {
        Long ownerId = project.getOwner().getDeveloperId();
        if (projectRepository.existsByOwnerDeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                ownerId, title, project.getProjectId())) {
            throw new DuplicateResourceException("Project", "projectTitle (for this owner)", title);
        }
    }

    private static String requireNotBlank(String value, String field) {
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " cannot be blank; omit it to keep the current value");
        }
        return value.trim();
    }
}
