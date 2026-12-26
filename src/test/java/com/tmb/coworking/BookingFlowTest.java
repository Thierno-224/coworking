package com.tmb.coworking;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tmb.coworking.room.RoomEntity;
import com.tmb.coworking.room.RoomRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@AutoConfigureMockMvc
@Transactional
class BookingFlowTest {
    @Autowired MockMvc api;
    @Autowired ObjectMapper json;
    @Autowired RoomRepository rooms;

    private String register(String email) throws Exception {
        String password = UUID.randomUUID().toString();
        String data = json.writeValueAsString(Map.of("firstName", "Sam", "lastName", "Test",
                "username", email, "password", password));
        api.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(data))
                .andExpect(status().isOk());
        String result = api.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(data))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(result).get("token").asText();
    }

    @Test
    void accountKeepsItsOwnIdentityAfterEmailChange() throws Exception {
        String auth = register("user@example.test");
        api.perform(get("/api/admin/user").header("Authorization", auth)).andExpect(status().isForbidden());
        api.perform(put("/api/user/me").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"firstName":"Sam","lastName":"Test","username":"new@example.test"}
                        """)).andExpect(status().isOk());
        api.perform(get("/api/user/me").header("Authorization", auth))
                .andExpect(jsonPath("$.username").value("new@example.test"))
                .andExpect(jsonPath("$.role").value("ROLE_USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void customerSeesOnlyOwnBookingsAndCanUpdateWithoutSelfConflict() throws Exception {
        String auth = register("client@example.test");
        String second = register("second@example.test");
        RoomEntity room = new RoomEntity();
        room.setName("Atlas");
        room.setDescription("Salle de réunion");
        room.setPricePerMinutes(0.25);
        room.setAvailable(true);
        room.setImage("atlas.jpg");
        Long id = rooms.saveAndFlush(room).getId();
        LocalDate day = LocalDate.now().plusYears(1).withMonth(6).withDayOfMonth(1)
                .with(java.time.temporal.TemporalAdjusters.nextOrSame(java.time.DayOfWeek.MONDAY));
        String data = json.writeValueAsString(Map.of("roomId", id, "startTime", day + "T09:00", "endTime", day + "T10:30"));
        api.perform(get("/api/reservation/me").header("Authorization", auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        String result = api.perform(post("/api/reservation").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content(data))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.totalPrice").value(22.5))
                .andReturn().getResponse().getContentAsString();
        String url = "/api/reservation/" + json.readTree(result).get("reference").asText();
        api.perform(put(url).header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                .content(data.replace("10:30", "11:00"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPrice").value(30));
        api.perform(put(url).header("Authorization", second).contentType(MediaType.APPLICATION_JSON)
                .content(data)).andExpect(status().isNotFound());
        api.perform(post("/api/reservation").header("Authorization", second)
                .contentType(MediaType.APPLICATION_JSON).content(data)).andExpect(status().isBadRequest());
        api.perform(get("/api/reservation/availability/" + id).param("date", day.toString())
                .header("Authorization", second)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].endTime").value(day + "T09:00:00"))
                .andExpect(jsonPath("$[1].startTime").value(day + "T11:00:00"));
        api.perform(get("/api/reservation/me").header("Authorization", second))
                .andExpect(jsonPath("$").isEmpty());
    }
}
