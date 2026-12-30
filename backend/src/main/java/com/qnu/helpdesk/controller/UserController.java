package com.qnu.helpdesk.controller;

import com.qnu.helpdesk.dto.UserRequest;
import com.qnu.helpdesk.dto.UserResponse;
import com.qnu.helpdesk.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public List<UserResponse> findAll(
            @RequestParam(defaultValue = "") String keyword) {
        return userService.findAll(keyword);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(
            @Valid @RequestBody UserRequest request) {
        return userService.create(request);
    }

    @PutMapping("/{id}")
    public UserResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest request,
            Authentication authentication) {

        return userService.update(
                id,
                request,
                authentication.getName()
        );
    }
}