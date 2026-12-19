package com.letstravel.user.service.impl;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.letstravel.common.exception.NotFoundException;
import com.letstravel.user.dto.UserResponse;
import com.letstravel.user.client.MediaClient;
import com.letstravel.user.entity.User;
import com.letstravel.user.repository.UserRepository;
import com.letstravel.user.service.UserService;
import com.letstravel.user.dto.UpdateProfileRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final MediaClient mediaClient;

    public UserResponse me(UUID userId) {
        return resolveUser(userId);
    }

    @Override
    public UserResponse updateAvatar(UUID userId, UUID mediaId) {
        MediaClient.MediaResponse media = mediaClient.get(mediaId);
        if (!"USER".equals(media.category()) || !userId.equals(media.ownerId())) {
            throw new com.letstravel.common.exception.ForbiddenException(
                    "The selected media is not a USER image owned by the authenticated user.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("No user found with this id!"));
        user.setProfileUrl(media.url());
        return new UserResponse(userRepository.save(user));
    }

    private UserResponse resolveUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("No user found with this id!"));
        return new UserResponse(user);
    }

    @Override
    public UserResponse updateProfile(UUID userId, UpdateProfileRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("No user found with this id!"));

        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());

        return new UserResponse(userRepository.save(user));
    }
}
