package com.tmb.coworking.room;

import com.tmb.coworking.room.dto.CreateRoomRequest;
import com.tmb.coworking.room.dto.RoomResponseDTO;
import com.tmb.coworking.room.dto.UpdateRoomRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController()
@RequiredArgsConstructor
@RequestMapping("/api/room")
public class RoomController {

    private final RoomService roomService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RoomResponseDTO> createRoom(
            @RequestPart("room") @Valid CreateRoomRequest createRoomRequest,
            @RequestPart("image") MultipartFile image
    ) {
        return new ResponseEntity<>(
                roomService.createRoom(createRoomRequest, image),
                HttpStatus.CREATED
        );
    }

    @GetMapping()
    public ResponseEntity<List<RoomResponseDTO>> getAllRoom() {
        return new ResponseEntity<>(roomService.getAllRoom(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getRoomById(@PathVariable Long id) {
        return new ResponseEntity<>(roomService.getRoomById(id), HttpStatus.OK);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RoomResponseDTO> updateRoom(
            @PathVariable Long id,
            @RequestPart("room") @Valid UpdateRoomRequest updateRoomRequest,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) {
        return ResponseEntity.ok(
                roomService.updateRoom(id, updateRoomRequest, image)
        );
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