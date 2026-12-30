package com.qnu.helpdesk.dto;

import com.qnu.helpdesk.entity.Device;
import java.util.List;

public record DeviceHistoryResponse(

        Device device,
        List<RequestHistory> requests,
        List<MaintenanceResponse> maintenances

) {

    public record RequestHistory(
            RequestResponse request,
            List<RequestLogResponse> logs
    ) {
    }
}