package com.letstravel.user.service;

import java.util.UUID;

import com.letstravel.user.dto.UserResponse;
import java.util.UUID;

public interface UserService {
    UserResponse me(UUID userId);
    UserResponse updateAvatar(UUID userId, UUID mediaId);
}