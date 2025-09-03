package edu.iug.shahd.case_service.repository;

import edu.iug.shahd.case_service.model.Case;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CaseRepository extends JpaRepository<Case, Long> {
    
    Optional<Case> findByCaseId(String caseId);
    
    List<Case> findByUserId(String userId);
    
    List<Case> findByStatus(String status);
    
    @Query("SELECT c FROM Case c WHERE c.userId = :userId AND c.status = :status")
    List<Case> findByUserIdAndStatus(@Param("userId") String userId, @Param("status") String status);
    
    boolean existsByCaseId(String caseId);
}
