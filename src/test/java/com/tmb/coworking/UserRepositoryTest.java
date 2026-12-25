package com.tmb.coworking;


import com.tmb.coworking.room.RoomEntity;
import com.tmb.coworking.user.UserRepository;
import com.tmb.coworking.user.Users;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;


@DataJpaTest
public class UserRepositoryTest {
    Users user;
    RoomEntity room;

    @BeforeEach
    void setUp() {
        user = new Users();
        user.setFirstName("Thierno");
        user.setLastName("Bah");
        user.setUsername("thierno@test.com");
        user.setPassword("password123");
        user.setRole("USER");

        room = new RoomEntity();
        room.setName("Salle A");
        room.setDescription("Une belle salle");
        room.setImage("Image");
        room.setPricePerMinutes(1.0);
        room.setAvailable(true);
    }

    @Autowired
    UserRepository userRepository;

    @Test
    void shouldSaveAndFindByUsername() {

        userRepository.save(user);

        Users result = userRepository.findByUsername("thierno@test.com");

        assertNotNull(result);
        assertEquals("Thierno", result.getFirstName());
        assertEquals("USER", result.getRole());
    }

    @Test
    void shouldRejectWhenUsernameIsNotUnique() {

        userRepository.saveAndFlush(user);

        Users user2 = new Users();
        user2.setFirstName("Thierno");
        user2.setLastName("Bah");
        user2.setUsername("thierno@test.com");
        user2.setPassword("password123");
        user2.setRole("USER");

        assertThrows(DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(user2));
    }

    @Test
    void shouldReturnEmptyWhenUsernameDoesNotExist() {
        Users userNotFound = userRepository.findByUsername("absent@gmail.com");
        assertNull(userNotFound);
    }

}
