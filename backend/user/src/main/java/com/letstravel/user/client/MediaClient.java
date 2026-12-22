package com.letstravel.user.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

/** Reads media metadata to ensure only a user's own USER-category image becomes their avatar. */
@FeignClient(name = "media-service", url = "${services.media.url:http://media-service:8083}")
public interface MediaClient {
    @GetMapping("/api/media/{id}")
    MediaResponse get(@PathVariable("id") UUID id);

    @DeleteMapping("/api/media/{id}")
    void delete(@PathVariable UUID id);

    record MediaResponse(UUID id, String category, UUID ownerId, String url) { }
}
