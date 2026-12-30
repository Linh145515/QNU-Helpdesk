package com.qnu.helpdesk.dto;

import com.qnu.helpdesk.entity.Request;
import java.time.LocalDateTime;

public record RequestResponse(

        Long id,
        String requestCode,

        Long userId,
        String userFullName,

        Long deviceId,
        String deviceCode,
        String deviceName,

        Long technicianId,
        String technicianFullName,

        String title,
        String description,
        String status,

        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {

    public static RequestResponse from(Request request) {

        return new RequestResponse(
                request.getId(),
                request.getRequestCode(),

                request.getUser().getId(),
                request.getUser().getFullName(),

                request.getDevice().getId(),
                request.getDevice().getDeviceCode(),
                request.getDevice().getDeviceName(),

                request.getTechnician() == null
                        ? null
                        : request.getTechnician().getId(),

                request.getTechnician() == null
                        ? null
                        : request.getTechnician().getFullName(),

                request.getTitle(),
                request.getDescription(),
                request.getStatus(),
                request.getCreatedAt(),
                request.getUpdatedAt()
        );
    }
}