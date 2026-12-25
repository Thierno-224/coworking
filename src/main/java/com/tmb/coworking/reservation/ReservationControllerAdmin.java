package com.tmb.coworking.reservation;

import com.tmb.coworking.reservation.dto.ReservationRequestDTO;
import com.tmb.coworking.reservation.dto.ReservationResponseDTO;
import com.tmb.coworking.room.RoomEntity;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/api/admin/reservation")
@RequiredArgsConstructor
public class ReservationControllerAdmin {
    private final ReservationService reservationService;

    @GetMapping("reference/{ref}")
    public ResponseEntity<ReservationResponseDTO> getReservationByReference(@PathVariable String ref) {
        return new ResponseEntity<>(reservationService.getReservationByReference(ref), HttpStatus.OK);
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

    @PutMapping("/reference/{ref}")
    public ResponseEntity<ReservationResponseDTO> updateReservation(@PathVariable String ref, @Valid
                                                                    @RequestBody ReservationRequestDTO newRes) {
        return new ResponseEntity<>(reservationService.updateReservationByRef(ref, newRes), HttpStatus.OK);
    }

    @GetMapping("/room/{roomId}")
    public ResponseEntity<List<ReservationResponseDTO>> findReservationByRoomAndDate(
            @PathVariable Long roomId,
            @RequestParam LocalDate date
    ) {
        return ResponseEntity.ok(
                reservationService.findReservationByRoomAndDate(roomId, date)
        );
    }

    @GetMapping("/by-date")
    public ResponseEntity<List<ReservationResponseDTO>> findReservationByDate(
            @RequestParam LocalDate date
    ) {
        return ResponseEntity.ok(reservationService.findReservationByDate(date));
    }
}
