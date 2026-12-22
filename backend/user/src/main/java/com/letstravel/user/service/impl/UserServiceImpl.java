package com.letstravel.user.service.impl;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.letstravel.common.exception.ForbiddenException;
import com.letstravel.common.exception.NotFoundException;
import com.letstravel.user.dto.RegisterRequest;
import com.letstravel.user.dto.UpdateMe;
import com.letstravel.user.dto.UpdateUserRequest;
import com.letstravel.user.dto.UserResponse;
import com.letstravel.user.client.MediaClient;
import com.letstravel.user.entity.Role;
import com.letstravel.user.entity.User;
import com.letstravel.user.entity.UserStatus;
import com.letstravel.user.repository.UserRepository;
import com.letstravel.user.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final MediaClient mediaClient;
    private final PasswordEncoder passwordEncoder;

    public UserResponse me(UUID userId) {
        return resolveUser(userId);
    }

    @Override
    public UserResponse updateAvatar(UUID userId, UUID mediaId) {
        MediaClient.MediaResponse media = mediaClient.get(mediaId);
        if (!"USER".equals(media.category()) || !userId.equals(media.ownerId())) {
            throw new ForbiddenException(
                    "The selected media is not a USER image owned by the authenticated user.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("No user found with this id!"));
        user.setProfileUrl(media.url());
        user.setUpdatedAt(LocalDateTime.now());
        return new UserResponse(userRepository.save(user));
    }

    public UserResponse updateMe(UpdateMe request, UUID currentUserId) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new NotFoundException("No user found with this id!"));
        boolean updated = false;
        if (request.firstName() != null) {
            user.setFirstName(request.firstName());
            updated = true;
        }
        if (request.lastName() != null) {
            user.setLastName(request.lastName());
            updated = true;
        }
        if (request.password() != null) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
            updated = true;
        }
        if (updated) {
            user.setUpdatedAt(LocalDateTime.now());
        }

        return new UserResponse(userRepository.save(user));
    }

    public UserResponse createUser(RegisterRequest request) {
        User user = new User();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.valueOf(request.role().name()));
        user.setCreatedAt(LocalDateTime.now());
        user = userRepository.save(user);
        return new UserResponse(user);
    }

    @Transactional
    public UserResponse updateUser(UpdateUserRequest request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("No user found with this id!"));
        boolean updated = false;
        if (request.firstName() != null) {
            user.setFirstName(request.firstName());
            updated = true;
        }
        if (request.lastName() != null) {
            user.setLastName(request.lastName());
            updated = true;
        }
        if (request.password() != null) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
            updated = true;
        }
        if (request.role() != null) {
            user.setRole(Role.valueOf(request.role().name()));
            updated = true;
        }
        if (request.status() != null) {
            if (user.getStatus() != UserStatus.WAITING_VERIFICATION && request.status() == UserStatus.WAITING_VERIFICATION) {
                throw new ForbiddenException("Cannot change status to WAITING_VERIFICATION");
            }
            user.setStatus(request.status());
            updated = true;
        }
        if (updated) {
            user.setUpdatedAt(LocalDateTime.now());
        }

        return new UserResponse(userRepository.save(user));
    }
    
    @Transactional
    public void deleteAvatar(UUID currentUserId, UUID avatarId) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new NotFoundException("No user found with this id!"));
        
        MediaClient.MediaResponse media = mediaClient.get(avatarId);
        if (!Role.ADMIN.equals(user.getRole()) && (!"USER".equals(media.category()) || !currentUserId.equals(media.ownerId()))) {
            throw new ForbiddenException(
                    "The selected media is not a USER image owned by the authenticated user.");
        }
        if (user.getProfileUrl() != null) {
            mediaClient.delete(avatarId);
            user.setProfileUrl(null);
            userRepository.save(user);
        }
    }

    // public void deleteUser(UUID userId) {
    //     User user = userRepository.findById(userId)
    //             .orElseThrow(() -> new NotFoundException("No user found with this id!"));
    //     if (user.getProfileUrl() != null) {
    //         mediaClient.delete(UUID.fromString(user.getProfileUrl()));
    //     }
    //     userRepository.delete(user);
    // }

    private UserResponse resolveUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("No user found with this id!"));
        return new UserResponse(user);
    }
}
