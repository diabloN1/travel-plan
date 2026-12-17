package com.letstravel.media.service;

import com.letstravel.media.entity.Media;
import com.letstravel.media.entity.MediaCategory;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

public interface MediaService {
    Media upload(MultipartFile file, MediaCategory category, String referenceId, UUID ownerId, String role) throws IOException;
    Media get(UUID id);
    Resource download(UUID id);
    void delete(UUID id, UUID requesterId, boolean admin);
    Page<Media> getMine(UUID ownerId, Pageable pageable);
    Page<Media> find(MediaCategory category, String referenceId, Pageable pageable);
    long count();
}
