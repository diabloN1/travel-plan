package com.letstravel.user.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.letstravel.user.entity.Role;
import com.letstravel.user.entity.User;
import com.letstravel.user.entity.UserStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private UUID id;

    private String firstName;

    private String lastName;

    private String email;

    private Role role;

    private String avatarUrl;

    private LocalDateTime createdAt;

    private UserStatus status;

    public UserResponse(User user) {
        this.id = user.getId();
        this.firstName = user.getFirstName();
        this.lastName = user.getLastName();
        this.email = user.getEmail();
        this.role = user.getRole();
        this.avatarUrl = user.getProfileUrl();
        this.createdAt = user.getCreatedAt();
        this.status = user.getStatus();
    }
}