package com.tmb.coworking.room.dto;

public record RoomResponseDTO(
        Long id,
        String name,
        String description,
        double pricePerHour,
        boolean available,
        String image
) {}
