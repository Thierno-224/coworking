package com.tmb.coworking;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tmb.coworking.room.ImageStorageService;
import com.tmb.coworking.room.RoomEntity;
import com.tmb.coworking.room.RoomRepository;
import com.tmb.coworking.room.dto.RoomResponseDTO;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@AutoConfigureMockMvc
@Transactional
public class RoomIntegrationTest {

    RoomEntity room;

    @BeforeEach
    void setUp() {
        room = new RoomEntity();
        room.setName("Salle B");
        room.setDescription("Une belle salle");
        room.setAvailable(true);
        room.setPricePerMinutes(0.6);
        room.setImage("/uploads/rooms/test.jpg");
    }

    @Autowired
    RoomRepository roomRepository;

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    private ImageStorageService imageStorageService;

    @Test
    void shouldSaveAbdReturnRoom() throws Exception {
        RoomEntity savedRoom = roomRepository.saveAndFlush(room);


        mockMvc.perform(get("/api/room/"+ savedRoom.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Salle B"));
    }
    @WithMockUser(username = "test@gmail.com", roles = "USER")
    @Test
    void shouldReturnForbiddenWhenUserTriesToDeleteRoom() throws Exception {
        mockMvc.perform(delete("/api/room/{id}", 5L))
                .andExpect(status().isForbidden());
    }

    @WithMockUser(username = "admin@gmail.com", roles = "ADMIN")
    @Test
    void shouldDeleteWhenUserIsAdmin() throws Exception {
        RoomEntity saved = roomRepository.saveAndFlush(room);

        mockMvc.perform(delete("/api/room/" + saved.getId()))
                .andExpect(status().isOk());

        Optional<RoomEntity> findRoom = roomRepository.findById(saved.getId());

        assertTrue(findRoom.isEmpty());

    }

    @Test
    void shouldThrowsWhenUserIsNotAuthentificate() throws Exception {
        mockMvc.perform(delete("/api/room/{id}", 5L))
                .andExpect(status().isUnauthorized());
    }

    @WithMockUser(username = "admin@gmail.com", roles = "ADMIN")
    @Test
    void shouldCreateRoom() throws Exception {
        when(imageStorageService.saveImage(any(MultipartFile.class)))
                .thenReturn(("/uploads/rooms/salle.jpg"));

        MockMultipartFile roomPart = new MockMultipartFile(
                "room",
                "",
                "application/json",
                objectMapper.writeValueAsBytes(room)
        );

        MockMultipartFile image = new MockMultipartFile(
                "image",
                "salle.jpg",
                "image/jpeg",
                "fake image".getBytes()
        );

        MvcResult result = mockMvc.perform(multipart("/api/room").file(roomPart).file(image))
                .andExpect(status().isCreated()).andReturn();

        String json = result.getResponse().getContentAsString();

        RoomResponseDTO response =
                objectMapper.readValue(json, RoomResponseDTO.class);

        Optional<RoomEntity> roomResponseDTO = roomRepository.findById(response.id());
        assertTrue(roomResponseDTO.isPresent());
        assertEquals("Salle B", roomResponseDTO.get().getName());
    }


}
