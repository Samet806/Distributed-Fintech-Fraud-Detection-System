package com.fintech_system.user_service.service;


import com.fintech_system.user_service.model.User;
import com.fintech_system.user_service.model.UserStatus;
import com.fintech_system.user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@Transactional
@RequiredArgsConstructor
public class UserService {


    private final UserRepository userRepository;


    public Optional<User> getUserById(UUID userId) {
        log.debug(" Fetching user: {}", userId);
        return userRepository.findById(userId);
    }


    public Optional<User> getUserByEmail(String email) {
        log.debug(" Fetching user by email: {}", email);
        return userRepository.findByEmail(email);
    }


    public Optional<User> getUserByPhone(String phoneNumber) {
        log.debug(" Fetching user by phone: {}", phoneNumber);
        return userRepository.findByPhoneNumber(phoneNumber);
    }


    public User createUser(User user) {
        log.info(" Creating new user: {}", user.getEmail());

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        if (userRepository.existsByPhoneNumber(user.getPhoneNumber())) {
            throw new IllegalArgumentException("Phone number already exists");
        }

        user.setUserId(UUID.randomUUID());
        user.setStatus(UserStatus.PENDING_VERIFICATION);
        user.setEmailVerified(false);
        user.setPhoneVerified(false);

        return userRepository.save(user);
    }


    public User updateUser(UUID userId, User updatedUser) {
        log.info(" Updating user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));


        if (!user.getEmail().equals(updatedUser.getEmail())) {
            if (userRepository.existsByEmail(updatedUser.getEmail())) {
                throw new IllegalArgumentException("Email already exists");
            }
            user.setEmail(updatedUser.getEmail());
            user.setEmailVerified(false);
        }


        if (!user.getPhoneNumber().equals(updatedUser.getPhoneNumber())) {
            if (userRepository.existsByPhoneNumber(updatedUser.getPhoneNumber())) {
                throw new IllegalArgumentException("Phone number already exists");
            }
            user.setPhoneNumber(updatedUser.getPhoneNumber());
            user.setPhoneVerified(false);
        }

        user.setFullName(updatedUser.getFullName());

        return userRepository.save(user);
    }

    public User verifyEmail(UUID userId) {
        log.info(" Verifying email for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setEmailVerified(true);


        if (user.getPhoneVerified()) {
            user.setStatus(UserStatus.ACTIVE);
        }

        return userRepository.save(user);
    }


    public User verifyPhone(UUID userId) {
        log.info(" Verifying phone for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPhoneVerified(true);


        if (user.getEmailVerified()) {
            user.setStatus(UserStatus.ACTIVE);
        }

        return userRepository.save(user);
    }


    public User suspendUser(UUID userId) {
        log.warn(" Suspending user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setStatus(UserStatus.SUSPENDED);
        return userRepository.save(user);
    }


    public User banUser(UUID userId) {
        log.warn(" Banning user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setStatus(UserStatus.BANNED);
        return userRepository.save(user);
    }


    public User activateUser(UUID userId) {
        log.info("Activating user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setStatus(UserStatus.ACTIVE);
        return userRepository.save(user);
    }

    public boolean userExists(UUID userId) {
        return userRepository.existsById(userId);
    }
}