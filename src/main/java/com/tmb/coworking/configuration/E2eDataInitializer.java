package com.tmb.coworking.configuration;

import com.tmb.coworking.user.UserRepository;
import com.tmb.coworking.user.Users;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.SQLException;

@Component
@Profile("e2e")
public class E2eDataInitializer implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String password;
    private final DataSource database;

    public E2eDataInitializer(UserRepository users, PasswordEncoder encoder, DataSource database,
                              @Value("${E2E_ADMIN_PASSWORD}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.password = password;
        this.database = database;
    }

    @Override
    public void run(String... args) throws SQLException {
        try (var connection = database.getConnection()) {
            String name = connection.getCatalog();
            if (name == null || !name.endsWith("_e2e")) {
                throw new IllegalStateException("Le profil e2e nécessite une base dédiée avec le suffixe _e2e.");
            }
        }
        if (password.isBlank() || password.length() < 12) {
            throw new IllegalStateException("E2E_ADMIN_PASSWORD doit contenir au moins 12 caractères.");
        }
        String email = "admin-e2e@example.test";
        if (users.findByUsername(email) != null) return;
        Users admin = new Users();
        admin.setFirstName("Admin");
        admin.setLastName("Démo");
        admin.setUsername(email);
        admin.setPassword(encoder.encode(password));
        admin.setRole("ROLE_ADMIN");
        users.save(admin);
    }
}
