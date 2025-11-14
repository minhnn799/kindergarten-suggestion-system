package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.PasswordDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.EmailService;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

/**
 * ForgotPasswordController handles password reset requests via email tokens.
 */
@Controller
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ForgotPasswordController {
    private static final long TOKEN_EXPIRY_DURATION = 60 * 1000; // 1 phút
    UserService userService;
    //    OtpService otpService;
    EmailService emailService;

    private String generateResetPasswordToken() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @GetMapping("/forgotpassword")
    public String showForgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/forgotpassword")
    public String processForgotPassword(@RequestParam String email, HttpSession session, Model model) {
        if (userService.existsByEmail(email)) {
            String token = generateResetPasswordToken();
            long expiryTime = Instant.now().toEpochMilli() + TOKEN_EXPIRY_DURATION;

            session.setAttribute("resetToken", token);
            session.setAttribute("resetTokenExpiry", expiryTime);
            session.setAttribute("email", email);

            String resetLink = "http://localhost:8080/kss/resetpassword?token=" + token;
            emailService.sendResetPasswordEmail(email, resetLink);

            model.addAttribute("message", "A password reset link has been sent to your email.");
        } else {
            model.addAttribute("error", "Email has not been registered.");
            return "forgot-password";
        }
        return "email-send-success";
    }

    @GetMapping("/resetpassword")
    public String showResetPasswordForm(@RequestParam("token") String token, HttpSession session, Model model) {
        String savedToken = (String) session.getAttribute("resetToken");
        Long expiryTime = (Long) session.getAttribute("resetTokenExpiry");

        // Kiểm tra token hợp lệ
        if (savedToken == null || expiryTime == null || !savedToken.equals(token) || Instant.now().toEpochMilli() > expiryTime) {
            model.addAttribute("error", "Invalid or expired token.");
            return "no-token";
        }

        // Lưu token vào model để form gửi lại đúng token
        model.addAttribute("passwordDTO", new PasswordDTO());
        model.addAttribute("token", token);
        return "reset-password";
    }


    @PostMapping("/resetpassword")
    public String resetPassword(
            @RequestParam("token") String token,
            @ModelAttribute("passwordDTO") @Valid PasswordDTO passwordDTO,
            BindingResult bindingResult,
            HttpSession session,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("token", token); // Giữ lại token trong model
            return "reset-password";
        }

        String savedToken = (String) session.getAttribute("resetToken");
        String email = (String) session.getAttribute("email");

        // Kiểm tra nếu token hợp lệ
        if (email == null || savedToken == null || !savedToken.equals(token)) {
            model.addAttribute("error", "Invalid request or expired token.");
            return "error";
        }

        // Kiểm tra nếu 2 mật khẩu không trùng khớp
        if (!passwordDTO.getPassword().equals(passwordDTO.getConfirmPassword())) {
            model.addAttribute("error", "Passwords do not match.");
            model.addAttribute("token", token); // Giữ lại token để không bị lỗi
            return "reset-password";
        }

        // Cập nhật mật khẩu
        userService.updatePassword(email, passwordDTO.getPassword());

        // Xóa session sau khi đổi mật khẩu thành công
        session.removeAttribute("resetToken");
        session.removeAttribute("resetTokenExpiry");
        session.removeAttribute("email");

        return "success-change-password";
    }

}
