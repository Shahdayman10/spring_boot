package edu.iug.shahd.case_service.service;

import edu.iug.shahd.userproto.GetUserRequest;
import edu.iug.shahd.userproto.UserReply;
import edu.iug.shahd.userproto.UserServiceGrpc;
import edu.iug.shahd.userproto.ValidateUserRequest;
import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserGrpcClient {

    @GrpcClient("user-service")
    private UserServiceGrpc.UserServiceBlockingStub userServiceStub;

    /**
     * Validate if user exists and is active
     * @param userId the user ID to validate
     * @return UserValidationResult with validation details
     */
    public UserValidationResult getUser(String userId) {
        try {
            log.debug("Validating user with ID: {}", userId);
            
            ValidateUserRequest request = ValidateUserRequest.newBuilder()
                    .setUserId(userId)
                    .build();
            
            UserReply reply = userServiceStub.validateUser(request);
            
            boolean found = reply.getFound() && reply.getSuccess();
            String message = found ? "User is valid and active" : reply.getMessage();
            
            log.debug("User validation result for {}: found={}, message={}", userId, found, message);
            
            return new UserValidationResult(found, message);
            
        } catch (StatusRuntimeException e) {
            log.warn("Failed to validate user {} via gRPC: {}", userId, e.getStatus());
            
            // In case user-service is down, we could implement fallback logic here
            // For now, we assume user doesn't exist if service is unavailable
            return new UserValidationResult(false, "User validation service unavailable: " + e.getStatus().getCode());
        } catch (Exception e) {
            log.error("Unexpected error validating user {}: {}", userId, e.getMessage());
            return new UserValidationResult(false, "User validation failed: " + e.getMessage());
        }
    }
    
    /**
     * Get full user details (for future use)
     * @param userId the user ID
     * @return UserReply with full user information
     */
    public UserReply getUserDetails(String userId) {
        try {
            log.debug("Fetching user details for ID: {}", userId);
            
            GetUserRequest request = GetUserRequest.newBuilder()
                    .setUserId(userId)
                    .build();
            
            return userServiceStub.getUser(request);
            
        } catch (StatusRuntimeException e) {
            log.warn("Failed to get user details for {} via gRPC: {}", userId, e.getStatus());
            throw e;
        }
    }
    
    /**
     * Result class for user validation
     */
    public static class UserValidationResult {
        private final boolean found;
        private final String message;
        
        public UserValidationResult(boolean found, String message) {
            this.found = found;
            this.message = message;
        }
        
        public boolean getFound() {
            return found;
        }
        
        public String getMessage() {
            return message;
        }
        
        @Override
        public String toString() {
            return String.format("UserValidationResult{found=%s, message='%s'}", found, message);
        }
    }
}
