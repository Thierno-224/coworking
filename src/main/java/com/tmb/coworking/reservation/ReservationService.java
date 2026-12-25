package com.tmb.coworking.reservation;

import com.tmb.coworking.exceptions.BadRequestException;
import com.tmb.coworking.exceptions.NotFoundException;
import com.tmb.coworking.reservation.dto.AvailableSlotDTO;
import com.tmb.coworking.reservation.dto.ReservationRequestDTO;
import com.tmb.coworking.reservation.dto.ReservationResponseDTO;
import com.tmb.coworking.room.RoomEntity;
import com.tmb.coworking.room.RoomRepository;
import com.tmb.coworking.user.UserRepository;
import com.tmb.coworking.user.Users;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationService {
    private final ReservationRepository reservations;
    private final RoomRepository rooms;
    private final UserRepository users;
    private final BookingSchedule schedule;

    public List<AvailableSlotDTO> getAvailableSlots(Long roomId, LocalDate date) {
        RoomEntity room = rooms.findById(roomId).orElseThrow(() -> new NotFoundException("Salle introuvable."));
        if (!room.isAvailable()) return List.of();
        return schedule.available(date, reservations.overlapping(
                roomId, date.atStartOfDay(), date.plusDays(1).atStartOfDay()));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ReservationResponseDTO bookRoom(ReservationRequestDTO request, Authentication auth) {
        ReservationEntity booking = new ReservationEntity();
        booking.setUser(getUserOnLine(auth));
        booking.setStatus(ReservationStatus.CONFIRMED);
        booking.setReference("RES-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        return saveSlot(booking, request);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ReservationResponseDTO updateMyReservation(Authentication auth, String reference, ReservationRequestDTO request) {
        ReservationEntity booking = reservations.findByUserAndReference(getUserOnLine(auth), reference)
                .orElseThrow(() -> new NotFoundException("Réservation introuvable."));
        return saveSlot(booking, request);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ReservationResponseDTO updateReservationByRef(String reference, ReservationRequestDTO request) {
        return saveSlot(byReference(reference), request);
    }

    private ReservationResponseDTO saveSlot(ReservationEntity booking, ReservationRequestDTO request) {
        if (booking.getRoom() != null && !booking.getRoom().getId().equals(request.roomId())) {
            throw new BadRequestException("La modification porte uniquement sur les horaires.");
        }
        // Sérialiser les écritures d'une même salle, y compris pour le premier créneau.
        RoomEntity room = rooms.findLockedById(request.roomId())
                .orElseThrow(() -> new NotFoundException("Salle introuvable."));
        long minutes = schedule.durationInMinutes(request.startTime(), request.endTime());
        if (!room.isAvailable()) throw new BadRequestException("Cette salle est indisponible.");
        boolean conflict = reservations.overlapping(room.getId(), request.startTime(), request.endTime())
                .stream().anyMatch(other -> !Objects.equals(other.getId(), booking.getId()));
        if (conflict) throw new BadRequestException("Ce créneau est déjà réservé.");

        booking.setRoom(room);
        booking.setStartTime(request.startTime());
        booking.setEndTime(request.endTime());
        booking.setTotalPrice(BigDecimal.valueOf(room.getPricePerMinutes())
                .multiply(BigDecimal.valueOf(minutes)).doubleValue());
        return response(reservations.save(booking));
    }

    public List<ReservationResponseDTO> getMyReservation(Authentication auth) {
        return reservations.findByUserOrderByStartTimeDesc(getUserOnLine(auth)).stream().map(this::response).toList();
    }

    public List<ReservationResponseDTO> getAllReservation() {
        return reservations.findAllByOrderByStartTimeDesc().stream().map(this::response).toList();
    }

    public List<ReservationResponseDTO> findReservationByRoomAndDate(Long roomId, LocalDate date) {
        if (!rooms.existsById(roomId)) throw new NotFoundException("Salle introuvable.");
        return reservations.overlapping(roomId, date.atStartOfDay(), date.plusDays(1).atStartOfDay())
                .stream().map(this::response).toList();
    }

    public List<ReservationResponseDTO> findReservationByDate(LocalDate date) {
        return reservations.findByStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTime(
                date.atStartOfDay(), date.plusDays(1).atStartOfDay()).stream().map(this::response).toList();
    }

    public ReservationResponseDTO getReservationByReference(String reference) {
        return response(byReference(reference));
    }

    @Transactional
    public void deleteReservationById(Long id) {
        reservations.delete(reservations.findById(id)
                .orElseThrow(() -> new NotFoundException("Réservation introuvable.")));
    }

    private ReservationEntity byReference(String reference) {
        return reservations.findByReferenceIgnoreCase(reference)
                .orElseThrow(() -> new NotFoundException("Réservation introuvable."));
    }

    public Users getUserOnLine(Authentication auth) {
        Users user = users.findByUsername(auth.getName());
        if (user == null) throw new NotFoundException("Utilisateur introuvable.");
        return user;
    }

    private ReservationResponseDTO response(ReservationEntity booking) {
        Users user = booking.getUser();
        return new ReservationResponseDTO(booking.getId(), booking.getReference(), booking.getStartTime(),
                booking.getEndTime(), booking.getStatus(), booking.getTotalPrice(), booking.getRoom().getName(),
                user.getFirstName() + " " + user.getLastName(), booking.getRoom().getImage());
    }
}
