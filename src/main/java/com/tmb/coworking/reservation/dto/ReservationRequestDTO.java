package com.tmb.coworking.reservation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

public record ReservationRequestDTO(@NotNull @Positive Long roomId,
                                    @NotNull LocalDateTime startTime,
                                    @NotNull LocalDateTime endTime) {}
