package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // ─── Derived Query Methods ────────────────────────────────────

    /**
     * Duplicate rule on create: one owner cannot have two projects with the same title.
     * SELECT COUNT(*) > 0 FROM projects WHERE owner_id = ? AND LOWER(project_title) = LOWER(?)
     */
    boolean existsByOwnerDeveloperIdAndProjectTitleIgnoreCase(Long ownerId, String projectTitle);

    /**
     * Duplicate rule on update: same check, ignoring the project being updated.
     */
    boolean existsByOwnerDeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
            Long ownerId, String projectTitle, Long projectId);


    // ─── Custom JPQL ──────────────────────────────────────────────

    /**
     * Skill-based search over the Project ↔ Skill (techStack) many-to-many relationship.
     * DISTINCT avoids duplicate projects when the join produces several rows.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s " +
            "WHERE LOWER(s.name) = LOWER(:skillName) " +
            "ORDER BY p.projectId ASC")
    List<Project> findBySkillName(@Param("skillName") String skillName);

    /**
     * All projects a developer is part of, using both relationships in the model:
     *   - Project.owner          (the developer owns the project)
     *   - Project.members        (the developer is a ProjectMember of the project)
     * LEFT JOIN keeps owned projects that have no member rows; DISTINCT removes
     * the duplicate rows produced by joining the members collection.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId " +
            "OR m.developer.developerId = :developerId " +
            "ORDER BY p.projectId ASC")
    List<Project> findAllByDeveloperId(@Param("developerId") Long developerId);
}
