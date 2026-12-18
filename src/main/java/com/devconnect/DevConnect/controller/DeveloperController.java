package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * HTTP layer for developers: binds input, delegates to DeveloperService, returns DTOs.
 * No persistence logic and no entities here.
 * Missing ids (404) and duplicates (409) are thrown by the service and mapped by GlobalExceptionHandler.
 */
@RequestMapping("/api/v1/developers")
@RestController
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    /** GET /api/v1/developers?page=0&size=20&sortBy=name&order=asc → 200 */
    @GetMapping
    public ResponseEntity<PageResponseDTO<DeveloperResponseDTO>> getDevelopers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String order
    ) {
        return ResponseEntity.ok(developerService.getAllDevelopers(page, size, sortBy, order));
    }

    /** GET /api/v1/developers/{id} → 200, or 404 */
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> getDeveloperById(@PathVariable Long id) {
        return ResponseEntity.ok(developerService.getDeveloperById(id));
    }

    /** GET /api/v1/developers/search?skill=Java → 200 (empty list when nobody matches) */
    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponseDTO>> getDevelopersBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(developerService.getDevelopersBySkill(skill));
    }

    /** POST /api/v1/developers → 201, or 409 on duplicate email / phone */
    @PostMapping
    public ResponseEntity<DeveloperResponseDTO> createDeveloper(
            @Valid @RequestBody CreateDeveloperRequestDTO createDeveloperRequestDTO) {
        DeveloperResponseDTO response = developerService.createDeveloper(createDeveloperRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /** PUT /api/v1/developers/{id} → 200, 404 or 409 */
    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> replaceDeveloper(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDeveloperRequestDTO updateDeveloperRequestDTO) {
        return ResponseEntity.ok(developerService.replaceDeveloper(id, updateDeveloperRequestDTO));
    }

    /** PATCH /api/v1/developers/{id} → 200, 404 or 409 */
    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> updateDeveloper(
            @PathVariable Long id,
            @Valid @RequestBody PatchDeveloperRequestDTO patchDeveloperRequestDTO) {
        return ResponseEntity.ok(developerService.updateDeveloper(id, patchDeveloperRequestDTO));
    }
}
