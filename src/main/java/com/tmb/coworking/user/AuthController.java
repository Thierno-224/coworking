package com.tmb.coworking.user;

import com.tmb.coworking.configuration.JwtUtils;
import com.tmb.coworking.user.CustomUserDetailService.Account;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;

    public record Registration(@NotBlank @Size(max = 100) String firstName,
                               @NotBlank @Size(max = 100) String lastName,
                               @NotBlank @Email @Size(max = 254) String username,
                               @NotBlank @Size(min = 8, max = 72) String password) {}

    public record Login(@NotBlank @Email String username, @NotBlank String password) {}

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody @Valid Registration request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            return ResponseEntity.badRequest().body("Le mot de passe dépasse 72 octets.");
        }
        if (users.findByUsername(request.username()) != null) {
            return ResponseEntity.badRequest().body("Cette adresse e-mail est déjà utilisée.");
        }
        Users user = new Users();
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole("ROLE_USER");
        users.save(user);
        return ResponseEntity.ok("Votre compte a été créé.");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid Login request) {
        try {
            var auth = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
            return ResponseEntity.ok(Map.of("token", jwtUtils.generateToken((Account) auth.getPrincipal()), "type", "Bearer"));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(401).body("Identifiants incorrects.");
        }
    }
}
