package com.qnu.helpdesk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateMaintenanceStatusDto(
        @NotBlank
        @Pattern(regexp = "IN_PROGRESS|COMPLETED")
        String status,

        @Size(max = 5000)
        String resultNote
) {
}