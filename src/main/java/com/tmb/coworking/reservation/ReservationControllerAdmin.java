package com.tmb.coworking.reservation;

import com.tmb.coworking.reservation.dto.ReservationResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;


import java.util.List;

@Controller
@RequestMapping("/api/admin/reservation")
@RequiredArgsConstructor
public class ReservationControllerAdmin {
    private final ReservationService reservationService;

    @GetMapping("/{reference}")
    public ResponseEntity<ReservationResponseDTO> getReservationByReference(@PathVariable String reference) {
        return new ResponseEntity<>(reservationService.getReservationByReference(reference), HttpStatus.OK);
    }

    @GetMapping()
    public ResponseEntity<List<ReservationResponseDTO>> getAllReservation() {
        return new ResponseEntity<>(reservationService.getAllReservation(), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteReservationById(@PathVariable Long id) {
        reservationService.deleteReservationById(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
