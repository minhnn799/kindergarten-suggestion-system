package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.ultility;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

import java.security.SecureRandom;

/**
 * The OtpGenerator class is responsible for generating
 * random One-Time Passwords (OTPs) for authentication purposes.
 * It uses a secure random number generator to create a numerical OTP
 * of a specified length.
 */
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OTPGenerator {
    static int OTP_LENGTH = 6;
    static SecureRandom random = new SecureRandom();

    //method to create a random otp
    public static String generateOTP() {
        StringBuilder otp = new StringBuilder(OTP_LENGTH);
        for (int i = 0; i < OTP_LENGTH; i++) {
            otp.append(random.nextInt(10));//create random number from 0-9
        }
        return otp.toString();
    }

    // Lấy thời gian hiện tại
//    public static long getCurrentTimestamp() {
//        return Instant.now().toEpochMilli();
//    }
}
