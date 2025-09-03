package edu.iug.shahd.case_service.service;

import edu.iug.shahd.userproto.UserReply;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * Fallback implementation for testing when user-service is not available
 */
@Service
@Slf4j
@ConditionalOnProperty(name = "case-service.user-validation.fallback-mode", havingValue = "true")
public class FallbackUserGrpcClient extends UserGrpcClient {

    /**
     * Override to provide fallback behavior - always returns true for testing
     */
    @Override
    public UserValidationResult getUser(String userId) {
        log.warn("Using fallback user validation for user: {}", userId);
        
        // For testing purposes, allow specific test users
        if (userId != null && (userId.startsWith("user") || userId.startsWith("test"))) {
            return new UserValidationResult(true, "User validated via fallback (testing mode)");
        }
        
        return new UserValidationResult(false, "Unknown user (fallback mode)");
    }

    /**
     * Override to provide fallback behavior
     */
    @Override
    public UserReply getUserDetails(String userId) {
        log.warn("Using fallback user details for user: {}", userId);
        
        // Return mock user reply for testing
        return UserReply.newBuilder()
                .setSuccess(true)
                .setMessage("Fallback user details")
                .build();
    }
}
