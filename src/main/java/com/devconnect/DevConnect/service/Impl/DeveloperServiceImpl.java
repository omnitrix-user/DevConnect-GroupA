package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    /** API sort field → entity property. Anything else is rejected with 400. */
    private static final Map<String, String> SORTABLE_FIELDS = Map.of(
            "id", "developerId",
            "name", "name",
            "email", "email",
            "yearsOfExperience", "yearsOfExperience",
            "createdAt", "createdAt"
    );

    private static final int MAX_PAGE_SIZE = 100;

    private final DeveloperRepository developerRepository;
    private final DeveloperMapper developerMapper;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                DeveloperMapper developerMapper,
                                SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.developerMapper = developerMapper;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<DeveloperResponseDTO> getAllDevelopers(int page, int size, String sortBy, String order) {
        if (page < 0) {
            throw new IllegalArgumentException("page must be 0 or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("size must be between 1 and " + MAX_PAGE_SIZE);
        }
        String property = SORTABLE_FIELDS.get(sortBy);
        if (property == null) {
            throw new IllegalArgumentException(
                    "sortBy must be one of " + SORTABLE_FIELDS.keySet());
        }

        Sort sort = "desc".equalsIgnoreCase(order)
                ? Sort.by(property).descending()
                : Sort.by(property).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Developer> developerPage = developerRepository.findAll(pageable);

        // Convert entities → DTOs while the transaction (and lazy collections) are still open
        return PageResponseDTO.from(developerPage.map(developerMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        return developerMapper.toResponse(findDeveloperOrThrow(developerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new IllegalArgumentException("Skill cannot be null or empty");
        }
        return developerMapper.toResponseList(
                developerRepository.getDeveloperBySkill(skill.trim()));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO dto) {
        String email = dto.getEmail().trim();
        String phoneNumber = dto.getPhoneNumber().trim();

        if (developerRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Developer", "email", email);
        }
        if (developerRepository.existsByPhoneNumber(phoneNumber)) {
            throw new DuplicateResourceException("Developer", "phoneNumber", phoneNumber);
        }

        Developer newDeveloper = developerMapper.toNewEntity(dto);
        newDeveloper.setSkills(skillResolver.resolve(dto.getSkills()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return developerMapper.toResponse(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO dto) {
        Developer developer = findDeveloperOrThrow(developerId);

        checkEmailAvailable(dto.getEmail().trim(), developerId);
        checkPhoneAvailable(dto.getPhoneNumber().trim(), developerId);

        developerMapper.applyFullUpdate(developer, dto);
        developer.setSkills(skillResolver.resolve(dto.getSkills()));

        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO dto) {
        Developer developer = findDeveloperOrThrow(developerId);

        // Rule: null / omitted → unchanged. Required text fields cannot be blanked.
        if (dto.getName() != null) {
            developer.setName(requireNotBlank(dto.getName(), "name"));
        }
        if (dto.getEmail() != null) {
            String email = requireNotBlank(dto.getEmail(), "email");
            checkEmailAvailable(email, developerId);
            developer.setEmail(email);
        }
        if (dto.getPhoneNumber() != null) {
            String phoneNumber = requireNotBlank(dto.getPhoneNumber(), "phoneNumber");
            checkPhoneAvailable(phoneNumber, developerId);
            developer.setPhoneNumber(phoneNumber);
        }
        if (dto.getBio() != null) {
            developer.setBio(requireNotBlank(dto.getBio(), "bio"));
        }
        // Optional fields: "" clears the value
        if (dto.getGithubUrl() != null) {
            developer.setGitHubURL(blankToNull(dto.getGithubUrl()));
        }
        if (dto.getLinkedInUrl() != null) {
            developer.setLinkedInURL(blankToNull(dto.getLinkedInUrl()));
        }
        if (dto.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(dto.getYearsOfExperience());
        }
        // [] clears all skills, a list replaces them
        if (dto.getSkills() != null) {
            developer.setSkills(skillResolver.resolve(dto.getSkills()));
        }

        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    // ─── helpers ──────────────────────────────────────────────────

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private void checkEmailAvailable(String email, Long developerId) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("Developer", "email", email);
        }
    }

    private void checkPhoneAvailable(String phoneNumber, Long developerId) {
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DuplicateResourceException("Developer", "phoneNumber", phoneNumber);
        }
    }

    private static String requireNotBlank(String value, String field) {
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " cannot be blank; omit it to keep the current value");
        }
        return value.trim();
    }

    private static String blankToNull(String value) {
        return value.isBlank() ? null : value.trim();
    }
}
