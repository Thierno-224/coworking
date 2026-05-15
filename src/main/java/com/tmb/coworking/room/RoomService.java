package com.tmb.coworking.room;

import com.tmb.coworking.exceptions.NotFoundException;
import com.tmb.coworking.room.dto.RoomResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomService {
    private final RoomRepository roomRepository;

    public RoomResponseDTO createRoom(RoomEntity roomEntity) {
        RoomEntity roomCreate = roomRepository.save(roomEntity);
        return mapRoomToResponse(roomCreate);
    }

    public List<RoomResponseDTO> getAllRoom() {
        return roomRepository.findAll().stream()
                .map(this::mapRoomToResponse)
                .toList();
    }

    public RoomResponseDTO getRoomById(Long id) {
         RoomEntity room = findRoomEntityById(id);
        return mapRoomToResponse(room);
    }

    public RoomResponseDTO updateRoom(RoomEntity newRoom, Long id) {
        RoomEntity updated = findRoomEntityById(id);
        updated.setName(newRoom.getName());
        updated.setDescription(newRoom.getDescription());
        updated.setPricePerMinutes(newRoom.getPricePerMinutes());
        updated.setAvailable(newRoom.isAvailable());
        RoomEntity saveRoom = roomRepository.save(updated);

        return mapRoomToResponse(saveRoom);
    }

    public void deleteRoomById(Long id) {
        RoomEntity delete = findRoomEntityById(id);
        roomRepository.delete(delete);
    }


    private RoomEntity findRoomEntityById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Salle introuvable"));
    }
    private RoomResponseDTO mapRoomToResponse(RoomEntity room) {
        return new
                RoomResponseDTO(
                room.getId(),
                room.getName(),
                room.getDescription(),
                room.getPricePerMinutes() * 60,
                room.isAvailable(),
                room.getImage()
        );
    }
}
