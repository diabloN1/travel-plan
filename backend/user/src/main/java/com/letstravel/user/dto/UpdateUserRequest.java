package com.letstravel.user.dto;

import com.letstravel.user.entity.UserStatus;

public record UpdateUserRequest(
        String firstName,
        String lastName,
        String password,
        RegisterRole role,
        UserStatus status
) {
    
}
