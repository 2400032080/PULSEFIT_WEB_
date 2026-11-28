
package com.pulsefit.auth.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.pulsefit.auth.entity.User;
import com.pulsefit.auth.repository.UserRepository;
import com.pulsefit.auth.util.JwtUtil;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository repository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        if (!validUser(user)) {
            return ResponseEntity.badRequest()
                    .body("Name, email and password are required.");
        }

        if (repository.findByEmail(user.getEmail().trim()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Email is already registered.");
        }

        user.setEmail(user.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("USER");
        user.setTrainerId(null);

        User savedUser = repository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(safeUserResponse(savedUser));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        if (user.getEmail() == null || user.getEmail().isBlank()
                || user.getPassword() == null || user.getPassword().isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Email and password are required.");
        }

        User existingUser = repository.findByEmail(
                user.getEmail().trim().toLowerCase());

        if (existingUser == null || existingUser.getPassword() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password.");
        }

        String storedPassword = existingUser.getPassword();
        String rawPassword = user.getPassword();

        boolean passwordMatches;

        if (storedPassword.startsWith("$2a$")
                || storedPassword.startsWith("$2b$")
                || storedPassword.startsWith("$2y$")) {

            passwordMatches = passwordEncoder.matches(
                    rawPassword, storedPassword);

        } else {
            passwordMatches = storedPassword.equals(rawPassword);

            if (passwordMatches) {
                existingUser.setPassword(passwordEncoder.encode(rawPassword));
                repository.save(existingUser);
            }
        }

        if (!passwordMatches) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password.");
        }

        String token = jwtUtil.generateToken(
                existingUser.getId(),
                existingUser.getEmail(),
                existingUser.getRole());

        return ResponseEntity.ok(token);
    }

    // Change password for the currently authenticated user.
    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @RequestBody ChangePasswordRequest request,
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Authentication required.");
        }

        if (request == null
                || request.getCurrentPassword() == null
                || request.getCurrentPassword().isBlank()
                || request.getNewPassword() == null
                || request.getNewPassword().isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Current password and new password are required.");
        }

        if (request.getNewPassword().length() < 8) {
            return ResponseEntity.badRequest()
                    .body("New password must contain at least 8 characters.");
        }

        if (request.getNewPassword().equals(request.getCurrentPassword())) {
            return ResponseEntity.badRequest()
                    .body("New password must be different from current password.");
        }

        User user = repository.findByEmail(
                authentication.getName().trim().toLowerCase());

        if (user == null || user.getPassword() == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User account not found.");
        }

        if (!passwordEncoder.matches(
                request.getCurrentPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Current password is incorrect.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        repository.save(user);

        return ResponseEntity.ok(
                "Password changed successfully. Please log in again.");
    }

    @PostMapping("/create-admin")
    public ResponseEntity<?> createAdmin(
            @RequestBody User user, Authentication authentication) {
        if (!isAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Access denied. Only Admin can create Admin accounts.");
        }
        return createPrivilegedUser(user, "ADMIN");
    }

    @PostMapping("/create-trainer")
    public ResponseEntity<?> createTrainer(
            @RequestBody User user, Authentication authentication) {
        if (!isAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Access denied. Only Admin can create Trainer accounts.");
        }
        return createPrivilegedUser(user, "TRAINER");
    }

    private ResponseEntity<?> createPrivilegedUser(User user, String role) {
        if (!validUser(user)) {
            return ResponseEntity.badRequest()
                    .body("Name, email and password are required.");
        }

        String email = user.getEmail().trim().toLowerCase();

        if (repository.findByEmail(email) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Email is already registered.");
        }

        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(role);
        user.setTrainerId(null);

        User savedUser = repository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(safeUserResponse(savedUser));
    }

    @GetMapping("/users")
    public ResponseEntity<?> getUsers(Authentication authentication) {
        if (!isAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Access denied. Only Admin can view all users.");
        }

        List<Map<String, Object>> users = repository.findAll()
                .stream().map(this::safeUserResponse).toList();

        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUser(
            @PathVariable Long id, Authentication authentication) {
        if (!isAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Access denied. Only Admin can view user details.");
        }

        User user = repository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found.");
        }

        return ResponseEntity.ok(safeUserResponse(user));
    }

    @PutMapping("/users/{userId}/assign-trainer")
    public ResponseEntity<?> assignTrainer(
            @PathVariable Long userId,
            @RequestBody TrainerAssignmentRequest request,
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Access denied. Only Admin can assign trainers.");
        }

        User user = repository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found.");
        }

        if (!"USER".equals(user.getRole())) {
            return ResponseEntity.badRequest()
                    .body("Only USER accounts can be assigned to trainers.");
        }

        if (request == null || request.getTrainerId() == null) {
            user.setTrainerId(null);
        } else {
            User trainer = repository.findById(request.getTrainerId())
                    .orElse(null);

            if (trainer == null || !"TRAINER".equals(trainer.getRole())) {
                return ResponseEntity.badRequest()
                        .body("Invalid trainer ID.");
            }

            user.setTrainerId(trainer.getId());
        }

        User savedUser = repository.save(user);
        Map<String, Object> response = safeUserResponse(savedUser);
        response.put("message", "Trainer assignment updated successfully");

        return ResponseEntity.ok(response);
    }

    private boolean validUser(User user) {
        return user != null
                && user.getName() != null && !user.getName().isBlank()
                && user.getEmail() != null && !user.getEmail().isBlank()
                && user.getPassword() != null && !user.getPassword().isBlank();
    }

    private boolean isAdmin(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }

    private Map<String, Object> safeUserResponse(User user) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", user.getId());
        response.put("name", user.getName());
        response.put("email", user.getEmail());
        response.put("role", user.getRole());
        response.put("trainerId", user.getTrainerId());
        return response;
    }

    public static class ChangePasswordRequest {
        private String currentPassword;
        private String newPassword;

        public String getCurrentPassword() {
            return currentPassword;
        }

        public void setCurrentPassword(String currentPassword) {
            this.currentPassword = currentPassword;
        }

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }

    public static class TrainerAssignmentRequest {
        private Long trainerId;

        public Long getTrainerId() {
            return trainerId;
        }

        public void setTrainerId(Long trainerId) {
            this.trainerId = trainerId;
        }
    }
}
