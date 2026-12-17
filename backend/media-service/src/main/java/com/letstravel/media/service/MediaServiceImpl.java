package com.letstravel.media.service;

import com.letstravel.common.exception.BadRequestException;
import com.letstravel.common.exception.ForbiddenException;
import com.letstravel.common.exception.NotFoundException;
import com.letstravel.media.entity.Media;
import com.letstravel.media.entity.MediaCategory;
import com.letstravel.media.repository.MediaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MediaServiceImpl implements MediaService {
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/gif");
    private final MediaRepository repository;
    private final S3Client s3Client;
    private final Tika tika = new Tika();
    @Value("${minio.bucket}") private String bucket;

    @Override
    public Media upload(MultipartFile file, MediaCategory category, String referenceId, UUID ownerId, String role) throws IOException {
        authorizeCategory(category, referenceId, ownerId, role);
        validate(file);

        String detectedType;
        try (var input = file.getInputStream()) {
            detectedType = tika.detect(input);
        }
        if (!ALLOWED_TYPES.contains(detectedType)) throw new BadRequestException("Supported image formats are JPEG, PNG and GIF.");

        String objectKey = category.name().toLowerCase(Locale.ROOT) + "/" + UUID.randomUUID();
        try (var input = file.getInputStream()) {
            s3Client.putObject(PutObjectRequest.builder().bucket(bucket).key(objectKey)
                    .contentType(detectedType).contentLength(file.getSize()).build(),
                    RequestBody.fromInputStream(input, file.getSize()));
        } catch (RuntimeException exception) {
            log.error("Could not upload object to MinIO", exception);
            throw exception;
        }

        try {
            return repository.save(Media.builder()
                    .objectKey(objectKey)
                    .originalFilename(safeFilename(file.getOriginalFilename()))
                    .contentType(detectedType)
                    .size(file.getSize())
                    .category(category)
                    .ownerId(ownerId)
                    .referenceId(category == MediaCategory.USER ? ownerId.toString() : referenceId)
                    .build());
        } catch (RuntimeException exception) {
            // Avoid orphaned objects if metadata persistence fails.
            s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(objectKey).build());
            throw exception;
        }
    }

    private void authorizeCategory(MediaCategory category, String referenceId, UUID ownerId, String role) {
        if (category == MediaCategory.USER && referenceId != null && !referenceId.equals(ownerId.toString())) {
            throw new ForbiddenException("You can only upload media for your own user profile.");
        }
        if (category == MediaCategory.DESTINATION || category == MediaCategory.ACTIVITY) {
            if (referenceId == null || referenceId.isBlank()) {
                throw new BadRequestException("referenceId is required for destination and activity media.");
            }
            if (!"ADMIN".equals(role) && !"TRAVEL_MANAGER".equals(role)) {
                throw new ForbiddenException("Only travel managers and administrators can upload destination or activity media.");
            }
        }
    }

    private void validate(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) throw new BadRequestException("An image file is required.");
        if (file.getSize() > MAX_FILE_SIZE) throw new BadRequestException("Maximum image size is 5 MB.");
        BufferedImage image;
        try (var input = file.getInputStream()) {
            image = ImageIO.read(input);
        }
        if (image == null) throw new BadRequestException("The uploaded file is not a valid image.");
        if (image.getWidth() > 10000 || image.getHeight() > 10000) throw new BadRequestException("Image dimensions must not exceed 10000 x 10000 pixels.");
    }

    private String safeFilename(String filename) {
        if (filename == null || filename.isBlank()) return "image";
        String sanitized = filename.replace('\\', '/');
        sanitized = sanitized.substring(sanitized.lastIndexOf('/') + 1).replaceAll("[^a-zA-Z0-9._-]", "_");
        return sanitized.length() > 255 ? sanitized.substring(sanitized.length() - 255) : sanitized;
    }

    @Override public Media get(UUID id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Media not found."));
    }

    @Override public Resource download(UUID id) {
        Media media = get(id);
        ResponseInputStream<GetObjectResponse> stream = s3Client.getObject(GetObjectRequest.builder().bucket(bucket).key(media.getObjectKey()).build());
        return new InputStreamResource(stream);
    }

    @Override
    @Transactional
    public void delete(UUID id, UUID requesterId, boolean admin) {
        Media media = get(id);
        if (!admin && !media.getOwnerId().equals(requesterId)) throw new ForbiddenException("You are not allowed to delete this media.");
        s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(media.getObjectKey()).build());
        repository.delete(media);
    }

    @Override public Page<Media> getMine(UUID ownerId, Pageable pageable) { return repository.findAllByOwnerId(ownerId, pageable); }
    @Override public Page<Media> find(MediaCategory category, String referenceId, Pageable pageable) {
        if (category == null || referenceId == null || referenceId.isBlank()) throw new BadRequestException("Both category and referenceId are required.");
        return repository.findAllByCategoryAndReferenceId(category, referenceId, pageable);
    }
    @Override public long count() { return repository.count(); }
}
