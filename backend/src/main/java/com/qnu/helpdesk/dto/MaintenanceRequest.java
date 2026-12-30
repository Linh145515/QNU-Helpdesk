package com.qnu.helpdesk.dto;

import java.time.LocalDate;

public record MaintenanceRequest(
        Long deviceId,
        String title,
        LocalDate maintenanceDate,
        String description
) {
}