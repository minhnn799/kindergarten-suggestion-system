package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.UserDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.UserUpdateRequest;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.*;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.RoleRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.UserRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.UserRoleRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.UserStatusRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.UserRoleService;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.UserService;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.ultility.PasswordUtility;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.validator.UserValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final UserRoleService userRoleService;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final UserStatusRepository userStatusRepository;

    @Override
    public List<User> findAdmins() {
        var userRoles = userRoleRepository.findUserRolesByRole_Id(3);
        var admins = new ArrayList<User>();

        for (var userRole : userRoles) {
            admins.add(userRole.getUser());
        }

        return admins;
    }


    @Override
    public void addUser(User user) {
        user.setCreatedAt(LocalDateTime.now());
        if (user.getPasswordHash() != null && !user.getPasswordHash().isEmpty()) {
            if (!user.getPasswordHash().startsWith("$2a$")) {
                user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
            }
        }
        userRepository.save(user);
    }

    @Override
    public User findUserByEmail(String email) {
        return userRepository.findUserByEmail(email);
    }


    @Override
    public User findUserByPhoneNumber(String phone) {
        return userRepository.findUserByPhoneNumber(phone);
    }

    @Override
    public Page<User> findUsersByFullName(String fullName, Pageable pageable) {
        return userRepository.findUsersByFullNameContainingIgnoreCase(fullName, pageable);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public void updatePassword(String email, String password) {
        var user = userRepository.findUserByEmail(email);
        String newHashedPassword = PasswordUtility.hashPassword(password);
        user.setPasswordHash(newHashedPassword);
        userRepository.save(user);
    }

    @Override
    public UserDTO getUserById(Integer userId) {
        var user = userRepository.findById(userId).orElse(null);
        var roles = userRoleRepository.findUserRoleByUser_Id(userId);
        return new UserDTO(user, roles);
    }

    // Get user entity by ID
    @Override
    public User getUser(Integer userId) {
        return userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    @Transactional
    public void updateUser(Integer userId, UserUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // Validate email and phone number
        if (request.getEmail() != null && !UserValidator.isValidEmail(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid email format");
        }

        // Handle role updates
        if (request.getRoleIds() != null && !request.getRoleIds().isEmpty()) {
            // Clear old roles
            userRoleRepository.deleteByUser(user);

            // Fetch new roles based on the roleIds submitted from the form
            List<Role> roles = roleRepository.findByIdIn(request.getRoleIds());

            // Add new roles to the user
            List<UserRole> userRoles = new ArrayList<>();
            for (Role role : roles) {
                UserRole userRole = new UserRole();

                // Set embedded ID manually
                UserRoleId userRoleId = new UserRoleId(user.getId(), role.getId());
                userRole.setId(userRoleId);

                userRole.setUser(user);
                userRole.setRole(role);

                userRoles.add(userRole);
            }

            userRoleService.saveAllUserRoles(userRoles);
        }


        if (request.getStatusId() != null) {
            UserStatus newStatus = userStatusRepository.findById(request.getStatusId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Status not found"));
            user.setStatus(newStatus);  // Set the new status
        }


        // Update other fields (roles, fullName, etc.)
        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getEmail() != null) user.setEmail(request.getEmail());
        if (request.getPhoneNumber() != null) user.setPhoneNumber(request.getPhoneNumber());
        if (request.getAddress() != null) user.setAddress(request.getAddress());
        if (request.getDob() != null) user.setDob(request.getDob());

        // Save and return updated user
        userRepository.save(user);
        new UserDTO(user);
    }

    @Override
    public User findUserById(Integer id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public boolean existsByPhoneNumber(String phoneNumber) {
        return userRepository.existsByPhoneNumber(phoneNumber);
    }

    @Override
    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Override
    public User findById(Integer id) {
        return userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findUserByEmail(email);
    }

    @Transactional
    public void updateUserProfile(User user) {
        userRepository.save(user);
        System.out.println("User saved successfully!");
    }


}
