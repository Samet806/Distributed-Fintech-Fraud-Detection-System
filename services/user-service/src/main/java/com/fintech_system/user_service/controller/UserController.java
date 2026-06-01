package com.fintech_system.user_service.controller;

import com.fintech_system.user_service.dto.CreateUserRequest;
import com.fintech_system.user_service.dto.UpdateUserRequest;
import com.fintech_system.user_service.dto.UserDTO;
import com.fintech_system.user_service.mapper.UserMapper;
import com.fintech_system.user_service.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@Slf4j
@RequiredArgsConstructor
public class UserController {


    private final UserService userService;


    private final UserMapper userMapper;


    @PostMapping
    public ResponseEntity<UserDTO> createUser(@RequestBody CreateUserRequest request) {
        log.info(" Creating user: {}", request.getEmail());
        var user = userService.createUser(userMapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userMapper.toDTO(user));
    }

    /**
     * User getir (ID ile)
     */
    @GetMapping("/{userId}")
    public ResponseEntity<UserDTO> getUser(@PathVariable UUID userId) {
        log.info(" Fetching user: {}", userId);
        var user = userService.getUserById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(userMapper.toDTO(user));
    }

    /**
     * User getir (email ile)
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<UserDTO> getUserByEmail(@PathVariable String email) {
        log.info(" Fetching user by email: {}", email);
        var user = userService.getUserByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(userMapper.toDTO(user));
    }

    /**
     * User güncelle
     */
    @PutMapping("/{userId}")
    public ResponseEntity<UserDTO> updateUser(
            @PathVariable UUID userId,
            @RequestBody UpdateUserRequest request) {
        log.info("Updating user: {}", userId);
        var user = userService.getUserById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        userMapper.updateEntityFromRequest(request, user);
        var updated = userService.updateUser(userId, user);
        return ResponseEntity.ok(userMapper.toDTO(updated));
    }

    /**
     * Email doğrulaması
     */
    @PostMapping("/{userId}/verify-email")
    public ResponseEntity<UserDTO> verifyEmail(@PathVariable UUID userId) {
        log.info(" Verifying email for user: {}", userId);
        var user = userService.verifyEmail(userId);
        return ResponseEntity.ok(userMapper.toDTO(user));
    }

    /**
     * Telefon doğrulaması
     */
    @PostMapping("/{userId}/verify-phone")
    public ResponseEntity<UserDTO> verifyPhone(@PathVariable UUID userId) {
        log.info(" Verifying phone for user: {}", userId);
        var user = userService.verifyPhone(userId);
        return ResponseEntity.ok(userMapper.toDTO(user));
    }

    /**
     * User'ı suspend et
     */
    @PostMapping("/{userId}/suspend")
    public ResponseEntity<UserDTO> suspendUser(@PathVariable UUID userId) {
        log.warn("Suspending user: {}", userId);
        var user = userService.suspendUser(userId);
        return ResponseEntity.ok(userMapper.toDTO(user));
    }

    /**
     * User'ı ban et
     */
    @PostMapping("/{userId}/ban")
    public ResponseEntity<UserDTO> banUser(@PathVariable UUID userId) {
        log.warn(" Banning user: {}", userId);
        var user = userService.banUser(userId);
        return ResponseEntity.ok(userMapper.toDTO(user));
    }

    /**
     * User'ı aktif yap
     */
    @PostMapping("/{userId}/activate")
    public ResponseEntity<UserDTO> activateUser(@PathVariable UUID userId) {
        log.info(" Activating user: {}", userId);
        var user = userService.activateUser(userId);
        return ResponseEntity.ok(userMapper.toDTO(user));
    }

    /**
     * Health check
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "User Service");
        return ResponseEntity.ok(response);
    }

    /**
     * Exception handling
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleException(RuntimeException e) {
        Map<String, String> response = new HashMap<>();
        response.put("error", "Error");
        response.put("message", e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}