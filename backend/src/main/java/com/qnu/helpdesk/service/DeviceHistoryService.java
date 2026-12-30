package com.qnu.helpdesk.service;

import com.qnu.helpdesk.dto.*;
import com.qnu.helpdesk.entity.*;
import com.qnu.helpdesk.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeviceHistoryService {

    private final DeviceRepository deviceRepository;
    private final RequestRepository requestRepository;
    private final RequestLogRepository requestLogRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public DeviceHistoryResponse findHistory(
            Long deviceId,
            String username
    ) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Tài khoản không tồn tại"
                ));

        if (!"MANAGER".equals(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Không có quyền tra cứu lịch sử thiết bị"
            );
        }

        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy thiết bị"
                ));

        // Lịch sử yêu cầu hỗ trợ và sửa chữa
        List<DeviceHistoryResponse.RequestHistory> requests =
                requestRepository.findByDevice_Id(deviceId)
                        .stream()
                        .sorted(Comparator.comparing(
                                Request::getId).reversed())
                        .map(request ->
                                new DeviceHistoryResponse.RequestHistory(
                                        RequestResponse.from(request),
                                        requestLogRepository
                                                .findByRequest_IdOrderByCreatedAtAsc(
                                                        request.getId()
                                                )
                                                .stream()
                                                .map(RequestLogResponse::from)
                                                .toList()
                                )
                        )
                        .toList();

        // Lịch sử bảo trì thiết bị
        List<MaintenanceResponse> maintenances =
                maintenanceRepository.findByDevice_Id(deviceId)
                        .stream()
                        .sorted(Comparator.comparing(
                                Maintenance::getId).reversed())
                        .map(this::toMaintenanceResponse)
                        .toList();

        return new DeviceHistoryResponse(
                device,
                requests,
                maintenances
        );
    }

    private MaintenanceResponse toMaintenanceResponse(
            Maintenance maintenance
    ) {

        Device device = maintenance.getDevice();
        User technician = maintenance.getTechnician();

        return new MaintenanceResponse(
                maintenance.getId(),
                device.getId(),
                device.getDeviceCode(),
                device.getDeviceName(),
                maintenance.getTitle(),
                maintenance.getMaintenanceDate(),
                maintenance.getStatus(),
                maintenance.getDescription(),
                maintenance.getCreatedAt(),
                technician == null
                        ? null : technician.getId(),
                technician == null
                        ? null : technician.getFullName(),
                maintenance.getResultNote(),
                maintenance.getCompletedAt()
        );
    }
}