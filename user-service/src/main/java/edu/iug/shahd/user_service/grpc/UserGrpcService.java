package edu.iug.shahd.user_service.grpc;

import edu.iug.shahd.user_service.DTO.UserCreateRequest;
import edu.iug.shahd.user_service.DTO.UserUpdateRequest;
import edu.iug.shahd.user_service.exception.UserNotFoundException;
import edu.iug.shahd.user_service.model.User;
import edu.iug.shahd.user_service.service.UserService;
import edu.iug.shahd.userproto.*;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@GrpcService
public class UserGrpcService extends UserServiceGrpc.UserServiceImplBase {

    private final UserService userService;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public UserGrpcService(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void getUser(GetUserRequest request, StreamObserver<UserReply> responseObserver) {
        try {
            log.debug("gRPC: Getting user by id: {}", request.getUserId());
            Optional<User> userOpt = userService.getUserById(request.getUserId());
            
            UserReply reply = userOpt.map(this::mapToUserReply)
                    .orElse(UserReply.newBuilder().setFound(false).setSuccess(false).setMessage("User not found").build());
            
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error getting user by id: {}", request.getUserId(), e);
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void getUserByEmail(GetUserByEmailRequest request, StreamObserver<UserReply> responseObserver) {
        try {
            log.debug("gRPC: Getting user by email: {}", request.getEmail());
            Optional<User> userOpt = userService.getUserByEmail(request.getEmail());
            
            UserReply reply = userOpt.map(this::mapToUserReply)
                    .orElse(UserReply.newBuilder().setFound(false).build());
            
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error getting user by email: {}", request.getEmail(), e);
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void createUser(CreateUserRequest request, StreamObserver<UserReply> responseObserver) {
        try {
            log.info("gRPC: Creating user with email: {}", request.getEmail());
            UserCreateRequest createRequest = new UserCreateRequest(request.getName(), request.getEmail(), request.getPhone(), request.getStatus());
            User createdUser = userService.createUser(createRequest);
            
            UserReply reply = mapToUserReply(createdUser);
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation when creating user: {}", request.getEmail(), e);
            responseObserver.onError(Status.ALREADY_EXISTS.withDescription("User with this email already exists").asRuntimeException());
        } catch (Exception e) {
            log.error("Error creating user: {}", request.getEmail(), e);
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void updateUser(UpdateUserRequest request, StreamObserver<UserReply> responseObserver) {
        try {
           log.info("gRPC: Updating user with id: {}", request.getUserId());
            UserUpdateRequest updateRequest = new UserUpdateRequest(request.getName(), request.getEmail(), request.getPhone(), request.getStatus());
            User updatedUser = userService.updateUser(request.getUserId(), updateRequest);
            
            UserReply reply = mapToUserReply(updatedUser);
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
        } catch (UserNotFoundException e) {
            log.error("User not found when updating: {}", request.getUserId(), e);
            responseObserver.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation when updating user: {}", request.getUserId(), e);
            responseObserver.onError(Status.ALREADY_EXISTS.withDescription("User with this email already exists").asRuntimeException());
        } catch (Exception e) {
            log.error("Error updating user: {}", request.getUserId(), e);
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void deleteUser(DeleteUserRequest request, StreamObserver<DeleteUserReply> responseObserver) {
        try {
            log.info("gRPC: Deleting user with id: {}", request.getUserId());
            userService.deleteUser(request.getUserId());
            
            DeleteUserReply reply = DeleteUserReply.newBuilder()
                    .setSuccess(true)
                    .setMessage("User deleted successfully")
                    .build();
            
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
        } catch (UserNotFoundException e) {
            log.error("User not found when deleting: {}", request.getUserId(), e);
            responseObserver.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            log.error("Error deleting user: {}", request.getUserId(), e);
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void listUsers(ListUsersRequest request, StreamObserver<ListUsersResponse> responseObserver) {
        try {
            log.debug("gRPC: Listing users");
            List<User> users = userService.getAllUsers();
            
            List<UserReply> userReplies = users.stream()
                    .map(this::mapToUserReply)
                    .collect(Collectors.toList());
            
            ListUsersResponse reply = ListUsersResponse.newBuilder()
                    .addAllUsers(userReplies)
                    .setTotalCount(users.size())
                    .setPage(request.getPage())
                    .setSize(request.getSize())
                    .build();
            
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error listing users", e);
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void userExists(UserExistsRequest request, StreamObserver<UserExistsResponse> responseObserver) {
        try {
            log.debug("gRPC: Checking if user exists by email: {}", request.getEmail());
            boolean exists = userService.existsByEmail(request.getEmail());
            
            UserExistsResponse reply = UserExistsResponse.newBuilder()
                    .setExists(exists)
                    .build();
            
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error checking user existence: {}", request.getEmail(), e);
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void validateUser(ValidateUserRequest request, StreamObserver<UserReply> responseObserver) {
        try {
            log.debug("gRPC: Validating user with id: {}", request.getUserId());
            Optional<User> userOpt = userService.getUserById(request.getUserId());
            
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                UserReply reply = mapToUserReply(user);
                responseObserver.onNext(reply);
                log.info("gRPC: User validation successful for id: {}", request.getUserId());
            } else {
                UserReply reply = UserReply.newBuilder()
                        .setSuccess(false)
                        .setMessage("User not found")
                        .setFound(false)
                        .build();
                responseObserver.onNext(reply);
                log.warn("gRPC: User validation failed - user not found with id: {}", request.getUserId());
            }
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error validating user: {}", request.getUserId(), e);
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    private UserReply mapToUserReply(User user) {
        // Build the User proto
        edu.iug.shahd.userproto.User.Builder userBuilder = edu.iug.shahd.userproto.User.newBuilder()
                .setUserId(user.getId())
                .setName(user.getName())
                .setEmail(user.getEmail());
        
        if (user.getPhone() != null) {
            userBuilder.setPhone(user.getPhone());
        }
        
        if (user.getStatus() != null) {
            userBuilder.setStatus(user.getStatus());
        }
        
        // Convert timestamps if needed
        if (user.getCreatedAt() != null) {
            com.google.protobuf.Timestamp createdTimestamp = com.google.protobuf.Timestamp.newBuilder()
                    .setSeconds(user.getCreatedAt().toEpochSecond(java.time.ZoneOffset.UTC))
                    .build();
            userBuilder.setCreatedAt(createdTimestamp);
        }
        
        if (user.getUpdatedAt() != null) {
            com.google.protobuf.Timestamp updatedTimestamp = com.google.protobuf.Timestamp.newBuilder()
                    .setSeconds(user.getUpdatedAt().toEpochSecond(java.time.ZoneOffset.UTC))
                    .build();
            userBuilder.setUpdatedAt(updatedTimestamp);
        }
        
        return UserReply.newBuilder()
                .setSuccess(true)
                .setMessage("User found successfully")
                .setUser(userBuilder.build())
                .setFound(true)
                .build();
    }
}
