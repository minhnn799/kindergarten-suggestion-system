package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.UserDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.UserUpdateRequest;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Role;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.UserRole;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.UserRoleId;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.*;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.ultility.PasswordUtility;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.validator.UserValidator;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/user")
public class UserController {
    private final UserService userService;
    private final RoleService roleService;
    private final UserRoleService userRoleService;
    private final EmailService emailService;
    private final UserStatusService userStatusService;
//    private final UserValidator userValidator;

    @GetMapping("/add")
    public String showCreateUserForm(Model model) {
        var roles = roleService.findAll();
        model.addAttribute("user", new User());
        model.addAttribute("roles", roles);
        return "admin/user/add-user";
    }

    @PostMapping("/add")
    public String saveUser(@ModelAttribute User user,
                           @RequestParam Integer statusId,
                           @RequestParam(required = false) List<Integer> roleIds,
                           BindingResult result,
                           RedirectAttributes redirectAttributes,
                           Model model) throws MessagingException {

        // Set user status
        var userStatus = userStatusService.findById(statusId);
        user.setStatus(userStatus);

        // Generate and set password
        String password = PasswordUtility.generatePassword();
        String hashedPassword = PasswordUtility.hashPassword(password);
        user.setPasswordHash(hashedPassword);

        // Perform validations and handle errors
        if (userService.findUserByEmail(user.getEmail()) != null) {
            result.rejectValue("email", "email.exists", "Email already exists.");
        }
        if (userService.findUserByPhoneNumber(user.getPhoneNumber()) != null || user.getPhoneNumber().isBlank() || user.getPhoneNumber().length() != 10) {
            result.rejectValue("phoneNumber", "phone.exists", "Phone number already exists.");
        }
        if (roleIds == null || roleIds.isEmpty()) {
            result.rejectValue("roles", "roles.required", "At least one role must be selected.");
        }
        if (user.getDob().isAfter(LocalDate.now())) {
            result.rejectValue("dob", "dob.invalid", "Date of birth must be before today");
        }

        if (result.hasErrors()) {
            var roles = roleService.findAll();
            model.addAttribute("statusId", statusId);
            model.addAttribute("rolesIds", roleIds);
            model.addAttribute("user", user);
            model.addAttribute("roles", roles);
            return "admin/user/add-user"; // Stay on the create user form
        }

        userService.addUser(user);

        assert roleIds != null;
        List<UserRole> userRoles = roleIds.stream()
                .map(roleId -> new UserRole(new UserRoleId(user.getId(), roleId), user, roleService.getRoleById(roleId)))
                .collect(Collectors.toList());
        userRoleService.saveAllUserRoles(userRoles);

        List<String> roleNames = roleIds.stream()
                .map(roleService::getRoleById)
                .map(Role::getRoleName)
                .toList();

        String subject = "You have been granted an account on Kindergarten Suggestion System";

        String text = "Your role is " + String.join(", ", roleNames) + ".\nYour password is " + password;

        if (roleNames.size() > 1) {
            text = "Your roles are " + String.join(", ", roleNames) + ".\nYour password is " + password;
        }

        emailService.sendEmail(user.getEmail(), subject, text);
        redirectAttributes.addFlashAttribute("userAdded", true);
        return "redirect:list"; // Redirect to the user list page
    }

    @GetMapping({"/", "/list"})
    public String user(Model model,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size) {
//        var users = userService.listUsers();
        var users = userService.findAll(PageRequest.of(page, size));

        var userDTOs = users.map(user -> {
            var roles = userRoleService.getUserRoleById(user.getId());
            return new UserDTO(user, roles);
        });

        model.addAttribute("userDTOs", userDTOs);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("totalPages", users.getTotalPages());

        var pages = getPaginationRange(page, users.getTotalPages());
        model.addAttribute("pages", pages);

        return "admin/user/user-list";
    }

    @PostMapping("/list")
    public String search(Model model,
                         @RequestParam(required = false) String fullName,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size,
                         RedirectAttributes redirectAttributes
    ) {
        if (fullName == null || fullName.isBlank()) {
            redirectAttributes.addAttribute("page", page);
            redirectAttributes.addAttribute("size", size);
            return "redirect:list";
        }
//        var users = userService.findUsersByFullName(fullName);
        var users = userService.findUsersByFullName(fullName, PageRequest.of(page, size));

        var userDTOs = users.map(user -> {
            var roles = userRoleService.getUserRoleById(user.getId());
            return new UserDTO(user, roles);
        });

        model.addAttribute("fullName", fullName);
        model.addAttribute("userDTOs", userDTOs);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("totalPages", users.getTotalPages());

        var pages = getPaginationRange(page, users.getTotalPages());
        model.addAttribute("pages", pages);

        return "admin/user/user-list";
    }

    //UC06: view user detail
    @GetMapping("/detail/{userId}")
    public String getUserById(@PathVariable Integer userId, Model model) {
        try {
            UserDTO userDTO = userService.getUserById(userId);
            System.out.println("UserDTO: " + userDTO);
            model.addAttribute("user", userDTO);

            return "admin/user/user-detail";
        } catch (ResponseStatusException e) {
            return "error";
        }
    }

    //UC07: Edit user account
    @GetMapping("/edit/{userId}")
    public String updateUser(@PathVariable Integer userId, Model model) {
        User user = userService.getUser(userId);
        if (user == null) {
            // Handle the case where the user is not found
            return "error"; // or redirect to a different page
        }

        UserUpdateRequest request = new UserUpdateRequest();
        request.setUser(user);
        request.setUserRoles(userRoleService.findUserRolesByUser_Id(userId));
        request.setFullName(user.getFullName());
        request.setEmail(user.getEmail());
        request.setPhoneNumber(user.getPhoneNumber());
        request.setAddress(user.getAddress());
        request.setDob(user.getDob());
        request.setStatus(user.getStatus().getStatusName());
        List<Integer> roleIds = request.getUserRoles().stream()
                .map(role -> role.getId().getRoleId())
                .collect(Collectors.toList());
        request.setRoleIds(roleIds);

        model.addAttribute("request", request);
        model.addAttribute("user", user);
        model.addAttribute("roles", roleService.findAll());
        model.addAttribute("statuses", userStatusService.findAll());

        return "admin/user/edit-user";
    }

    @PutMapping("/edit/{userId}")
    public String updateUser(@PathVariable Integer userId,
                             @ModelAttribute UserUpdateRequest request,
                             BindingResult result, Model model,
                             RedirectAttributes redirectAttributes
    ) {
        System.out.println("Received roleIds: " + request.getRoleIds());

        User existingUser = userService.findById(userId);

        if (!request.getPhoneNumber().matches("^[0-9]{10}$")) {
            result.rejectValue("phoneNumber", "phoneNumber.invalid", "Phone number is invalid");
        } else {
            assert existingUser != null;
            if (!request.getPhoneNumber().equals(existingUser.getPhoneNumber())) {
                if (userService.existsByPhoneNumber(request.getPhoneNumber())) {
                    result.rejectValue("phoneNumber", "phoneNumber.exists", "This phone number is already in use");
                }
            }
        }

        if (request.getEmail() != null) {
            assert existingUser != null;
            if (!request.getEmail().equals(existingUser.getEmail())) {
                if (userService.existsByEmail(request.getEmail())) {
                    result.rejectValue("email", "email.exists", "This email is already in use");
                }
            }
        }

        if (request.getRoleIds() == null || request.getRoleIds().isEmpty()) {
            result.rejectValue("roleIds", "roleIds.required", "At least ONE role must be selected");
        }

        if (request.getDob().isAfter(LocalDate.now())) {
            result.rejectValue("dob", "dob.invalid", "Date of birth must be before today");
        }

        if (result.hasErrors()) {
            model.addAttribute("validationErrors", result.getAllErrors());
            model.addAttribute("user", existingUser);
            model.addAttribute("request", request);
            model.addAttribute("roles", roleService.findAll());
            model.addAttribute("statuses", userStatusService.findAll());
            model.addAttribute("userStatus", userStatusService.findUserStatusById(userId));
            return "admin/user/edit-user";
        }

        userService.updateUser(userId, request);
        redirectAttributes.addFlashAttribute("editUserSuccess", true);
        return "redirect:/admin/user/detail/" + userId;
    }

    @PostMapping("/{userId}/change-status")
    public String changeUserStatus(@PathVariable Integer userId, RedirectAttributes redirectAttributes) {
        var user = userService.findUserById(userId);
        var status = user.getStatus();
        var newStatus = (status.getId() == 1)  // If the current status is "Activated"
                ? userStatusService.findUserStatusById(2)  // Change to "Deactivated"
                : userStatusService.findUserStatusById(1); // Change to "Activated"

        // Ensure the status is correctly updated in the UserUpdateRequest
        UserUpdateRequest updateRequest = new UserUpdateRequest();
        updateRequest.setStatusId(newStatus.getId());  // Set the new status ID

        // Update user status and other fields in the service
        userService.updateUser(userId, updateRequest);
        redirectAttributes.addFlashAttribute("changeStatusSuccess", true);
        return "redirect:/admin/user/list";  // Redirect back to user details page
    }

    private List<Integer> getPaginationRange(int page, int totalPages) {
        int visiblePages = 5;
        int start = Math.max(0, page - visiblePages / 2);
        int end = Math.min(totalPages, start + visiblePages);

        // Adjust start if we're near the end
        if (end - start < visiblePages) {
            start = Math.max(0, end - visiblePages);
        }

        return IntStream.range(start, end).boxed().collect(Collectors.toList());
    }

}
