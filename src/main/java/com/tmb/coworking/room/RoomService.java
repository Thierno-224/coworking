package com.tmb.coworking.room;

import com.tmb.coworking.exceptions.NotFoundException;
import com.tmb.coworking.room.dto.CreateRoomRequest;
import com.tmb.coworking.room.dto.RoomResponseDTO;
import com.tmb.coworking.room.dto.UpdateRoomRequest;
import com.tmb.coworking.room.specification.RoomSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final ImageStorageService imageStorageService;

    public RoomResponseDTO createRoom(
            CreateRoomRequest createRoomRequest,
            MultipartFile image
    ) {
        String imagePath = imageStorageService.saveImage(image);

        RoomEntity room = new RoomEntity();

        room.setName(createRoomRequest.name());
        room.setDescription(createRoomRequest.description());
        room.setPricePerMinutes(createRoomRequest.pricePerMinutes());
        room.setAvailable(createRoomRequest.available());
        room.setImage(imagePath);

        RoomEntity savedRoom = roomRepository.save(room);

        return mapRoomToResponse(savedRoom);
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

    public RoomResponseDTO updateRoom(
            Long id,
            UpdateRoomRequest updateRoomRequest,
            MultipartFile image
    ) {
        RoomEntity updated = findRoomEntityById(id);

        updated.setName(updateRoomRequest.name());
        updated.setDescription(updateRoomRequest.description());
        updated.setPricePerMinutes(updateRoomRequest.pricePerMinutes());
        updated.setAvailable(updateRoomRequest.available());

        if (image != null && !image.isEmpty()) {
            String imagePath = imageStorageService.saveImage(image);
            updated.setImage(imagePath);
        }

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
        return new RoomResponseDTO(
                room.getId(),
                room.getName(),
                room.getDescription(),
                room.getPricePerMinutes() * 60,
                room.isAvailable(),
                room.getImage()
        );
    }
}