package com.letstravel.travel.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;

import java.util.UUID;

@FeignClient(name = "media-service", url = "${services.media.url:http://media-service:8083}")
public interface MediaClient {
    @PostMapping(value = "/api/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    MediaResponse upload(@RequestPart("file") MultipartFile file,
                         @RequestParam("category") String category,
                         @RequestParam(value = "referenceId", required = false) String referenceId);

    @GetMapping("/api/media")
    Page<MediaResponse> findByReference(@RequestParam("category") String category,
                                        @RequestParam("referenceId") String referenceId,
                                        @RequestParam("page") int page,
                                        @RequestParam("size") int size);

    @DeleteMapping("/api/media/{id}")
    void delete(@PathVariable("id") UUID id);

    record MediaResponse(UUID id, String originalFilename, String contentType, long size,
                         String category, UUID ownerId, String referenceId, String url) { }
}
