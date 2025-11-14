package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.UserProfileDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.UserRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.UserService;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.validator.ProfileValidator;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ProfileController {
    private final UserService userService;
    private final ProfileValidator profileValidator;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    @GetMapping("/my-profile")
    public String showProfile(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User existingUser = userService.findUserByEmail(userDetails.getUsername());

        if (existingUser == null) {
            return "redirect:/error";
        }

        // Chuyển từ User -> UserProfileDTO
        UserProfileDTO userProfileDTO = new UserProfileDTO();
        userProfileDTO.setId(existingUser.getId());
        userProfileDTO.setEmail(existingUser.getEmail());
        userProfileDTO.setFullName(existingUser.getFullName());
        userProfileDTO.setPhoneNumber(existingUser.getPhoneNumber());
        userProfileDTO.setAddress(existingUser.getAddress());
        userProfileDTO.setDob(existingUser.getDob());

        // Thêm userProfileDTO vào model
        model.addAttribute("userProfileDTO", userProfileDTO);

        return "web/my-profile"; // Trả về trang Thymeleaf
    }


    @PostMapping("/my-profile")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                @ModelAttribute("userProfileDTO") @Valid UserProfileDTO userProfileDTO,
                                BindingResult bindingResult, RedirectAttributes redirectAttributes) {

        User existingUser = userService.findUserByEmail(userDetails.getUsername());

        if (existingUser == null) {
            return "redirect:/error";
        }


        // Đặt ID trước validate
        userProfileDTO.setId(existingUser.getId());


        // Kiểm tra lỗi validation
        profileValidator.validate(userProfileDTO, bindingResult);
        if (bindingResult.hasErrors()) {
            return "web/my-profile"; // Trả về trang profile với lỗi hiển thị
        }


        // Cập nhật dữ liệu từ DTO vào entity User


        existingUser.setFullName(userProfileDTO.getFullName());
        existingUser.setPhoneNumber(userProfileDTO.getPhoneNumber());
        existingUser.setAddress(userProfileDTO.getAddress());
        existingUser.setDob(userProfileDTO.getDob());

        // Lưu vào database
        userService.updateUserProfile(existingUser);
        redirectAttributes.addFlashAttribute("updateProfileSuccess", true);
        return "redirect:/my-profile?success";
    }


    @PostMapping("/change-password")
    public String changePassword(@RequestParam("currentPassword") String currentPassword,
                                 @RequestParam("newPassword") String newPassword,
                                 @RequestParam("confirmPassword") String confirmPassword,
                                 Principal principal, RedirectAttributes redirectAttributes) {
        // Lấy user hiện tại từ database
        User user = userService.findUserByEmail(principal.getName());

        boolean hasErrors = false;

        // Kiểm tra mật khẩu hiện tại có đúng không
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            redirectAttributes.addFlashAttribute("currentPasswordError", "Current password is incorrect.");
            hasErrors = true;
        }

        // Kiểm tra mật khẩu mới không được giống mật khẩu hiện tại
        if (passwordEncoder.matches(newPassword, user.getPasswordHash())) {
            redirectAttributes.addFlashAttribute("newPasswordError", "New password must be different from the current password.");
            hasErrors = true;
        }

        // Kiểm tra mật khẩu mới có khớp nhau không
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("confirmPasswordError", "New passwords do not match.");
            hasErrors = true;
        }

        // Nếu có lỗi, quay về trang my-profile
        if (hasErrors) {
            return "redirect:/my-profile";
        }

        // Cập nhật mật khẩu mới
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        redirectAttributes.addFlashAttribute("passwordSuccess", true);
        return "redirect:/my-profile?success";
    }

}
