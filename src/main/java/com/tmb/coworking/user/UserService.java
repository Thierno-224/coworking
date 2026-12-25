package com.tmb.coworking.user;

import com.tmb.coworking.exceptions.NotFoundException;
import com.tmb.coworking.user.dto.UserResponseDTO;
import com.tmb.coworking.user.dto.UserUpdate;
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

    public UserResponseDTO updateUser(Long id, UserUpdate newUser) {
        Users user = findUserById(id);
        user.setUsername(newUser.username());
        user.setFirstName(newUser.firstName().trim());
        user.setLastName(newUser.lastName().trim());

        Users saveUser = userRepository.save(user);

        return mapUserToResponse(saveUser);
    }

    public void deleteUserById(Long id) {
        Users delete = findUserById(id);
        userRepository.delete(delete);
    }

    public UserResponseDTO getMyProfile(String username) {

        Users user = userRepository.findByUsername(username);

        return getUserById(user.getId());
    }

    public UserResponseDTO updateMyProfile(String name, UserUpdate newUser) {
        Users user = userRepository.findByUsername(name);
        return updateUser(user.getId(), newUser);
    }

    private Users findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Aucun utilisateur trouvé"));
    }
    private UserResponseDTO mapUserToResponse(Users user) {
        return new UserResponseDTO(
                user.getId(),
                user.getFirstName(),
                user.getLastName().toUpperCase(),
                user.getUsername(),
                user.getRole()
        );
    }

    public UserResponseDTO makeAdmin(Long id) {
        Users user = findUserById(id);
        user.setRole("ROLE_ADMIN");

        Users saveUser = userRepository.save(user);
        return mapUserToResponse(saveUser);
    }

    public List<UserResponseDTO> searchUsers(String search) {

        List<Users> users;

        if (search == null || search.isBlank()) {
            users = userRepository.findAll();
        } else {
            users =
                    userRepository
                            .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrUsernameContainingIgnoreCase(
                                    search,
                                    search,
                                    search
                            );
        }
        return users.stream()
                .map(this::mapUserToResponse)
                .toList();
    }
}
