package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberSummaryDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * Converts between Project entities and project DTOs.
 * Owner and tech stack are relationships: the service resolves them through
 * repositories and assigns them; this mapper only copies plain fields.
 */
@Component
public class ProjectMapper {

    private final DeveloperMapper developerMapper;

    public ProjectMapper(DeveloperMapper developerMapper) {
        this.developerMapper = developerMapper;
    }

    /** Create DTO → new (unsaved) entity, without owner / tech stack. */
    public Project toNewEntity(CreateProjectRequestDTO dto) {
        Project project = new Project();
        project.setProjectTitle(dto.getProjectTitle().trim());
        project.setDescription(dto.getDescription());
        project.setGithubUrl(dto.getGithubUrl());
        return project;
    }

    /** PUT: overwrite every client-editable field. id, owner and createdAt are preserved. */
    public void applyFullUpdate(Project project, UpdateProjectRequestDTO dto) {
        project.setProjectTitle(dto.getProjectTitle().trim());
        project.setDescription(dto.getDescription());
        project.setGithubUrl(dto.getGithubUrl());   // null clears it — full replacement
    }

    /** Entity → response DTO. Must be called inside a transaction (relationships are LAZY). */
    public ProjectResponseDTO toResponse(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.setId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setDescription(project.getDescription());
        response.setGithubUrl(project.getGithubUrl());
        response.setOwner(developerMapper.toSummary(project.getOwner()));

        List<Skill> techStack = project.getTechStack();
        response.setTechStack(techStack == null ? List.of() : techStack.stream()
                .map(Skill::getName)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList());

        List<ProjectMember> members = project.getMembers();
        response.setMembers(members == null ? List.of() : members.stream()
                .sorted(Comparator.comparing(ProjectMember::getRole))
                .map(this::toMemberSummary)
                .toList());

        response.setCreatedAt(project.getCreatedAt());
        return response;
    }

    public List<ProjectResponseDTO> toResponseList(List<Project> projects) {
        return projects.stream().map(this::toResponse).toList();
    }

    private ProjectMemberSummaryDTO toMemberSummary(ProjectMember member) {
        ProjectMemberSummaryDTO summary = new ProjectMemberSummaryDTO();
        summary.setDeveloperId(member.getDeveloper().getDeveloperId());
        summary.setDeveloperName(member.getDeveloper().getName());
        summary.setRole(member.getRole().name());
        summary.setJoinedAt(member.getJoinedAt());
        return summary;
    }
}
