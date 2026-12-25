package com.tmb.coworking.review.dto;

import java.time.LocalDateTime;

public record ReviewResponseDTO(
        Long id,
        String username,
        String roomName,
        int rating,
        String comment,
        LocalDateTime createdAt
) {
}
