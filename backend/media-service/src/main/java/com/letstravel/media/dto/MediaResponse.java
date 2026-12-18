package com.letstravel.media.dto;

import com.letstravel.media.entity.Media;
import com.letstravel.media.entity.MediaCategory;

import java.time.LocalDateTime;
import java.util.UUID;

public record MediaResponse(
        UUID id,
        String originalFilename,
        String contentType,
        long size,
        MediaCategory category,
        UUID ownerId,
        String referenceId,
        String url,
        LocalDateTime createdAt
) {
    public static MediaResponse from(Media media) {
        return new MediaResponse(media.getId(), media.getOriginalFilename(), media.getContentType(),
                media.getSize(), media.getCategory(), media.getOwnerId(), media.getReferenceId(),
                "/api/media/" + media.getId() + "/content", media.getCreatedAt());
    }
}
