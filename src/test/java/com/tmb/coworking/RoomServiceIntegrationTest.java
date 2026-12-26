package com.tmb.coworking;

import com.tmb.coworking.exceptions.NotFoundException;
import com.tmb.coworking.room.ImageStorageService;
import com.tmb.coworking.room.RoomEntity;
import com.tmb.coworking.room.RoomRepository;
import com.tmb.coworking.room.RoomService;
import com.tmb.coworking.room.dto.CreateRoomRequest;
import com.tmb.coworking.room.dto.RoomResponseDTO;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@Transactional
public class RoomServiceIntegrationTest {
     RoomResponseDTO roomResponseDTO;
     RoomEntity room;

    @BeforeEach
    void setUp() {
        roomResponseDTO = new RoomResponseDTO(
                22L,
                "Salle Creative",
                "Salle pour brainstorming et travail créatif",
                12.0,
                true,
                "/uploads/rooms/image.png"
        );

        room = new RoomEntity();
        room.setName("Salle A");
        room.setDescription("Une belle salle");
        room.setAvailable(true);
        room.setPricePerMinutes(0.6);
        room.setImage("image.png");
    }

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private RoomService roomService;

    @MockitoBean
    private ImageStorageService imageStorageService;

    @Test
    void shouldSaveAndReturnRoom() {

        RoomEntity savedRoom = roomRepository.saveAndFlush(room);
        RoomResponseDTO result = roomService.getRoomById(savedRoom.getId());

        assertNotNull(result);
        assertEquals("Salle A", result.name());
        assertEquals(36.0, result.pricePerHour());
    }

    @Test
    void shouldThrowsExceptionWhenRoomIsNotFound() {

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> roomService.getRoomById(999L));

        assertEquals("Salle introuvable", exception.getMessage());

    }

    @Test
    void shouldVerifyRoom() {

        CreateRoomRequest createRoomRequest = new CreateRoomRequest(
                "Salle B",
                "Une salle magnifique",
                0.5,
                true
        );

        MockMultipartFile image = new MockMultipartFile(
                "image",
                "salle.jpg",
                "image/jpeg",
                "fake image content".getBytes()
        );

        when(imageStorageService.saveImage(image))
                .thenReturn("/uploads/rooms/salle.jpg");

        RoomResponseDTO savedRoom = roomService.createRoom(createRoomRequest, image);
        Optional<RoomEntity> roomInDatabase = roomRepository.findById(savedRoom.id());

        assertTrue(roomInDatabase.isPresent());
        assertEquals("Salle B", roomInDatabase.get().getName());
        assertEquals("/uploads/rooms/salle.jpg", roomInDatabase.get().getImage());

    }

    @Test
    void shouldSaveAndDeleteRoom() {
        RoomEntity savedRoom = roomRepository.saveAndFlush(room);

        roomService.deleteRoomById(savedRoom.getId());

        Optional<RoomEntity> roomInDataBase = roomRepository.findById(savedRoom.getId());

        assertTrue(roomInDataBase.isEmpty());
    }

}
