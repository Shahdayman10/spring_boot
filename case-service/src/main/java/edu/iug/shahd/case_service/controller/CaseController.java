package edu.iug.shahd.case_service.controller;

import edu.iug.shahd.case_service.dto.CreateCaseDto;
import edu.iug.shahd.case_service.dto.UpdateCaseDto;
import edu.iug.shahd.case_service.dto.CaseResponseDto;
import edu.iug.shahd.case_service.model.Case;
import edu.iug.shahd.case_service.service.CaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cases")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class CaseController {

    private final CaseService caseService;

    @PostMapping
    public ResponseEntity<CaseResponseDto> createCase(@Valid @RequestBody CreateCaseDto createCaseDto) {
        Case newCase = new Case();
        newCase.setUserId(createCaseDto.getUserId());
        newCase.setTitle(createCaseDto.getTitle());
        newCase.setDescription(createCaseDto.getDescription());
        newCase.setStatus(createCaseDto.getStatus());
        
        Case createdCase = caseService.createCase(newCase);
        log.info("Successfully created case with ID: {}", createdCase.getCaseId());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToDto(createdCase));
    }

    @GetMapping("/{caseId}")
    public ResponseEntity<Case> getCaseById(@PathVariable String caseId) {
        return caseService.getCaseByCaseId(caseId)
                .map(caseObj -> {
                    log.info("Found case with ID: {}", caseId);
                    return ResponseEntity.ok(caseObj);
                })
                .orElseGet(() -> {
                    log.warn("Case not found with ID: {}", caseId);
                    return ResponseEntity.notFound().build();
                });
    }

    @GetMapping
    public ResponseEntity<List<Case>> getAllCases() {
        List<Case> cases = caseService.getAllCases();
        log.info("Retrieved {} cases", cases.size());
        return ResponseEntity.ok(cases);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Case>> getCasesByUserId(@PathVariable String userId) {
        List<Case> userCases = caseService.getCasesByUserId(userId);
        log.info("Retrieved {} cases for user: {}", userCases.size(), userId);
        return ResponseEntity.ok(userCases);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Case>> getCasesByStatus(@PathVariable String status) {
        List<Case> statusCases = caseService.getCasesByStatus(status);
        log.info("Retrieved {} cases with status: {}", statusCases.size(), status);
        return ResponseEntity.ok(statusCases);
    }

    @PutMapping("/{caseId}")
    public ResponseEntity<Case> updateCase(@PathVariable String caseId, @Valid @RequestBody Case updatedCase) {
        try {
            Case updated = caseService.updateCase(caseId, updatedCase);
            log.info("Successfully updated case with ID: {}", caseId);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.error("Error updating case {}: {}", caseId, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{caseId}")
    public ResponseEntity<Void> deleteCase(@PathVariable String caseId) {
        caseService.deleteCase(caseId);
        log.info("Successfully deleted case with ID: {}", caseId);
        return ResponseEntity.noContent().build();
    }
    
    // Helper method to map Case entity to DTO
    private CaseResponseDto mapToDto(Case caseEntity) {
        return CaseResponseDto.builder()
                .id(caseEntity.getId())
                .caseId(caseEntity.getCaseId())
                .userId(caseEntity.getUserId())
                .title(caseEntity.getTitle())
                .description(caseEntity.getDescription())
                .status(caseEntity.getStatus())
                .createdAt(caseEntity.getCreatedAt())
                .updatedAt(caseEntity.getUpdatedAt())
                .build();
    }
}
