package com.tmb.coworking.user;

import com.tmb.coworking.exceptions.NotFoundException;
import com.tmb.coworking.user.dto.UserResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserResponseDTO getUserById(Long id) {
        Users user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Utilisateur non trouvé"));
        return new UserResponseDTO(
                user.getId(),
                user.getFirstName() + " " + user.getLastName(),
                user.getUsername()
        );
    }

    public List<UserResponseDTO> getAllUser() {
        return
                userRepository.findAll().stream()
                        .map(user -> new UserResponseDTO(
                                user.getId(),
                                user.getFirstName().toUpperCase() + " " + user.getLastName(),
                                user.getUsername()
                        )).toList();

    }
}
