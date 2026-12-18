package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // ─── Methods Inherited from JpaRepository ────────────────────
    // save, findById, findAll, findAll(Pageable), existsById, count, deleteById ...
    // These are used directly by the service for standard persistence and ID lookups.


    // ─── Derived Query Methods ────────────────────────────────────

    /**
     * Derived query: SELECT * FROM developers WHERE developer_email = ?
     */
    Optional<Developer> findByEmail(String email);

    /**
     * Derived query: SELECT * FROM developers WHERE developer_phone_number = ?
     */
    Optional<Developer> findByPhoneNumber(String phoneNumber);

    /**
     * Existence checks used for the duplicate rules on create.
     */
    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    /**
     * Existence checks used for the duplicate rules on update:
     * "is this email / phone already used by a DIFFERENT developer?"
     */
    boolean existsByEmailAndDeveloperIdNot(String email, Long developerId);

    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);


    // ─── Custom JPQL ──────────────────────────────────────────────

    /**
     * Skill-based search over the Developer ↔ Skill many-to-many relationship.
     * JPQL uses entity and property names (Developer, skills, name), not table/column names.
     * DISTINCT prevents the same developer appearing once per matching join row.
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s " +
            "WHERE LOWER(s.name) = LOWER(:skillName) " +
            "ORDER BY d.name ASC")
    List<Developer> getDeveloperBySkill(@Param("skillName") String skill);
}
