package com.tmb.coworking.room;

import com.tmb.coworking.room.dto.RoomResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController()
@RequiredArgsConstructor
@RequestMapping("/api/admin/room")
public class RoomController {
    private final RoomService roomService;

    @PostMapping()
    public ResponseEntity<RoomResponseDTO> createRoom(@RequestBody @Valid RoomEntity roomEntity) {
        return new ResponseEntity<>(roomService.createRoom(roomEntity), HttpStatus.CREATED);
    }

    @GetMapping()
    public ResponseEntity<List<RoomResponseDTO>> getAllRoom() {
        return new ResponseEntity<>(roomService.getAllRoom(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getRoomById(@PathVariable Long id) {
        return new ResponseEntity<>(roomService.getRoomById(id), HttpStatus.OK);
    }
    @PutMapping("/{id}")
    public ResponseEntity<?> updatedRoom(@PathVariable Long id, @RequestBody @Valid RoomEntity newRoom) {
        return new ResponseEntity<>(roomService.updateRoom(newRoom, id), HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<List<RoomResponseDTO>> searchRooms(
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice
    ) {
        List<RoomResponseDTO> rooms = roomService.searchRoom(minPrice, maxPrice);

        return ResponseEntity.ok(rooms);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoomById(@PathVariable Long id) {
        roomService.deleteRoomById(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
