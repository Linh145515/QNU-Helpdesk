package com.qnu.helpdesk.controller;

import com.qnu.helpdesk.dto.StatisticsResponse;
import com.qnu.helpdesk.repository.DeviceRepository;
import com.qnu.helpdesk.repository.RequestRepository;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final RequestRepository requestRepository;
    private final DeviceRepository deviceRepository;

    public StatisticsController(
            RequestRepository requestRepository,
            DeviceRepository deviceRepository
    ) {
        this.requestRepository = requestRepository;
        this.deviceRepository = deviceRepository;
    }

    @GetMapping
    public StatisticsResponse getStatistics() {
        return new StatisticsResponse(
                requestRepository.count(),
                requestRepository.countByStatus("PENDING"),
                requestRepository.countByStatus("ASSIGNED"),
                requestRepository.countByStatus("IN_PROGRESS"),
                requestRepository.countByStatus("COMPLETED"),

                deviceRepository.count(),
                deviceRepository.countByStatus("ACTIVE"),
                deviceRepository.countByStatus("BROKEN"),
                deviceRepository.countByStatus("MAINTENANCE")
        );
    }
}