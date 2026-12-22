package com.letstravel.user.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;

import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import com.letstravel.user.dto.UserResponse;
import com.letstravel.user.dto.RegisterRequest;
import com.letstravel.user.dto.UpdateAvatarRequest;
import com.letstravel.user.dto.UpdateMe;
import com.letstravel.user.dto.UpdateUserRequest;
import com.letstravel.user.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {

        UUID currentId = getCurrentId(jwt);
        System.out.println("cuurent user id" + currentId.toString());
        return userService.me(currentId);
    }

    @PatchMapping("/me/avatar")
    @PreAuthorize("isAuthenticated()")
    public UserResponse updateAvatar(@Valid @RequestBody UpdateAvatarRequest request,
                                     @AuthenticationPrincipal Jwt jwt) {
        return userService.updateAvatar(getCurrentId(jwt), request.mediaId());
    }

    @DeleteMapping("/avatar/{avatarId}")
    @PreAuthorize("isAuthenticated()")
    public void deleteAvatar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID avatarId) {
        userService.deleteAvatar(getCurrentId(jwt), avatarId);
    }

    @PatchMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public UserResponse updateUser(@Valid @RequestBody UpdateUserRequest request,
                                   @AuthenticationPrincipal Jwt jwt) {
        return userService.updateUser(request, getCurrentId(jwt));
    }

    @PatchMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public UserResponse updateMe(@Valid @RequestBody UpdateMe request,
                                 @AuthenticationPrincipal Jwt jwt) {
        return userService.updateMe(request, getCurrentId(jwt));
    }

    @PostMapping("/admin/create-user")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse createUser(@Valid @RequestBody RegisterRequest request) {
        return userService.createUser(request);
    }

    @PatchMapping("/admin/update-user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse updateUser(@Valid @RequestBody UpdateUserRequest request, @PathVariable String userId) {
        return userService.updateUser(request, UUID.fromString(userId));
    }

    // @DeleteMapping("/admin/delete-user/{userId}")
    // @PreAuthorize("hasRole('ADMIN')")
    // public void deleteUser(@PathVariable String userId) {
    //     userService.deleteUser(UUID.fromString(userId));
    // }


    private UUID getCurrentId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
