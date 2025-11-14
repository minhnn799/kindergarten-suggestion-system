package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;


import jakarta.servlet.http.HttpSession;

/**
 * OtpService interface is reponsible to verify OTP that user inputs and OTP sent to their email
 */

public interface OtpService {
    void saveOtpToSession(HttpSession session, String otp);

    boolean verifyOtp(HttpSession session, String userOtp);

    boolean isOtpExpired(HttpSession session); // Kiểm tra OTP có hết hạn không
}
