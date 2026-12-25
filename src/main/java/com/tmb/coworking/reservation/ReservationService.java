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

import java.time.*;
import java.util.ArrayList;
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

        checkReservationTime(reservationRequestDTO.startTime(),reservationRequestDTO.endTime());

        long totalDuration = getTotalDurationInMinutes(reservationRequestDTO.startTime(),reservationRequestDTO.endTime());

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
        checkReservationTime(newRes.startTime(), newRes.endTime());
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

        checkReservationTime(newRes.startTime(), newRes.endTime());
        long totalDuration = getTotalDurationInMinutes(newRes.startTime(), newRes.endTime());
        validateDuration(totalDuration);
        checkReservationConflict(reservation.getRoom(), newRes.startTime(),newRes.endTime());
        reservation.setStartTime(newRes.startTime());
        reservation.setEndTime(newRes.endTime());
        reservation.setTotalPrice(calculateTotalPrice(reservation.getRoom(), newRes.startTime(), newRes.endTime()));
        ReservationEntity update = reservationRepository.save(reservation);
        return mapToResponse(update);
    }

    public Users getUserOnLine(Authentication authentication) {
        Users user = userRepository.findByUsername(authentication.getName());
        if (user == null)
            throw new NotFoundException("Utilisateur introuvable");
        return user;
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
                res.getUser().getFirstName() + " " + res.getUser().getLastName().toUpperCase(),
                res.getRoom().getImage()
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

    private void checkReservationTime(LocalDateTime startTime, LocalDateTime endTime) {
        LocalTime closingTime = LocalTime.of(20, 0);
        LocalTime openingTime = LocalTime.of(8, 0);
        if (endTime.toLocalTime().isAfter(closingTime))
            throw new BadRequestException("Vous ne pouvez pas reserver apres 20h 00");
        if (startTime.toLocalTime().isBefore(openingTime))
            throw new BadRequestException("Vous ne pouvez pas reserver avant 08h");
        if (!startTime.isBefore(endTime))
            throw new BadRequestException("La date de debut doit etre avant la date de fin");
        if (!startTime.toLocalDate().equals(endTime.toLocalDate()))
            throw new BadRequestException("La réservation doit commencer et se terminer le même jour");
        if (startTime.toLocalDate().getDayOfWeek() == DayOfWeek.SATURDAY ||
                startTime.toLocalDate().getDayOfWeek() == DayOfWeek.SUNDAY)
            throw new BadRequestException("Vous ne pouvez pas reserver les Week-end");
        if (isHoliday(MonthDay.of(startTime.getMonthValue(), startTime.getDayOfMonth())))
            throw new BadRequestException("Vous ne pouvez pas reserver pendant les jours feriés");
    }

    private boolean isHoliday(MonthDay monthDay) {
        List<MonthDay> dates = new ArrayList<>();

        dates.add(MonthDay.of(1, 1));
        dates.add(MonthDay.of(5, 1));
        dates.add(MonthDay.of(5, 8));
        dates.add(MonthDay.of(7, 14));
        dates.add(MonthDay.of(8, 15));
        dates.add(MonthDay.of(11, 1));
        dates.add(MonthDay.of(11, 11));
        dates.add(MonthDay.of(12, 25));

        return dates.contains(monthDay);
    }


    public List<ReservationResponseDTO> findReservationByRoomAndDate(Long roomId, LocalDate date) {
        RoomEntity room = getRoomOrThrow(roomId);
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

        List<ReservationEntity> res = reservationRepository.findByStartTimeBetweenAndRoomOrderByStartTimeAsc(
                startOfDay,
                endOfDay,
                room);
        if (res.isEmpty())
            throw new NotFoundException("Aucune reservation trouvée pour cette salle à la date du "+ date);
        return res.stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<ReservationResponseDTO> findReservationByDate(LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

        List<ReservationEntity> res = reservationRepository.findByStartTimeBetweenOrderByStartTimeAsc(
                startOfDay,
                endOfDay
        );
        if (res.isEmpty())
            throw new NotFoundException("Aucune reservation trouvée à la date du "+ date);
        return res.stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<AvailableSlotDTO> getAvailableSlots(Long roomId, LocalDate date){
        RoomEntity room = getRoomOrThrow(roomId);
        LocalDateTime startTime = date.atStartOfDay();
        LocalDateTime endTime = date.plusDays(1).atStartOfDay();

        List<ReservationEntity> reservationOfDay = reservationRepository
                .findByStartTimeBetweenAndRoomOrderByStartTimeAsc(startTime, endTime, room);

        LocalDateTime cursor = date.atTime(8, 0);
        LocalDateTime closingTime = date.atTime(20, 0);

        List<AvailableSlotDTO> slots = new ArrayList<>();

        for (ReservationEntity res :  reservationOfDay) {
            if (cursor.isBefore(res.getStartTime()) && getTotalDurationInMinutes(cursor, res.getStartTime() ) >= 60) {
                slots.add(new AvailableSlotDTO(cursor, res.getStartTime()));
            }
            cursor = res.getEndTime();
        }
        if (cursor.isBefore(closingTime) && getTotalDurationInMinutes(cursor, closingTime ) >= 60) {
            slots.add(new AvailableSlotDTO(cursor, closingTime));
        }
        return slots;
    }
}
