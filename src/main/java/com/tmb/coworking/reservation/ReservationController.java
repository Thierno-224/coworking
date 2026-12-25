package com.tmb.coworking.reservation;


import com.tmb.coworking.reservation.dto.AvailableSlotDTO;
import com.tmb.coworking.reservation.dto.ReservationRequestDTO;
import com.tmb.coworking.reservation.dto.ReservationResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reservation")
public class ReservationController {
    private final ReservationService reservationService;

    @PostMapping()
    public ResponseEntity<ReservationResponseDTO> bookRoom(@RequestBody @Valid
                                                               ReservationRequestDTO reservationRequestDTO,
                                                               Authentication authentication) {
        return new ResponseEntity<>(reservationService.bookRoom(reservationRequestDTO, authentication),
                HttpStatus.CREATED);
    }

    @GetMapping("/me")
    public ResponseEntity<List<ReservationResponseDTO>> getMyReservation(Authentication authentication) {
        return new ResponseEntity<>(reservationService.getMyReservation(authentication ),
                HttpStatus.OK);
    }

    @PutMapping("/{reference}")
    public ResponseEntity<ReservationResponseDTO> updateMyReservation(@PathVariable String reference,
                                                                      Authentication authentication,
                                                                      @RequestBody @Valid ReservationRequestDTO newRes) {
        return new ResponseEntity<>(reservationService.updateMyReservation(authentication, reference, newRes),
                HttpStatus.OK);
    }

    @GetMapping("/availability/{roomId}")
    public ResponseEntity<List<AvailableSlotDTO>> getAvailableSlots(
            @PathVariable Long roomId,
            @RequestParam LocalDate date
    ) {
        return ResponseEntity.ok(
                reservationService.getAvailableSlots(roomId, date)
        );
    }



}
