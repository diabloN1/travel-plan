package com.letstravel.admin.client;

import java.util.List;
import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.letstravel.admin.client.UserClient;

@FeignClient(name= "USER-SERVICE", url = "http://USER-SERVICE:8081")
public interface UserClient {
    @GetMapping("/api/users/managers")
    List<Managers> getAllManagers();

    // @GetMapping("/api/users/admin/dashboard")

    public record Managers(
        UUID id,
        String firstName,
        String lastName,
        String avatarUrl,
        String status
    ) {}
}
