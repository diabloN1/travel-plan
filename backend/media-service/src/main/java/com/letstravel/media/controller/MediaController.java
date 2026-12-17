package com.letstravel.media.controller;

import com.letstravel.media.dto.MediaResponse;
import com.letstravel.media.entity.Media;
import com.letstravel.media.entity.MediaCategory;
import com.letstravel.media.service.MediaService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequestMapping("/api/media")
@RequiredArgsConstructor
public class MediaController {
    private final MediaService mediaService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<MediaResponse> upload(
            @RequestPart("file") @NotNull MultipartFile file,
            @RequestParam MediaCategory category,
            @RequestParam(required = false) String referenceId,
            @AuthenticationPrincipal Jwt jwt) throws Exception {
        Media media = mediaService.upload(file, category, referenceId, UUID.fromString(jwt.getSubject()), jwt.getClaimAsString("role"));
        return ResponseEntity.status(201).body(MediaResponse.from(media));
    }

    @GetMapping("/{id}")
    public MediaResponse get(@PathVariable UUID id) { return MediaResponse.from(mediaService.get(id)); }

    @GetMapping("/{id}/content")
    public ResponseEntity<Resource> content(@PathVariable UUID id) {
        Media media = mediaService.get(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(media.getContentType()))
                .contentLength(media.getSize())
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + media.getOriginalFilename().replace("\"", "") + "\"")
                .body(mediaService.download(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        mediaService.delete(id, UUID.fromString(jwt.getSubject()), "ADMIN".equals(jwt.getClaimAsString("role")));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mine")
    @PreAuthorize("isAuthenticated()")
    public Page<MediaResponse> mine(@AuthenticationPrincipal Jwt jwt,
                                    @PageableDefault(size = 20, sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return mediaService.getMine(UUID.fromString(jwt.getSubject()), pageable).map(MediaResponse::from);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('TRAVEL_MANAGER', 'ADMIN')")
    public Page<MediaResponse> byReference(@RequestParam MediaCategory category, @RequestParam String referenceId,
                                           @PageableDefault(size = 20, sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return mediaService.find(category, referenceId, pageable).map(MediaResponse::from);
    }

    @GetMapping("/count")
    @PreAuthorize("hasRole('ADMIN')")
    public long count() { return mediaService.count(); }
}
