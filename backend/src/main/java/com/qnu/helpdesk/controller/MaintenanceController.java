package com.qnu.helpdesk.controller;

import com.qnu.helpdesk.dto.*;
import com.qnu.helpdesk.service.MaintenanceService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maintenances")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    public MaintenanceController(
            MaintenanceService maintenanceService
    ) {
        this.maintenanceService = maintenanceService;
    }

    // Xem danh sách bảo trì theo vai trò
    @GetMapping
    public List<MaintenanceResponse> getAll(
            Authentication authentication
    ) {
        return maintenanceService.getAll(
                authentication.getName()
        );
    }

    // FR-09: Lập kế hoạch bảo trì
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MaintenanceResponse create(
            @RequestBody MaintenanceRequest request,
            Authentication authentication
    ) {
        return maintenanceService.create(
                request,
                authentication.getName()
        );
    }

    // FR-09: Cập nhật kế hoạch bảo trì
    @PutMapping("/{id}")
    public MaintenanceResponse update(
            @PathVariable Long id,
            @RequestBody MaintenanceRequest request,
            Authentication authentication
    ) {
        return maintenanceService.update(
                id,
                request,
                authentication.getName()
        );
    }

    // FR-09: Phân công bảo trì
    @PutMapping("/{id}/assign")
    public MaintenanceResponse assign(
            @PathVariable Long id,
            @Valid @RequestBody AssignMaintenanceDto dto,
            Authentication authentication
    ) {
        return maintenanceService.assign(
                id,
                dto,
                authentication.getName()
        );
    }

    // FR-11: Tiếp nhận và hoàn thành bảo trì
    @PutMapping("/{id}/status")
    public MaintenanceResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMaintenanceStatusDto dto,
            Authentication authentication
    ) {
        return maintenanceService.updateStatus(
                id,
                dto,
                authentication.getName()
        );
    }
}