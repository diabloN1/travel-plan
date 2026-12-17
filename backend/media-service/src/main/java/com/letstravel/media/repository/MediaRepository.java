package com.letstravel.media.repository;

import com.letstravel.media.entity.Media;
import com.letstravel.media.entity.MediaCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MediaRepository extends JpaRepository<Media, UUID> {
    Page<Media> findAllByOwnerId(UUID ownerId, Pageable pageable);
    Page<Media> findAllByCategoryAndReferenceId(MediaCategory category, String referenceId, Pageable pageable);
}
