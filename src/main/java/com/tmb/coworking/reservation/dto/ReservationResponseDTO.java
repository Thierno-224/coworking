package com.tmb.coworking.reservation.dto;

import com.tmb.coworking.reservation.ReservationStatus;

import java.time.LocalDateTime;

public record ReservationResponseDTO(
        Long id,
        String reference,
        LocalDateTime startTime,
        LocalDateTime endTime,
        ReservationStatus status,
        double totalPrice,
        String roomName,
        String username,
        String imageRoom
) {}
