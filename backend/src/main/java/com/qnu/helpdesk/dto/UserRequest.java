package com.qnu.helpdesk.dto;

import jakarta.validation.constraints.*;

public record UserRequest(

    @NotBlank
    @Size(max = 50)
    String username,

    @Size(min = 8, max = 72)
    String password,

    @NotBlank
    @Size(max = 100)
    String fullName,

    @Email
    @Size(max = 100)
    String email,

    @Size(max = 15)
    String phone,

    @Size(max = 100)
    String department,

    @NotBlank
    @Pattern(regexp = "USER|TECHNICIAN|MANAGER")
    String role

) {}