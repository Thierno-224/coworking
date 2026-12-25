package com.tmb.coworking.user.dto;

public record UserResponseDTO(
        Long id,
        String firstName,
        String lastName,
        String username,
        String role
) {}
