package com.tmb.coworking.room;

import com.tmb.coworking.exceptions.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomService {
    private final RoomRepository roomRepository;

    public RoomEntity createRoom(RoomEntity roomEntity) {
        return roomRepository.save(roomEntity);
    }

    public List<RoomEntity> getAllRoom() {
        return roomRepository.findAll();
    }

    public RoomEntity getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(()-> new NotFoundException("Aucune salle trouvée"));
    }

    public RoomEntity updateRoom(RoomEntity newRoom, Long id) {
        RoomEntity updated = getRoomById(id);
        updated.setName(newRoom.getName());
        updated.setDescription(newRoom.getDescription());
        updated.setPricePerHour(newRoom.getPricePerHour());
        updated.setAvailable(newRoom.isAvailable());

        return roomRepository.save(updated);
    }

    public void deleteRoomById(Long id) {
        RoomEntity room = getRoomById(id);
        roomRepository.delete(room);

    }
}
