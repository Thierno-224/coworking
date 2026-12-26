package com.tmb.coworking.reservation;

import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BookingScheduleTest {
    private final BookingSchedule schedule = new BookingSchedule(
            Clock.fixed(Instant.parse("2026-06-01T10:15:30Z"), ZoneId.of("Europe/Paris")));

    @Test
    void skipsPastTimeWeekendsAndFixedHolidays() {
        var monday = LocalDate.of(2026, 6, 1);
        assertThat(schedule.available(monday, List.of()).get(0).startTime()).isEqualTo(monday.atTime(12, 16));
        assertThat(schedule.available(monday.minusWeeks(1), List.of())).isEmpty();
        assertThat(schedule.available(monday.plusDays(5), List.of())).isEmpty();
        assertThat(schedule.available(LocalDate.of(2026, 7, 14), List.of())).isEmpty();
    }
}
