package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.OtpService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class OtpServiceImpl implements OtpService {
    private static final long OTP_VALIDITY_DURATION = 60000; // 1 phút (60,000ms)

    @Override
    public void saveOtpToSession(HttpSession session, String otp) {
        long expiryTime = Instant.now().toEpochMilli() + OTP_VALIDITY_DURATION; // Tính thời gian hết hạn

        session.setAttribute("otp", otp);
        session.setAttribute("otpExpiryTime", expiryTime);
    }

    @Override
    public boolean verifyOtp(HttpSession session, String userOtp) {
        String savedOtp = (String) session.getAttribute("otp");
        Long otpExpiryTime = (Long) session.getAttribute("otpExpiryTime");

        if (savedOtp == null || otpExpiryTime == null) {
            return false; // OTP không tồn tại
        }

        if (isOtpExpired(session)) {
            session.removeAttribute("otp");
            session.removeAttribute("otpExpiryTime");
            return false; // OTP đã hết hạn
        }

        return savedOtp.equals(userOtp);
    }

    @Override
    public boolean isOtpExpired(HttpSession session) {
        Long otpExpiryTime = (Long) session.getAttribute("otpExpiryTime");
        return otpExpiryTime == null || Instant.now().toEpochMilli() > otpExpiryTime;
    }
}
