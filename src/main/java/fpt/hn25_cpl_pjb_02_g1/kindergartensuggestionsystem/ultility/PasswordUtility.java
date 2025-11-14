package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.ultility;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Random;

public class PasswordUtility {
    public static String generatePassword() {
        Random random = new Random();
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            //ascii chars
            char c = (char) random.nextInt(33, 127);
            stringBuilder.append(c);
        }
        return stringBuilder.toString();
    }

    public static String hashPassword(String password) {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        return passwordEncoder.encode(password);
    }
}
