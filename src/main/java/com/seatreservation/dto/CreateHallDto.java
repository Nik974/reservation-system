package com.seatreservation.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateHallDto(
        @NotBlank
        String hallName
) {
}