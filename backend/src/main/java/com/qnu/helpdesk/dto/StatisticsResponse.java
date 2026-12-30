package com.qnu.helpdesk.dto;

public record StatisticsResponse(
        long totalRequests,
        long pendingRequests,
        long assignedRequests,
        long inProgressRequests,
        long completedRequests,

        long totalDevices,
        long activeDevices,
        long brokenDevices,
        long maintenanceDevices
) {
}