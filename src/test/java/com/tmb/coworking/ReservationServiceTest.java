package com.tmb.coworking;

import com.tmb.coworking.exceptions.BadRequestException;
import com.tmb.coworking.exceptions.NotFoundException;
import com.tmb.coworking.reservation.ReservationEntity;
import com.tmb.coworking.reservation.ReservationRepository;
import com.tmb.coworking.reservation.ReservationService;
import com.tmb.coworking.reservation.ReservationStatus;
import com.tmb.coworking.reservation.dto.ReservationRequestDTO;
import com.tmb.coworking.reservation.dto.ReservationResponseDTO;
import com.tmb.coworking.room.RoomEntity;
import com.tmb.coworking.room.RoomRepository;
import com.tmb.coworking.user.UserRepository;
import com.tmb.coworking.user.Users;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import com.tmb.coworking.reservation.BookingSchedule;
import org.junit.jupiter.api.BeforeEach;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    private static final Long ROOM_ID = 1L;
    private static final String USERNAME = "test@gmail.com";

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Authentication authentication;

    private ReservationService reservationService;

    @BeforeEach
    void init() {
        var clock = Clock.fixed(Instant.parse("2026-05-01T10:00:00Z"), ZoneId.of("Europe/Paris"));
        reservationService = new ReservationService(reservationRepository, roomRepository, userRepository,
                new BookingSchedule(clock));
    }

    private final LocalDateTime start = LocalDateTime.of(2026, 6, 1, 11, 0);
    private final LocalDateTime end = LocalDateTime.of(2026, 6, 1, 13, 0);

    private ReservationRequestDTO validRequest() {
        return new ReservationRequestDTO(ROOM_ID, start, end);
    }

    private ReservationRequestDTO request(LocalDateTime start, LocalDateTime end) {
        return new ReservationRequestDTO(ROOM_ID, start, end);
    }

    private RoomEntity availableRoom() {
        RoomEntity room = new RoomEntity();
        room.setId(ROOM_ID);
        room.setName("Salle A");
        room.setAvailable(true);
        room.setPricePerMinutes(1.0);
        return room;
    }

    private RoomEntity unavailableRoom() {
        RoomEntity room = availableRoom();
        room.setAvailable(false);
        return room;
    }

    private Users connectedUser() {
        Users user = new Users();
        user.setId(1L);
        user.setUsername(USERNAME);
        user.setFirstName("Thierno");
        user.setLastName("Bah");
        return user;
    }

    private void mockRoomFound(RoomEntity room) {
        when(roomRepository.findLockedById(ROOM_ID)).thenReturn(Optional.of(room));
    }

    private void mockRoomNotFound() {
        when(roomRepository.findLockedById(ROOM_ID)).thenReturn(Optional.empty());
    }

    private void mockConnectedUserFound(Users user) {
        when(authentication.getName()).thenReturn(USERNAME);
        when(userRepository.findByUsername(USERNAME)).thenReturn(user);
    }

    private void mockConnectedUserNotFound() {
        when(authentication.getName()).thenReturn(USERNAME);
        when(userRepository.findByUsername(USERNAME)).thenReturn(null);
    }

    private void mockNoReservationConflict(RoomEntity room) {
        when(reservationRepository.overlapping(room.getId(), start, end)).thenReturn(List.of());
    }

    private void mockReservationConflict(RoomEntity room) {
        when(reservationRepository.overlapping(room.getId(), start, end))
                .thenReturn(List.of(savedReservation(room, connectedUser())));
    }

    private ReservationEntity savedReservation(RoomEntity room, Users user) {
        ReservationEntity reservation = new ReservationEntity();
        reservation.setId(1L);
        reservation.setReference("REF-123");
        reservation.setStartTime(start);
        reservation.setEndTime(end);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setTotalPrice(120.0);
        reservation.setRoom(room);
        reservation.setUser(user);
        return reservation;
    }

    @Test
    void shouldRejectWhenRoomNotFound() {
        mockConnectedUserFound(connectedUser());
        mockRoomNotFound();

        assertThrows(
                NotFoundException.class,
                () -> reservationService.bookRoom(validRequest(), authentication)
        );
    }

    @Test
    void shouldRejectWhenConnectedUserNotFound() {
        mockConnectedUserNotFound();

        assertThrows(
                NotFoundException.class,
                () -> reservationService.bookRoom(validRequest(), authentication)
        );
    }

    @Test
    void shouldRejectWhenStartTimeIsAfterEndTime() {
        RoomEntity room = availableRoom();
        Users user = connectedUser();

        mockRoomFound(room);
        mockConnectedUserFound(user);

        ReservationRequestDTO invalidRequest = request(
                LocalDateTime.of(2026, 6, 1, 14, 0),
                LocalDateTime.of(2026, 6, 1, 13, 0)
        );

        assertThrows(
                BadRequestException.class,
                () -> reservationService.bookRoom(invalidRequest, authentication)
        );
    }

    @Test
    void shouldRejectWhenDurationIsUnder60Minutes() {
        RoomEntity room = availableRoom();
        Users user = connectedUser();

        mockRoomFound(room);
        mockConnectedUserFound(user);

        ReservationRequestDTO invalidRequest = request(
                LocalDateTime.of(2026, 6, 9, 11, 0),
                LocalDateTime.of(2026, 6, 9, 11, 30)
        );

        assertThrows(
                BadRequestException.class,
                () -> reservationService.bookRoom(invalidRequest, authentication)
        );
    }

    @Test
    void shouldRejectWhenRoomIsNotAvailable() {
        RoomEntity room = unavailableRoom();
        Users user = connectedUser();

        mockRoomFound(room);
        mockConnectedUserFound(user);

        assertThrows(
                BadRequestException.class,
                () -> reservationService.bookRoom(validRequest(), authentication)
        );
    }

    @Test
    void shouldRejectWhenReservationConflictExists() {
        RoomEntity room = availableRoom();
        Users user = connectedUser();

        mockRoomFound(room);
        mockConnectedUserFound(user);
        mockReservationConflict(room);

        assertThrows(
                BadRequestException.class,
                () -> reservationService.bookRoom(validRequest(), authentication)
        );
    }

    @Test
    void shouldBookRoomSuccessfully() {
        RoomEntity room = availableRoom();
        Users user = connectedUser();
        ReservationEntity savedReservation = savedReservation(room, user);

        mockRoomFound(room);
        mockConnectedUserFound(user);
        mockNoReservationConflict(room);

        when(reservationRepository.save(any(ReservationEntity.class)))
                .thenReturn(savedReservation);

        ReservationResponseDTO result =
                reservationService.bookRoom(validRequest(), authentication);

        assertEquals("REF-123", result.reference());
        assertEquals(120.0, result.totalPrice());
        assertEquals(ReservationStatus.CONFIRMED, result.status());

        verify(reservationRepository).save(any(ReservationEntity.class));
    }
}
