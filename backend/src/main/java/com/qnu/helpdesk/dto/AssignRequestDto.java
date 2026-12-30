package com.qnu.helpdesk.dto;

import jakarta.validation.constraints.*;

public record AssignRequestDto(

        @NotNull
        @Positive
        Long technicianId

) {}