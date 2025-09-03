package edu.iug.shahd.user_service.graphql;

import edu.iug.shahd.user_service.DTO.UserCreateRequest;
import edu.iug.shahd.user_service.DTO.UserResponse;
import edu.iug.shahd.user_service.DTO.UserUpdateRequest;
import edu.iug.shahd.user_service.model.User;
import edu.iug.shahd.user_service.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Controller
public class UserGraphQLController {

    private final UserService userService;

    public UserGraphQLController(UserService userService) {
        this.userService = userService;
    }

    @QueryMapping
    public List<UserResponse> users() {
        log.debug("GraphQL: Fetching all users");
        return userService.getAllUsers().stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    @QueryMapping
    public UserResponse userById(@Argument String id) {
        log.debug("GraphQL: Fetching user by id: {}", id);
        User user = userService.getUserByIdOrThrow(id);
        return mapToUserResponse(user);
    }
    
    @QueryMapping
    public UserResponse userByEmail(@Argument String email) {
        log.debug("GraphQL: Fetching user by email: {}", email);
        User user = userService.getUserByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
        return mapToUserResponse(user);
    }
    
    @QueryMapping
    public Integer userCount() {
        log.debug("GraphQL: Getting user count");
        return (int) userService.getUserCount();
    }
    
    @QueryMapping
    public Boolean userExistsByEmail(@Argument String email) {
        log.debug("GraphQL: Checking if user exists by email: {}", email);
        return userService.existsByEmail(email);
    }

    @MutationMapping
    public UserResponse createUser(
            @Argument String name,
            @Argument String email,
            @Argument String phone,
            @Argument String status
    ) {
        log.info("GraphQL: Creating user with email: {}", email);
        UserCreateRequest request = new UserCreateRequest(name, email, phone, status);
        User createdUser = userService.createUser(request);
        return mapToUserResponse(createdUser);
    }
    
    @MutationMapping
    public UserResponse updateUser(
            @Argument String id,
            @Argument String name,
            @Argument String email,
            @Argument String phone,
            @Argument String status
    ) {
        log.info("GraphQL: Updating user with id: {}", id);
        UserUpdateRequest request = new UserUpdateRequest(name, email, phone, status);
        User updatedUser = userService.updateUser(id, request);
        return mapToUserResponse(updatedUser);
    }
    
    @MutationMapping
    public Boolean deleteUser(@Argument String id) {
        log.info("GraphQL: Deleting user with id: {}", id);
        userService.deleteUser(id);
        return true;
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .version(user.getVersion() != null ? user.getVersion().intValue() : null)
                .build();
    }
}
