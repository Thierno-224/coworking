package com.tmb.coworking.user;

import com.tmb.coworking.user.dto.UserResponseDTO;
import jakarta.validation.Valid;
import com.tmb.coworking.user.dto.UserUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/user")
public class UserControllerAdmin {
    private final UserService userService;

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Long id) {
        return new ResponseEntity<>(userService.getUserById(id), HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdate newUser) {
        return new ResponseEntity<>(userService.updateUser(id, newUser), HttpStatus.OK);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUserById(@PathVariable Long id) {
        userService.deleteUserById(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/{id}/make-admin")
    public ResponseEntity<UserResponseDTO> makeAdmin(@PathVariable Long id) {
        return new ResponseEntity<>(userService.makeAdmin(id), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getUsers(
            @RequestParam(required = false) String search) {

        return ResponseEntity.ok(userService.searchUsers(search));
    }
}
