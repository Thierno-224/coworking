package com.tmb.coworking.reservation.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record ReservationRequestDTO(
        Long roomId,

        @NotNull(message = "La date de debut est obligatoire")
        @FutureOrPresent(message = "La date doit etre dans le future")
        LocalDateTime startTime,

        @NotNull(message = "La date de fin est obligatoire")
        @Future(message = "La date doit etre dans le future")
        LocalDateTime endTime
) {
}
