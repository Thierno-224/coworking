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
        Users user = findUserById(id);
        return mapUserToResponse(user);
    }
    public List<UserResponseDTO> getAllUser() {
        return
                userRepository.findAll().stream()
                        .map(this::mapUserToResponse).toList();

    }

    public UserResponseDTO updateUser(Long id, Users newUser) {
        Users user = findUserById(id);
        user.setUsername(newUser.getUsername());
        user.setFirstName(newUser.getFirstName());
        user.setLastName(newUser.getLastName());

        Users saveUser = userRepository.save(user);

        return mapUserToResponse(saveUser);
    }


    public void deleteUserById(Long id) {
        Users delete = findUserById(id);
        userRepository.delete(delete);
    }
    private Users findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Aucun utilisateur trouvé"));
    }
    private UserResponseDTO mapUserToResponse(Users user) {
        return new UserResponseDTO(
                user.getId(),
                user.getFirstName().toUpperCase() + " " + user.getLastName(),
                user.getUsername()
        );
    }


}
