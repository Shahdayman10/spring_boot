package edu.iug.shahd.user_service.controller;

import edu.iug.shahd.user_service.DTO.UserCreateRequest;
import edu.iug.shahd.user_service.DTO.UserResponse;
import edu.iug.shahd.user_service.DTO.UserUpdateRequest;
import edu.iug.shahd.user_service.model.User;
import edu.iug.shahd.user_service.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@Validated
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        log.info("Fetching all users");
        List<User> users = userService.getAllUsers();
        List<UserResponse> response = users.stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/paged")
    public ResponseEntity<Page<UserResponse>> getAllUsersPaged(
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        log.info("Fetching users with pagination: {}", pageable);
        Page<User> users = userService.getAllUsers(pageable);
        Page<UserResponse> response = users.map(this::mapToUserResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable String id) {
        log.info("Fetching user by id: {}", id);
        return userService.getUserById(id)
                .map(this::mapToUserResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/by-email")
    public ResponseEntity<UserResponse> getUserByEmail(
            @RequestParam @Valid @Email String email) {
        log.info("Fetching user by email: {}", email);
        return userService.getUserByEmail(email)
                .map(this::mapToUserResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserCreateRequest request) {
        log.info("Creating user with email: {}", request.getEmail());
        User createdUser = userService.createUser(request);
        UserResponse response = mapToUserResponse(createdUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable String id,
            @Valid @RequestBody UserUpdateRequest request) {
        log.info("Updating user with id: {}", id);
        User updatedUser = userService.updateUser(id, request);
        UserResponse response = mapToUserResponse(updatedUser);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        log.info("Deleting user with id: {}", id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/count")
    public ResponseEntity<Long> getUserCount() {
        long count = userService.getUserCount();
        return ResponseEntity.ok(count);
    }
    
    @GetMapping("/exists")
    public ResponseEntity<Boolean> checkUserExists(
            @RequestParam @Valid @Email String email) {
        boolean exists = userService.existsByEmail(email);
        return ResponseEntity.ok(exists);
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
