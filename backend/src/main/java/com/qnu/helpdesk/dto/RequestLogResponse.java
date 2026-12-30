package com.qnu.helpdesk.dto;

import com.qnu.helpdesk.entity.RequestLog;
import java.time.LocalDateTime;

public record RequestLogResponse(

        Long id,
        Long requestId,
        Long updatedById,
        String updatedByName,
        String status,
        String note,
        LocalDateTime createdAt

) {

    public static RequestLogResponse from(RequestLog log) {

        return new RequestLogResponse(
                log.getId(),
                log.getRequest().getId(),
                log.getUpdatedBy().getId(),
                log.getUpdatedBy().getFullName(),
                log.getStatus(),
                log.getNote(),
                log.getCreatedAt()
        );
    }
}