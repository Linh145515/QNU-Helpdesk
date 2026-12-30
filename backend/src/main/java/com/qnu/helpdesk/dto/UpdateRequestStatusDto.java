package com.qnu.helpdesk.dto;

import jakarta.validation.constraints.*;

public record UpdateRequestStatusDto(

        @NotBlank
        @Pattern(regexp = "IN_PROGRESS|COMPLETED")
        String status,

        @NotBlank
        @Size(max = 5000)
        String note

) {}