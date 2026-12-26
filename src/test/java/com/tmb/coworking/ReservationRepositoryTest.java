package com.tmb.coworking;

import com.tmb.coworking.reservation.ReservationEntity;
import com.tmb.coworking.reservation.ReservationRepository;
import com.tmb.coworking.reservation.ReservationStatus;
import com.tmb.coworking.room.RoomEntity;
import com.tmb.coworking.room.RoomRepository;
import com.tmb.coworking.user.UserRepository;
import com.tmb.coworking.user.Users;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

@DataJpaTest
public class ReservationRepositoryTest {

    Users user;
    RoomEntity room;

    @BeforeEach
    void setUp() {
        user = new Users();
        user.setFirstName("Thierno");
        user.setLastName("Bah");
        user.setUsername("thierno@test.com");
        user.setPassword("password123");
        user.setRole("USER");

        room = new RoomEntity();
        room.setName("Salle A");
        room.setDescription("Une belle salle");
        room.setImage("Image");
        room.setPricePerMinutes(1.0);
        room.setAvailable(true);
    }

    @Autowired
    ReservationRepository reservationRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    RoomRepository roomRepository;

    @Test
    void shouldRejectWhenConflictExist() {

        userRepository.saveAndFlush(user);
        roomRepository.saveAndFlush(room);

        ReservationEntity reservation = new ReservationEntity();
        reservation.setReference("RES-ABC");
        reservation.setStartTime(LocalDateTime.of(2026, 9, 11, 10, 0 ));
        reservation.setEndTime(LocalDateTime.of(2026, 9, 11, 12, 0 ));
        reservation.setRoom(room);
        reservation.setUser(user);
        reservation.setStatus(ReservationStatus.CONFIRMED);

        reservationRepository.saveAndFlush(reservation);

        ReservationEntity reservationConflict = new ReservationEntity();
        reservationConflict.setReference("RES-EFG");
        reservationConflict.setStartTime(LocalDateTime.of(2026, 9, 11, 11, 0 ));
        reservationConflict.setEndTime(LocalDateTime.of(2026, 9, 11, 13, 0 ));
        reservationConflict.setRoom(room);
        reservationConflict.setUser(user);
        reservationConflict.setStatus(ReservationStatus.CONFIRMED);

        var conflicts = reservationRepository.overlapping(
                room.getId(), reservationConflict.getStartTime(), reservationConflict.getEndTime());
        assertTrue(conflicts.contains(reservation));
        assertTrue(reservationRepository.overlapping(room.getId(), reservation.getEndTime(),
                reservation.getEndTime().plusHours(1)).isEmpty());
    }
}
