package com.qnu.helpdesk.controller;

import com.qnu.helpdesk.dto.*;
import com.qnu.helpdesk.service.RequestService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
public class RequestController {

    private final RequestService requestService;

    // FR-05
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RequestResponse create(
            @Valid @RequestBody CreateRequestDto dto,
            Authentication authentication
    ) {

        return requestService.create(
                dto,
                authentication.getName()
        );
    }

    // FR-06, FR-07, FR-08
    @GetMapping
    public List<RequestResponse> findAll(
            Authentication authentication
    ) {

        return requestService.findAll(
                authentication.getName()
        );
    }

    // Danh sách nhân viên kỹ thuật
    @GetMapping("/technicians")
    public List<UserResponse> findTechnicians(
            Authentication authentication
    ) {

        return requestService.findTechnicians(
                authentication.getName()
        );
    }

    // FR-07
    @PutMapping("/{id}/assign")
    public RequestResponse assign(
            @PathVariable Long id,
            @Valid @RequestBody AssignRequestDto dto,
            Authentication authentication
    ) {

        return requestService.assign(
                id,
                dto,
                authentication.getName()
        );
    }

    // FR-08
    @PutMapping("/{id}/status")
    public RequestResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRequestStatusDto dto,
            Authentication authentication
    ) {

        return requestService.updateStatus(
                id,
                dto,
                authentication.getName()
        );
    }

    // Lịch sử xử lý
    @GetMapping("/{id}/logs")
    public List<RequestLogResponse> findLogs(
            @PathVariable Long id,
            Authentication authentication
    ) {

        return requestService.findLogs(
                id,
                authentication.getName()
        );
    }
}