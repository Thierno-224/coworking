package com.tmb.coworking.room.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UpdateRoomRequest(

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 255) String name,

        @NotBlank(message = "La description est obligatoire")
        @Size(max = 255) String description,

        @NotNull(message = "Le prix est obligatoire")
        @Positive(message = "Le prix doit être supérieur à 0")
        @Digits(integer = 7, fraction = 2) Double pricePerMinutes,

        @NotNull(message = "La disponibilité est obligatoire")
        Boolean available

) {
}