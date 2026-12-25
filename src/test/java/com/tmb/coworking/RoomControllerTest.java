package com.tmb.coworking;

import com.tmb.coworking.configuration.JwtUtils;
import com.tmb.coworking.exceptions.NotFoundException;
import com.tmb.coworking.room.RoomController;
import com.tmb.coworking.room.RoomService;
import com.tmb.coworking.room.dto.RoomResponseDTO;
import com.tmb.coworking.user.CustomUserDetailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(RoomController.class)
public class RoomControllerTest {
    RoomResponseDTO roomResponseDTO;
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

    }
    @MockitoBean
    private RoomService roomService;

    @MockitoBean
    private CustomUserDetailService customUserDetailService;

    @MockitoBean
    private JwtUtils jwtUtils;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnHttpOk() throws Exception {
        when(roomService.getRoomById(22L)).thenReturn(roomResponseDTO);
        mockMvc.perform(get("/api/room/22"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(22))
                .andExpect(jsonPath("$.name").value("Salle Creative"));

        verify(roomService).getRoomById(22L);
    }

    @Test
    void shouldThrowNotFound() throws Exception {
        when(roomService.getRoomById(22L)).thenThrow(new NotFoundException("Salle introuvable"));

        mockMvc.perform(get("/api/room/22"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Salle introuvable"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.time").exists());

    }
}
