package com.seatreservation.dto;

import com.seatreservation.entity.Status;
import jakarta.validation.constraints.*;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record ReservationDto(
        @NotNull
        Long id,

        @NotNull
        @Positive
        Long hallId,

        @NotBlank
        String hallName,

        @NotBlank
        @Size(min = 1, max = 200)
        String staffFullName,

        @NotNull
        @Future
        LocalDateTime beginDateTime,

        @NotNull
        @Future
        LocalDateTime endDateTime,

        @NotNull
        Status status

) {}