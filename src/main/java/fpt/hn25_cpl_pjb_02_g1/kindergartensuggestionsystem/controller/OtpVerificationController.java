package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Role;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.UserStatus;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.RoleRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.UserRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.OtpService;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/**
 * OtpVerificationController class handles the OTP verification request when the user submits the form.
 */
@Controller
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor

public class OtpVerificationController {
    OtpService otpService;
    UserService userService;
    RoleRepository roleRepository;
    UserRepository userRepository;

    @PostMapping("/verifyotp")
    public String verifyOtp(@RequestParam String otp, HttpSession session, Model model) {
        if (otpService.isOtpExpired(session)) {
            model.addAttribute("otpExpired", true);
            session.removeAttribute("otp");
            session.removeAttribute("otpExpiryTime");
            return "enter-otp";
        }
        if (otpService.verifyOtp(session, otp)) { //  OTP hợp lệ
            // Lấy user và role từ session
            User user = (User) session.getAttribute("userToRegister");
            Integer roleId = (Integer) session.getAttribute("roleIdToAssign");

            if (user == null || roleId == null) {
                model.addAttribute("error", "Lỗi xác thực! Vui lòng đăng ký lại.");
                return "register";
            }

            // Lưu user vào database để có user_id
            UserStatus activeStatus = new UserStatus();
            activeStatus.setId(1); // Đặt ID của trạng thái "đã kích hoạt"
            user.setStatus(activeStatus);

            userService.addUser(user);

            // Sau khi lưu, user đã có user_id => lấy lại từ database
            User savedUser = userService.findUserByEmail(user.getEmail());

            // Gán role cho user
            Optional<Role> roleOptional = roleRepository.findById(roleId);
            if (roleOptional.isPresent()) {
                Role role = roleOptional.get();
                savedUser.getRoles().add(role);
            } else {
                model.addAttribute("error", "Role không hợp lệ!");
                return "register";
            }

            // Cập nhật lại user với role
            userRepository.save(savedUser);

            // Xóa session
            session.removeAttribute("otp");
            session.removeAttribute("userToRegister");
            session.removeAttribute("roleIdToAssign");

            return "success-registration";
        } else {
            model.addAttribute("otpError", true);
            return "enter-otp";
        }
    }

}