package com.qnu.helpdesk.controller;

import com.qnu.helpdesk.dto.DeviceRequest;
import com.qnu.helpdesk.dto.DeviceHistoryResponse;
import com.qnu.helpdesk.entity.Device;
import com.qnu.helpdesk.service.DeviceService;
import com.qnu.helpdesk.service.DeviceHistoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;
    private final DeviceHistoryService deviceHistoryService;

    @GetMapping
    public List<Device> findAll(
            @RequestParam(defaultValue = "") String keyword) {
        return deviceService.findAll(keyword);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Device create(
            @Valid @RequestBody DeviceRequest request) {
        return deviceService.create(request);
    }

    @PutMapping("/{id}")
    public Device update(
            @PathVariable Long id,
            @Valid @RequestBody DeviceRequest request) {
        return deviceService.update(id, request);
    }

    // FR-13: Tra cứu lịch sử theo thiết bị
    @GetMapping("/{id}/history")
    public DeviceHistoryResponse findHistory(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return deviceHistoryService.findHistory(
                id,
                authentication.getName()
        );
    }
}