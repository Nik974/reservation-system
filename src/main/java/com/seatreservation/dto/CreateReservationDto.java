package com.seatreservation.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record CreateReservationDto(

        @NotBlank
        @Size(min = 1, max = 100)
        String staffFullName,

        @NotNull
        @Positive
        Long hallId,

        @NotNull
        @Future
        LocalDateTime beginDateTime,

        @NotNull
        @Future
        LocalDateTime endDateTime

) {
}