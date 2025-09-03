package edu.iug.shahd.case_service.service;

import edu.iug.shahd.case_service.model.Case;
import edu.iug.shahd.case_service.repository.CaseRepository;
import edu.iug.shahd.case_service.exception.CaseNotFoundException;
import edu.iug.shahd.case_service.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CaseService {
    
    private final CaseRepository caseRepository;
    private final UserGrpcClient userGrpcClient;
    
    public Case createCase(Case caseData) {
        // Validate user exists
        var userReply = userGrpcClient.getUser(caseData.getUserId());
        if (!userReply.getFound()) {
            throw new UserNotFoundException("User not found with ID: " + caseData.getUserId());
        }
        
        // Generate unique case ID
        String caseId = generateUniqueCaseId();
        caseData.setCaseId(caseId);
        
        // Set default status if not provided
        if (caseData.getStatus() == null || caseData.getStatus().trim().isEmpty()) {
            caseData.setStatus("OPEN");
        }
        
        log.info("Creating new case with ID: {} for user: {}", caseId, caseData.getUserId());
        return caseRepository.save(caseData);
    }
    
    @Transactional(readOnly = true)
    public Optional<Case> getCaseByCaseId(String caseId) {
        return caseRepository.findByCaseId(caseId);
    }
    
    @Transactional(readOnly = true)
    public List<Case> getAllCases() {
        return caseRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public List<Case> getCasesByUserId(String userId) {
        return caseRepository.findByUserId(userId);
    }
    
    @Transactional(readOnly = true)
    public List<Case> getCasesByStatus(String status) {
        return caseRepository.findByStatus(status);
    }
    
    public Case updateCase(String caseId, Case updatedCase) {
        Case existingCase = caseRepository.findByCaseId(caseId)
                .orElseThrow(() -> new CaseNotFoundException("Case not found with ID: " + caseId));
        
        // Update fields
        if (updatedCase.getTitle() != null) {
            existingCase.setTitle(updatedCase.getTitle());
        }
        if (updatedCase.getDescription() != null) {
            existingCase.setDescription(updatedCase.getDescription());
        }
        if (updatedCase.getStatus() != null) {
            existingCase.setStatus(updatedCase.getStatus());
        }
        
        log.info("Updating case with ID: {}", caseId);
        return caseRepository.save(existingCase);
    }
    
    public void deleteCase(String caseId) {
        Case existingCase = caseRepository.findByCaseId(caseId)
                .orElseThrow(() -> new CaseNotFoundException("Case not found with ID: " + caseId));
        
        log.info("Deleting case with ID: {}", caseId);
        caseRepository.delete(existingCase);
    }
    
    private String generateUniqueCaseId() {
        String caseId;
        do {
            caseId = "CASE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (caseRepository.existsByCaseId(caseId));
        return caseId;
    }
}
