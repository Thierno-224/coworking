package com.tmb.coworking.reservation;


import com.tmb.coworking.reservation.dto.ReservationRequestDTO;
import com.tmb.coworking.reservation.dto.ReservationResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reservation")
public class ReservationController {
    private final ReservationService reservationService;

    @PostMapping()
    public ResponseEntity<ReservationResponseDTO> bookRoom(@RequestBody ReservationRequestDTO reservationRequestDTO,
                                                           Authentication authentication) {
        return new ResponseEntity<>(reservationService.bookRoom(reservationRequestDTO, authentication), HttpStatus.OK);
    }

}
