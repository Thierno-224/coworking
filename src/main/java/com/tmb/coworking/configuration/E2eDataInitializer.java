package com.tmb.coworking.configuration;

import com.tmb.coworking.user.UserRepository;
import com.tmb.coworking.user.Users;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Profile("e2e")
public class E2eDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    @Override
    public void run(String... args) {
        Users user = userRepository.findByUsername("test@gmail.com");
        if (user == null) {
            Users userTest = new Users();

            userTest.setFirstName("Test");
            userTest.setLastName("User");
            userTest.setUsername("test@gmail.com");
            userTest.setPassword(passwordEncoder.encode("usertest"));
            userTest.setRole("USER");

            userRepository.save(userTest);

        }
    }
}
