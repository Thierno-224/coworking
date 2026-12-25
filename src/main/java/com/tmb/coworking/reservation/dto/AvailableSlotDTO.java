package com.tmb.coworking.reservation.dto;

import java.time.LocalDateTime;

public record AvailableSlotDTO(
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}
