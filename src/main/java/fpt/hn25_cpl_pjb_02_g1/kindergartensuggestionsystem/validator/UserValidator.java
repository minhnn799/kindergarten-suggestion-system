package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.validator;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.UserService;
import jakarta.annotation.Nonnull;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.ValidationUtils;
import org.springframework.validation.Validator;

import java.util.regex.Pattern;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UserValidator implements Validator {

    UserService userService;

    public static boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9-.]+\\.[a-zA-Z]{2,}$";
        return Pattern.compile(emailRegex).matcher(email).matches();
    }

    // Phone number validation
    public static boolean isValidPhoneNumber(String phone) {
        String phoneRegex = "(0[35789])+([0-9]{8})\\b";
        return Pattern.compile(phoneRegex).matcher(phone).matches();
    }

    @Override
    public boolean supports(@Nonnull Class<?> clazz) {
        return User.class.equals(clazz);
    }

    @Override
    public void validate(@Nonnull Object target, @Nonnull Errors errors) {
        User user = (User) target;
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "fullName", "error.fullName", "Full Name is required");
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "email", "error.email", "Email is required");
        //        Pattern pattern = Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$", Pattern.CASE_INSENSITIVE);

        Pattern pattern = Pattern.compile("^(?=.{1,256}$)(?i)[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,6}$", Pattern.CASE_INSENSITIVE);

        if (!(pattern.matcher(user.getEmail()).matches())) {
            errors.rejectValue("email", "error.email", "Email is not valid");
        }

        //check email is exist
        if (userService.findUserByEmail(user.getEmail()) != null) {
            errors.rejectValue("email", "error.email", "Email is already in use");
        }
        if (userService.findUserByPhoneNumber(user.getPhoneNumber()) != null) {
            errors.rejectValue("phoneNumber", "error.phoneNumber", "Phone number is already in use");
        }

        //check password is blank
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "passwordHash", "error.passwordHash", "Password is required");
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "confirmPassword", "error.confirmPassword", "Confirm Password is required");

        //check password length
        if (!user.getPasswordHash().matches("^(?=.*[A-Z])(?=.*[!@#$%^&*(),.?\":{}|<>]).{8,32}$")) {
            errors.rejectValue("passwordHash", "error.passwordHash", "Password must be 8-32 characters long, contain at least one uppercase letter, and one special character");
        }


        //check match pass
        if (!user.getConfirmPassword().equals(user.getPasswordHash())) {
            errors.rejectValue("confirmPassword", "error.confirmPassword", "Confirm Password does not match");
        }

        // Validate phone number
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "phoneNumber", "error.phoneNumber", "Phone Number is required");
        Pattern phonePattern = Pattern.compile("^0\\d{9}$");
        if (!phonePattern.matcher(user.getPhoneNumber()).matches()) {
            errors.rejectValue("phoneNumber", "error.phoneNumber", "Phone Number must start with 0 and be exactly 10 digits");
        }


    }
}
