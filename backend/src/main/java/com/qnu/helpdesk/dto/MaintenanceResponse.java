package com.qnu.helpdesk.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record MaintenanceResponse(
        Long id,
        Long deviceId,
        String deviceCode,
        String deviceName,
        String title,
        LocalDate maintenanceDate,
        String status,
        String description,
        LocalDateTime createdAt,
        Long technicianId,
        String technicianFullName,
        String resultNote,
        LocalDateTime completedAt
) {
}