package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Turns skill names sent by clients into managed Skill entities.
 *
 *  - names are trimmed; blank names are rejected (400);
 *  - duplicates in the request are collapsed case-insensitively ("java", "Java" → one skill);
 *  - an existing skill is reused (case-insensitive match through SkillRepository);
 *  - an unknown skill is created with category "General".
 *
 * Shared by the Developer and Project services so both modules follow the same rule.
 */
@Component
public class SkillResolver {

    public static final String DEFAULT_CATEGORY = "General";

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Transactional
    public List<Skill> resolve(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, String> uniqueNames = new LinkedHashMap<>();
        for (String raw : skillNames) {
            if (raw == null || raw.isBlank()) {
                throw new IllegalArgumentException("Skill names must not be null or blank");
            }
            String name = raw.trim();
            if (name.length() > 100) {
                throw new IllegalArgumentException("Skill names must not exceed 100 characters");
            }
            uniqueNames.putIfAbsent(name.toLowerCase(), name);
        }

        List<Skill> skills = new ArrayList<>();
        for (String name : uniqueNames.values()) {
            Skill skill = skillRepository.findFirstByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name, DEFAULT_CATEGORY)));
            skills.add(skill);
        }
        return skills;
    }
}
