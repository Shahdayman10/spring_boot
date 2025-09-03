package edu.iug.shahd.user_service.service;

import edu.iug.shahd.user_service.DTO.UserCreateRequest;
import edu.iug.shahd.user_service.DTO.UserUpdateRequest;
import edu.iug.shahd.user_service.exception.UserNotFoundException;
import edu.iug.shahd.user_service.model.User;
import edu.iug.shahd.user_service.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@Transactional
public class UserService {
    
    private final UserRepository userRepository;
    
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        log.debug("Fetching all users");
        return userRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public Page<User> getAllUsers(Pageable pageable) {
        log.debug("Fetching users with pagination: {}", pageable);
        return userRepository.findAll(pageable);
    }
    
    @Transactional(readOnly = true)
    public Optional<User> getUserById(String id) {
        log.debug("Fetching user by id: {}", id);
        return userRepository.findById(id);
    }
    
    @Transactional(readOnly = true)
    public User getUserByIdOrThrow(String id) {
        return getUserById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
    }
    
    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(String email) {
        log.debug("Fetching user by email: {}", email);
        return userRepository.findByEmail(email);
    }
    
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.findByEmail(email).isPresent();
    }
    
    public User createUser(UserCreateRequest request) {
        log.debug("Creating user with email: {}", request.getEmail());
        
        // Check if user already exists
        if (existsByEmail(request.getEmail())) {
            throw new DataIntegrityViolationException("User with email " + request.getEmail() + " already exists");
        }
        
        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setStatus(request.getStatus());
        
        User savedUser = userRepository.save(user);
        log.info("Created user with id: {} and email: {}", savedUser.getId(), savedUser.getEmail());
        return savedUser;
    }
    
    public User createUser(String name, String email) {
        UserCreateRequest request = new UserCreateRequest();
        request.setName(name);
        request.setEmail(email);
        return createUser(request);
    }
    
    public User updateUser(String id, UserUpdateRequest request) {
        log.debug("Updating user with id: {}", id);
        
        User existingUser = getUserByIdOrThrow(id);
        
        // Check if email is being changed and if new email already exists
        if (!existingUser.getEmail().equals(request.getEmail()) && 
            existsByEmail(request.getEmail())) {
            throw new DataIntegrityViolationException("User with email " + request.getEmail() + " already exists");
        }
        
        existingUser.setName(request.getName());
        existingUser.setEmail(request.getEmail());
        existingUser.setPhone(request.getPhone());
        existingUser.setStatus(request.getStatus());
        
        User updatedUser = userRepository.save(existingUser);
        log.info("Updated user with id: {}", updatedUser.getId());
        return updatedUser;
    }
    
    public void deleteUser(String id) {
        log.debug("Deleting user with id: {}", id);
        
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException("User not found with id: " + id);
        }
        
        userRepository.deleteById(id);
        log.info("Deleted user with id: {}", id);
    }
    
    @Transactional(readOnly = true)
    public long getUserCount() {
        return userRepository.count();
    }
}
