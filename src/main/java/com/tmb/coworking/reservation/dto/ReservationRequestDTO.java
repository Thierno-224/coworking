package com.tmb.coworking.reservation.dto;

import java.time.LocalDateTime;

public record ReservationRequestDTO(
        Long roomId,
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}
