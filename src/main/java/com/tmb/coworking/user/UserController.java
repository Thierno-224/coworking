package com.tmb.coworking.user;

import com.tmb.coworking.user.dto.UserResponseDTO;
import jakarta.validation.Valid;
import com.tmb.coworking.user.dto.UserUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user/me")
public class UserController {
    private final UserService userService;

    @GetMapping()
    public ResponseEntity<UserResponseDTO> getMyProfile(Authentication authentication) {
        return ResponseEntity.ok(userService.getMyProfile(authentication.getName()));
    }

    @PutMapping()
    public ResponseEntity<UserResponseDTO> updateMyProfile(Authentication authentication,
                                                           @Valid @RequestBody UserUpdate user
                                                           ) {
        return ResponseEntity.ok(userService.updateMyProfile(authentication.getName(), user));
    }
}
