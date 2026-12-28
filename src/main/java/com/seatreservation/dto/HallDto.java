package com.seatreservation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;

@Builder
public record HallDto(

        @NotNull
        @Positive
        Long id,

        @NotBlank
        String hallName

) {
}