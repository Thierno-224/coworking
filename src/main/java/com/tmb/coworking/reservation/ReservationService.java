package com.tmb.coworking.reservation;

import com.tmb.coworking.exceptions.BadRequestException;
import com.tmb.coworking.exceptions.NotFoundException;
import com.tmb.coworking.reservation.dto.ReservationRequestDTO;
import com.tmb.coworking.reservation.dto.ReservationResponseDTO;
import com.tmb.coworking.room.RoomEntity;
import com.tmb.coworking.room.RoomRepository;
import com.tmb.coworking.user.UserRepository;
import com.tmb.coworking.user.Users;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    public ReservationResponseDTO bookRoom(ReservationRequestDTO reservationRequestDTO,
                                           Authentication authentication) {

        RoomEntity room = getRoomOrThrow(reservationRequestDTO.roomId());

        Users user = getUserOnLine(authentication);

        chekReservationStart(reservationRequestDTO.startTime(),reservationRequestDTO.endTime());

        long totalDuration = getTotalDurationInMinutes(reservationRequestDTO.startTime(), reservationRequestDTO.endTime());

        validateDuration(totalDuration);

        checkRoomAvailability(room);

        checkReservationConflict(room, reservationRequestDTO.endTime(),reservationRequestDTO.startTime());

        ReservationEntity reservation = createReservation(room, user,
                reservationRequestDTO);
        return mapToResponse(reservation);
    }

    public ReservationResponseDTO getReservationByReference(String ref) {
        ReservationEntity reservation = getReservationByRef(ref);
        return mapToResponse(reservation);
    }

    public List<ReservationResponseDTO> getMyReservation(Authentication authentication) {
        Users user = getUserOnLine(authentication);
        List<ReservationEntity> res = reservationRepository.findByUser(user);
        if (res.isEmpty())
            throw new NotFoundException("Vous n'avez aucune reservation");
        return res.stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<ReservationResponseDTO> getAllReservation() {
        List<ReservationEntity> allReservation = reservationRepository.findAll();
        if (allReservation.isEmpty())
            throw new NotFoundException("Aucune reservation trouvée");
        return allReservation.stream()
                .map(this::mapToResponse)
                .toList();
    }

    public void deleteReservationById(Long id) {
        ReservationEntity reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Aucune reservation trouvée"));
        reservationRepository.deleteById(reservation.getId());
    }

    public ReservationResponseDTO updateReservationByRef(String ref, ReservationRequestDTO newRes) {
        ReservationEntity reservation = getReservationByRef(ref);
        chekReservationStart(newRes.startTime(), newRes.endTime());
        long totalDuration = getTotalDurationInMinutes(newRes.startTime(), newRes.endTime());
        validateDuration(totalDuration);
        checkReservationConflict(reservation.getRoom(), newRes.startTime(),newRes.endTime());
        reservation.setStartTime(newRes.startTime());
        reservation.setEndTime(newRes.endTime());
        reservation.setTotalPrice(calculateTotalPrice(reservation.getRoom(), newRes.startTime(), newRes.endTime()));
        ReservationEntity update = reservationRepository.save(reservation);
        return mapToResponse(update);
    }

    public ReservationResponseDTO updateMyReservation(Authentication authentication, String reference,
                                                      ReservationRequestDTO newRes) {
        Users user = getUserOnLine(authentication);
        ReservationEntity reservation = reservationRepository.findByUserAndReference(user, reference)
                .orElseThrow(() ->
                        new NotFoundException("Vous n'avez pas de reservation avec la reference: "+reference));

        chekReservationStart(newRes.startTime(), newRes.endTime());
        long totalDuration = getTotalDurationInMinutes(newRes.startTime(), newRes.endTime());
        validateDuration(totalDuration);
        checkReservationConflict(reservation.getRoom(), newRes.startTime(),newRes.endTime());
        reservation.setStartTime(newRes.startTime());
        reservation.setEndTime(newRes.endTime());
        reservation.setTotalPrice(calculateTotalPrice(reservation.getRoom(), newRes.startTime(), newRes.endTime()));
        ReservationEntity update = reservationRepository.save(reservation);
        return mapToResponse(update);
    }

    private Users getUserOnLine(Authentication authentication) {
        return  userRepository.findByUsername(authentication.getName());
    }
    private String generateReference() {
        return "RES-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }
    private ReservationResponseDTO mapToResponse(ReservationEntity res) {
        return new ReservationResponseDTO(
                res.getId(),
                res.getReference(),
                res.getStartTime(),
                res.getEndTime(),
                res.getStatus(),
                res.getTotalPrice(),
                res.getRoom().getName(),
                res.getUser().getFirstName() + " " + res.getUser().getLastName().toUpperCase()
        );
    }
    private RoomEntity getRoomOrThrow(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Aucune salle trouvée"));
    }

    private long getTotalDurationInMinutes(LocalDateTime startTime, LocalDateTime endTime) {
        return Duration.between(startTime, endTime).toMinutes();
    }

    private void validateDuration(long duration) {
        if (duration < 60)
            throw new BadRequestException("La durée minimale est de 1h");
    }

    private void checkRoomAvailability(RoomEntity room) {
        if (!room.isAvailable())
            throw new BadRequestException("Cette salle n'est pas disponible");
    }

    private void checkReservationConflict(RoomEntity room,
                                          LocalDateTime endTime,
                                          LocalDateTime startTime) {
        boolean conflict = reservationRepository.existsByRoomAndStartTimeBeforeAndEndTimeAfter(
                room,
                endTime,
                startTime
        );
        if (conflict)
            throw new BadRequestException("Cette salle est reservée à ce creneau");
    }

    private ReservationEntity createReservation(RoomEntity room,
                                           Users user,
                                           ReservationRequestDTO requestDTO
                                           ) {

        ReservationEntity res = new ReservationEntity();
        res.setReference(generateReference());
        res.setStartTime(requestDTO.startTime());
        res.setEndTime(requestDTO.endTime());
        res.setStatus(ReservationStatus.CONFIRMED);
        res.setTotalPrice(calculateTotalPrice(room, requestDTO.startTime(),requestDTO.endTime()));
        res.setRoom(room);
        res.setUser(user);

        return reservationRepository.save(res);
    }

    private ReservationEntity getReservationByRef(String ref) {
        return reservationRepository.findByReference(ref)
                .orElseThrow(() ->
                        new NotFoundException("Aucune reservation trouvée avec la reference: "+ ref));
    }

    private double calculateTotalPrice(RoomEntity room, LocalDateTime start, LocalDateTime end) {
        long duration = getTotalDurationInMinutes(start, end);
        return room.getPricePerMinutes() * duration;
    }

    private void chekReservationStart(LocalDateTime startTime, LocalDateTime endTime) {
        if (!startTime.isBefore(endTime))
            throw new BadRequestException("La date de debut doit etre avant la date de fin");
    }
}
