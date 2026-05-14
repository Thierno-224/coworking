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
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;


    public ReservationResponseDTO bookRoom(ReservationRequestDTO reservationRequestDTO,
                                           Authentication authentication) {
        RoomEntity room = roomRepository.findById(reservationRequestDTO.roomId())
                .orElseThrow(() -> new NotFoundException("Aucune salle trouvée"));

        long totalDuration =
                Duration.between(reservationRequestDTO.startTime(),
                                reservationRequestDTO.endTime()
                        ).toMinutes();

        if(totalDuration < 60) {
            throw new BadRequestException("La durée minimale est de 1h");
        }

        boolean conflict = reservationRepository.existsByRoomAndStartTimeBeforeAndEndTimeAfter(
                room,
                reservationRequestDTO.endTime(),
                reservationRequestDTO.startTime()
        );
        if (conflict)
            throw new BadRequestException("Cette salle est reservée à ce creneau");


        ReservationEntity res = new ReservationEntity();

        res.setReference(generateReference());
        res.setStartTime(reservationRequestDTO.startTime());
        res.setEndTime(reservationRequestDTO.endTime());
        res.setStatus(ReservationStatus.CONFIRMED);
        res.setTotalPrice(120);
        res.setRoom(room);
        res.setUser(getUserOnLine(authentication));

        ReservationEntity saved = reservationRepository.save(res);
        return mapToResponse(saved);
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
                res.getReference(),
                res.getStartTime(),
                res.getEndTime(),
                res.getStatus(),
                res.getTotalPrice(),
                res.getRoom().getName(),
                res.getUser().getFirstName().toUpperCase() + " " + res.getUser().getLastName()
        );
    }
}
