package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.UserDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/user")
public class UserProfileController {

    private final UserRepository userRepository;

    public UserProfileController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getUserProfile(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            // Return a 401 Unauthorized if the user is not authenticated
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Người dùng chưa đăng nhập");
        }

        // Lấy email từ session (authentication)
        String email = authentication.getName();

        // Try to fetch the user from the database
        Optional<User> user = userRepository.findByEmail(email);

        if (user.isPresent()) {
            // Optionally, map User entity to a DTO to control what data is sent to the client
            UserDTO userDTO = new UserDTO(user.get());
            return ResponseEntity.ok(userDTO); // Return the DTO instead of the full User object
        } else {
            // Return 404 Not Found if user is not found
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }
    }
}

