package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.controller;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.EmailService;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.OtpService;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.ultility.OTPGenerator;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.validator.UserValidator;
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

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Controller
public class RegisterController {
    UserValidator userValidator;
    EmailService emailService;
    OtpService otpService;

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("newUser", new User());
        return "register";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/register")
    public String registerProcess(@ModelAttribute("newUser") @Valid User user,
                                  BindingResult bindingResult,
                                  @RequestParam int roleId,
                                  HttpSession session) {

        userValidator.validate(user, bindingResult);
        if (bindingResult.hasErrors()) {
            return "register";
        }

        // Lưu user và roleId vào session thay vì database
        session.setAttribute("userToRegister", user);
        session.setAttribute("roleIdToAssign", roleId);

        // Generate OTP
        String otp = OTPGenerator.generateOTP();
        otpService.saveOtpToSession(session, otp);
//        long otpExpiryTime = OTPGenerator.getCurrentTimestamp() + 60000; // OTP có hiệu lực trong 1 phút


        // Gửi OTP
        emailService.sendOtpEmail(user.getEmail(), otp);

        return "enter-otp";
    }

    @GetMapping("/requestotp")
    public String requestOTP(HttpSession session) {
        session.removeAttribute("otp");
        //Generate otp code
        String otp = OTPGenerator.generateOTP();
        //save OTP to session
        otpService.saveOtpToSession(session, otp);
        User user = (User) session.getAttribute("userToRegister");
        //send OTP to email
        emailService.sendOtpEmail(user.getEmail(), otp);
        return "enter-otp";
    }
}