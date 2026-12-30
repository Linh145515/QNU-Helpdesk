package com.qnu.helpdesk.dto;

import jakarta.validation.constraints.*;

public record CreateRequestDto(

        @NotNull
        @Positive
        Long deviceId,

        @NotBlank
        @Size(max = 200)
        String title,

        @NotBlank
        @Size(max = 5000)
        String description

) {}