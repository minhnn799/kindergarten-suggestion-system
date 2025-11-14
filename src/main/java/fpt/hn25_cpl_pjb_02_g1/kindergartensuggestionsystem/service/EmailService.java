package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import jakarta.mail.MessagingException;
import org.springframework.stereotype.Service;

/**
 * The EmailService interface is responsible for sending email notifications
 * within the application, including One-Time Passwords (OTPs) for user verification.
 */

@Service
public interface EmailService {
    void sendOtpEmail(String toEmail, String otp);

    void sendResetPasswordEmail(String email, String resetLink);

    void sendEmail(String to, String subject, String text) throws MessagingException;

    void sendLink(String to, String subject, String text) throws MessagingException;

    void sendLink2(String to, String subject, String url);

    void sendEmail(String to, String subject, String content, boolean isHtml) throws MessagingException;
}
