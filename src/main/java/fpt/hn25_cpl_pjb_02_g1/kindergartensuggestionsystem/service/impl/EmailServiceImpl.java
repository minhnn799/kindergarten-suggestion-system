package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * The EmailServiceImpl class implements interface EmailService
 */

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {
    JavaMailSender javaMailSender;

    //method to send otp to a specified gmail
    @Async
    @Override
    public void sendOtpEmail(String toEmail, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();// Create a new email message
        message.setTo(toEmail); // Set the recipient's email address
        message.setSubject("KSS thông báo vui lòng xác nhận tài khoản - Mã OTP"); // Set the email subject
        message.setText("Mã OTP của bạn là: " + otp + "\n\n"
                + "Mã OTP có hiệu lực trong 1 phút.\n"
                + "Không chia sẻ mã này với bất kỳ ai.");

        javaMailSender.send(message); // Send the email
    }

    @Async
    @Override
    public void sendResetPasswordEmail(String toEmail, String resetLink) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject("Kindergarten Suggestion System - Đổi mật khẩu tài khoản");

            // Nội dung email với link ẩn
            String emailContent = "<p>Vui lòng ấn vào link dưới đây để đổi mật khẩu:</p>"
                    + "<p><a href=\"" + resetLink + "\" target=\"_blank\">Reset password tại đây</a></p>"
                    + "<p><b>Note:</b> Link này chỉ có hiệu lực trong 1 phút.</p>";

            helper.setText(emailContent, true); // `true` để gửi HTML

            javaMailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi gửi email", e);
        }
    }

    @Async
    @Override
    public void sendEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        javaMailSender.send(message);
    }

    @Async
    @Override
    public void sendLink(String to, String subject, String link) throws MessagingException {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText("<p>This school status has been changed.</p>"
                + "<p><a href='" + link + "'>Click here to view details</a></p>", true);

        javaMailSender.send(message);
    }

    @Async
    @Override
    public void sendLink2(String to, String subject, String url
    ) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject(subject);

            String emailContent = """
                     <html>
                     <body style="font-family: Arial, sans-serif; text-align: center; padding: 20px;">
                         <h2 style="color: #2C3E50;">Review New School</h2>
                         <p>Click the button below to submit your review:</p>
                         <a href="%s" target="_blank"
                            style="display: inline-block; background-color: #3498DB; color: #fff; padding: 10px 20px;\s
                                   text-decoration: none; border-radius: 5px; font-size: 16px;">
                             Review School
                         </a>
                         <p style="margin-top: 15px; font-size: 12px; color: #7F8C8D;">
                             If the button does not work, <a href="%s" target="_blank">click here</a>.
                         </p>
                     </body>
                     </html>
                    """.formatted(url, url);

            helper.setText(emailContent, true);

            javaMailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email to " + to, e);
        }
    }

    @Async
    public void sendEmail(String to, String subject, String content, boolean isHtml) throws MessagingException {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(content, isHtml); // ✅ Set HTML content

        javaMailSender.send(message);
    }
}
