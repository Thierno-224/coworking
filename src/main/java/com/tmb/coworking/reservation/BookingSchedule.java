package com.tmb.coworking.reservation;

import com.tmb.coworking.exceptions.BadRequestException;
import com.tmb.coworking.reservation.dto.AvailableSlotDTO;
import org.springframework.stereotype.Component;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Component
public class BookingSchedule {
    private static final java.util.Set<MonthDay> CLOSED_DAYS = java.util.Set.of(
            MonthDay.of(1, 1), MonthDay.of(5, 1), MonthDay.of(5, 8), MonthDay.of(7, 14),
            MonthDay.of(8, 15), MonthDay.of(11, 1), MonthDay.of(11, 11), MonthDay.of(12, 25));
    private static final LocalTime OPEN = LocalTime.of(8, 0);
    private static final LocalTime CLOSE = LocalTime.of(20, 0);
    private static final Duration MINIMUM = Duration.ofHours(1);

    private final Clock clock;

    public BookingSchedule(Clock clock) {
        this.clock = clock;
    }

    private boolean isOpenDay(LocalDate date) {
        return date.getDayOfWeek().getValue() <= DayOfWeek.FRIDAY.getValue() && !CLOSED_DAYS.contains(MonthDay.from(date));
    }

    long durationInMinutes(LocalDateTime start, LocalDateTime end) {
        if (start.isBefore(LocalDateTime.now(clock))) {
            throw new BadRequestException("Choisissez un créneau à venir.");
        }
        if (!isOpenDay(start.toLocalDate()) || !start.toLocalDate().equals(end.toLocalDate())
                || start.toLocalTime().isBefore(OPEN) || end.toLocalTime().isAfter(CLOSE)) {
            throw new BadRequestException("Choisissez un jour d’ouverture entre 8 h et 20 h, hors week-end et jours fériés.");
        }
        if (!start.equals(start.truncatedTo(ChronoUnit.MINUTES)) || !end.equals(end.truncatedTo(ChronoUnit.MINUTES))) {
            throw new BadRequestException("Les heures doivent être exprimées à la minute près.");
        }
        Duration duration = Duration.between(start, end);
        if (duration.compareTo(MINIMUM) < 0) {
            throw new BadRequestException("La durée minimale est d’une heure.");
        }
        return duration.toMinutes();
    }

    List<AvailableSlotDTO> available(LocalDate date, List<ReservationEntity> bookings) {
        LocalDateTime now = LocalDateTime.now(clock);
        if (!isOpenDay(date) || date.isBefore(now.toLocalDate())) return List.of();

        LocalDateTime cursor = date.atTime(OPEN);
        if (cursor.isBefore(now)) {
            cursor = now.truncatedTo(ChronoUnit.MINUTES);
            if (cursor.isBefore(now)) cursor = cursor.plusMinutes(1);
        }
        LocalDateTime close = date.atTime(CLOSE);
        List<AvailableSlotDTO> slots = new ArrayList<>();
        for (ReservationEntity booking : bookings) {
            LocalDateTime next = booking.getStartTime();
            addIfBookable(slots, cursor, next.isAfter(close) ? close : next);
            if (booking.getEndTime().isAfter(cursor)) cursor = booking.getEndTime();
        }
        addIfBookable(slots, cursor, close);
        return slots;
    }

    private void addIfBookable(List<AvailableSlotDTO> slots, LocalDateTime start, LocalDateTime end) {
        if (Duration.between(start, end).compareTo(MINIMUM) >= 0) {
            slots.add(new AvailableSlotDTO(start, end));
        }
    }
}
