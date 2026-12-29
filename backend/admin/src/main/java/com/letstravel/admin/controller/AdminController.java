package com.letstravel.admin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.letstravel.admin.dtos.DashboardResponse;
import com.letstravel.admin.serivce.AdminService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
   private final AdminService adminService;
   // Get All MANAGERS
   @GetMapping("/dashboard")
   public ResponseEntity<DashboardResponse> getData() {
       DashboardResponse dashboardResponse = adminService.getDashboardMetrics();
       return ResponseEntity.ok(dashboardResponse);
   }
}
