package com.letstravel.user.service;

import java.util.UUID;

import com.letstravel.user.dto.UpdateProfileRequest;
import com.letstravel.user.dto.UserResponse;

public interface UserService {

    UserResponse me(UUID userId);

    UserResponse updateAvatar(UUID userId, UUID mediaId);

    UserResponse updateProfile(UUID userId, UpdateProfileRequest request);
}