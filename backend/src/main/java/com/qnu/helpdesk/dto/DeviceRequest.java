package com.qnu.helpdesk.dto;

import jakarta.validation.constraints.*;

public record DeviceRequest(

    @NotBlank
    @Size(max = 30)
    String deviceCode,

    @NotBlank
    @Size(max = 150)
    String deviceName,

    @Size(max = 50)
    String category,

    @Size(max = 100)
    String location,

    @NotBlank
    @Pattern(regexp = "ACTIVE|BROKEN|MAINTENANCE")
    String status,

    @Size(max = 5000)
    String description

) {}