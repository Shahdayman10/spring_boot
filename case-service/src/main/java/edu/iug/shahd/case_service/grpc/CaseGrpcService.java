package edu.iug.shahd.case_service.grpc;

import edu.iug.shahd.case_service.model.Case;
import edu.iug.shahd.case_service.service.CaseService;
import edu.iug.shahd.caseproto.*;
import com.google.protobuf.Timestamp;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class CaseGrpcService extends CaseServiceGrpc.CaseServiceImplBase {
    
    private final CaseService caseService;
    
    @Override
    public void createCase(CreateCaseRequest request, StreamObserver<CaseReply> responseObserver) {
        try {
            log.info("gRPC CreateCase request for user: {}", request.getUserId());
            
            Case newCase = new Case();
            newCase.setUserId(request.getUserId());
            newCase.setTitle(request.getTitle());
            newCase.setDescription(request.getDescription());
            newCase.setStatus(request.getStatus().isEmpty() ? "OPEN" : request.getStatus());
            
            Case createdCase = caseService.createCase(newCase);
            
            CaseReply reply = CaseReply.newBuilder()
                    .setSuccess(true)
                    .setMessage("Case created successfully")
                    .setCase(convertToProtoCase(createdCase))
                    .build();
            
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("Error creating case via gRPC: {}", e.getMessage());
            CaseReply reply = CaseReply.newBuilder()
                    .setSuccess(false)
                    .setMessage("Error creating case: " + e.getMessage())
                    .build();
            
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
        }
    }
    
    @Override
    public void getCase(GetCaseRequest request, StreamObserver<CaseReply> responseObserver) {
        try {
            log.info("gRPC GetCase request for case ID: {}", request.getCaseId());
            
            var optionalCase = caseService.getCaseByCaseId(request.getCaseId());
            
            if (optionalCase.isPresent()) {
                CaseReply reply = CaseReply.newBuilder()
                        .setSuccess(true)
                        .setMessage("Case found")
                        .setCase(convertToProtoCase(optionalCase.get()))
                        .build();
                
                responseObserver.onNext(reply);
            } else {
                CaseReply reply = CaseReply.newBuilder()
                        .setSuccess(false)
                        .setMessage("Case not found with ID: " + request.getCaseId())
                        .build();
                
                responseObserver.onNext(reply);
            }
            
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("Error getting case via gRPC: {}", e.getMessage());
            CaseReply reply = CaseReply.newBuilder()
                    .setSuccess(false)
                    .setMessage("Error retrieving case: " + e.getMessage())
                    .build();
            
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
        }
    }
    
    @Override
    public void getAllCases(GetAllCasesRequest request, StreamObserver<GetAllCasesReply> responseObserver) {
        try {
            log.info("gRPC GetAllCases request");
            
            List<Case> cases = caseService.getAllCases();
            List<edu.iug.shahd.caseproto.Case> protoCases = cases.stream()
                    .map(this::convertToProtoCase)
                    .collect(Collectors.toList());
            
            GetAllCasesReply reply = GetAllCasesReply.newBuilder()
                    .setSuccess(true)
                    .setMessage("Retrieved " + protoCases.size() + " cases")
                    .addAllCases(protoCases)
                    .build();
            
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("Error getting all cases via gRPC: {}", e.getMessage());
            GetAllCasesReply reply = GetAllCasesReply.newBuilder()
                    .setSuccess(false)
                    .setMessage("Error retrieving cases: " + e.getMessage())
                    .build();
            
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
        }
    }
    
    @Override
    public void getCasesByUser(GetCasesByUserRequest request, StreamObserver<GetAllCasesReply> responseObserver) {
        try {
            log.info("gRPC GetCasesByUser request for user: {}", request.getUserId());
            
            List<Case> cases = caseService.getCasesByUserId(request.getUserId());
            List<edu.iug.shahd.caseproto.Case> protoCases = cases.stream()
                    .map(this::convertToProtoCase)
                    .collect(Collectors.toList());
            
            GetAllCasesReply reply = GetAllCasesReply.newBuilder()
                    .setSuccess(true)
                    .setMessage("Retrieved " + protoCases.size() + " cases for user " + request.getUserId())
                    .addAllCases(protoCases)
                    .build();
            
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("Error getting cases by user via gRPC: {}", e.getMessage());
            GetAllCasesReply reply = GetAllCasesReply.newBuilder()
                    .setSuccess(false)
                    .setMessage("Error retrieving cases: " + e.getMessage())
                    .build();
            
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
        }
    }
    
    @Override
    public void updateCase(UpdateCaseRequest request, StreamObserver<CaseReply> responseObserver) {
        try {
            log.info("gRPC UpdateCase request for case ID: {}", request.getCaseId());
            
            Case updatedCase = new Case();
            updatedCase.setTitle(request.getTitle());
            updatedCase.setDescription(request.getDescription());
            updatedCase.setStatus(request.getStatus());
            
            Case result = caseService.updateCase(request.getCaseId(), updatedCase);
            
            CaseReply reply = CaseReply.newBuilder()
                    .setSuccess(true)
                    .setMessage("Case updated successfully")
                    .setCase(convertToProtoCase(result))
                    .build();
            
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("Error updating case via gRPC: {}", e.getMessage());
            CaseReply reply = CaseReply.newBuilder()
                    .setSuccess(false)
                    .setMessage("Error updating case: " + e.getMessage())
                    .build();
            
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
        }
    }
    
    @Override
    public void deleteCase(DeleteCaseRequest request, StreamObserver<DeleteCaseReply> responseObserver) {
        try {
            log.info("gRPC DeleteCase request for case ID: {}", request.getCaseId());
            
            caseService.deleteCase(request.getCaseId());
            
            DeleteCaseReply reply = DeleteCaseReply.newBuilder()
                    .setSuccess(true)
                    .setMessage("Case deleted successfully")
                    .build();
            
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("Error deleting case via gRPC: {}", e.getMessage());
            DeleteCaseReply reply = DeleteCaseReply.newBuilder()
                    .setSuccess(false)
                    .setMessage("Error deleting case: " + e.getMessage())
                    .build();
            
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
        }
    }
    
    private edu.iug.shahd.caseproto.Case convertToProtoCase(Case jpaCase) {
        var builder = edu.iug.shahd.caseproto.Case.newBuilder()
                .setCaseId(jpaCase.getCaseId())
                .setUserId(jpaCase.getUserId())
                .setTitle(jpaCase.getTitle() != null ? jpaCase.getTitle() : "")
                .setDescription(jpaCase.getDescription() != null ? jpaCase.getDescription() : "")
                .setStatus(jpaCase.getStatus());
        
        if (jpaCase.getCreatedAt() != null) {
            builder.setCreatedAt(Timestamp.newBuilder()
                    .setSeconds(jpaCase.getCreatedAt().toEpochSecond(ZoneOffset.UTC))
                    .setNanos(jpaCase.getCreatedAt().getNano())
                    .build());
        }
        
        if (jpaCase.getUpdatedAt() != null) {
            builder.setUpdatedAt(Timestamp.newBuilder()
                    .setSeconds(jpaCase.getUpdatedAt().toEpochSecond(ZoneOffset.UTC))
                    .setNanos(jpaCase.getUpdatedAt().getNano())
                    .build());
        }
        
        return builder.build();
    }
}
