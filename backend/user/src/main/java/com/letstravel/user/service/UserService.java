package com.letstravel.user.service;

import java.util.UUID;

import com.letstravel.user.dto.RegisterRequest;
import com.letstravel.user.dto.UpdateMe;
import com.letstravel.user.dto.UpdateUserRequest;
import com.letstravel.user.dto.UserResponse;

public interface UserService {
    UserResponse me(UUID userId);
    UserResponse updateAvatar(UUID userId, UUID mediaId);
    UserResponse createUser(RegisterRequest request);
    UserResponse updateUser(UpdateUserRequest request, UUID userId);
    UserResponse updateMe(UpdateMe request, UUID userId);
    void deleteAvatar(UUID currentUserId, UUID avatarId);
    // void deleteUser(UUID userId);
}