package com.tmb.coworking.review.dto;

public record ReviewResponseDTO(
        Long id,
        String username,
        String roomName,
        int rating,
        String comment
) {
}
