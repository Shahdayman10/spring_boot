package edu.iug.shahd.case_service.controller;

import edu.iug.shahd.case_service.model.Case;
import edu.iug.shahd.case_service.service.CaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
@Slf4j
public class CaseGraphQLController {
    
    private final CaseService caseService;
    
    @QueryMapping
    public Case getCaseById(@Argument String caseId) {
        log.info("GraphQL getCaseById request for case ID: {}", caseId);
        return caseService.getCaseByCaseId(caseId).orElse(null);
    }
    
    @QueryMapping
    public List<Case> getAllCases() {
        log.info("GraphQL getAllCases request");
        return caseService.getAllCases();
    }
    
    @QueryMapping
    public List<Case> getCasesByUserId(@Argument String userId) {
        log.info("GraphQL getCasesByUserId request for user: {}", userId);
        return caseService.getCasesByUserId(userId);
    }
    
    @QueryMapping
    public List<Case> getCasesByStatus(@Argument String status) {
        log.info("GraphQL getCasesByStatus request for status: {}", status);
        return caseService.getCasesByStatus(status);
    }
    
    @MutationMapping
    public Case createCase(@Argument CaseInput input) {
        log.info("GraphQL createCase request for user: {}", input.userId());
        
        Case newCase = new Case();
        newCase.setUserId(input.userId());
        newCase.setTitle(input.title());
        newCase.setDescription(input.description());
        newCase.setStatus(input.status() != null ? input.status() : "OPEN");
        
        return caseService.createCase(newCase);
    }
    
    @MutationMapping
    public Case updateCase(@Argument String caseId, @Argument CaseUpdateInput input) {
        log.info("GraphQL updateCase request for case ID: {}", caseId);
        
        Case updatedCase = new Case();
        updatedCase.setTitle(input.title());
        updatedCase.setDescription(input.description());
        updatedCase.setStatus(input.status());
        
        return caseService.updateCase(caseId, updatedCase);
    }
    
    @MutationMapping
    public Boolean deleteCase(@Argument String caseId) {
        log.info("GraphQL deleteCase request for case ID: {}", caseId);
        try {
            caseService.deleteCase(caseId);
            return true;
        } catch (RuntimeException e) {
            log.error("Error deleting case: {}", e.getMessage());
            return false;
        }
    }
    
    public record CaseInput(String userId, String title, String description, String status) {}
    public record CaseUpdateInput(String title, String description, String status) {}
}
