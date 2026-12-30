package com.qnu.helpdesk.dto;

import com.qnu.helpdesk.entity.User;
import java.time.LocalDateTime;

public record UserResponse(
    Long id,
    String username,
    String fullName,
    String email,
    String phone,
    String department,
    String role,
    LocalDateTime createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
            user.getId(),
            user.getUsername(),
            user.getFullName(),
            user.getEmail(),
            user.getPhone(),
            user.getDepartment(),
            user.getRole(),
            user.getCreatedAt()
        );
    }
}