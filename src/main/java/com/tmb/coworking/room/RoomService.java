package com.tmb.coworking.room;

import com.tmb.coworking.exceptions.NotFoundException;
import com.tmb.coworking.room.dto.RoomResponseDTO;
import com.tmb.coworking.room.specification.RoomSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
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

    public List<RoomResponseDTO> searchRoom(Double minPrice, Double maxPrice) {

        Specification<RoomEntity> spec = Specification.allOf();

        if (minPrice != null) {
            spec = spec.and(RoomSpecification.hasMinPrice(minPrice));
        }

        if (maxPrice != null) {
            spec = spec.and(RoomSpecification.hasMaxPrice(maxPrice));
        }

        List<RoomEntity> rooms = roomRepository.findAll(spec);
        return rooms.stream()
                .map(this::mapRoomToResponse)
                .toList();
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
