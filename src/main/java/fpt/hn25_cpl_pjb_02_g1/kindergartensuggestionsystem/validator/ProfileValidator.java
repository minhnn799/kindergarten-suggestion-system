package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.validator;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.UserProfileDTO;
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

import java.time.LocalDate;
import java.util.regex.Pattern;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ProfileValidator implements Validator {

    UserService userService;

    @Override
    public boolean supports(@Nonnull Class<?> clazz) {
        return UserProfileDTO.class.equals(clazz);
    }

    @Override
    public void validate(@Nonnull Object target, @Nonnull Errors errors) {
        UserProfileDTO userProfileDTO = (UserProfileDTO) target;

        // Kiểm tra tên không được để trống
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "fullName", "error.fullName", "Full Name is required");

        // Kiểm tra số điện thoại
        if (userProfileDTO.getPhoneNumber() == null || userProfileDTO.getPhoneNumber().trim().isEmpty()) {
            errors.rejectValue("phoneNumber", "error.phoneNumber", "Phone Number is required");
        } else {
            Pattern phonePattern = Pattern.compile("^0\\d{9}$");
            if (!phonePattern.matcher(userProfileDTO.getPhoneNumber()).matches()) {
                errors.rejectValue("phoneNumber", "error.phoneNumber", "Phone Number must start with 0 and be exactly 10 digits");
            } else {
                // Tìm user đang dùng số này (nếu có)
                User found = userService.findUserByPhoneNumber(userProfileDTO.getPhoneNumber());

                // Nếu có user khác đang dùng số này (khác id hiện tại) thì báo lỗi
                if (found != null && !found.getId().equals(userProfileDTO.getId())) {

                    errors.rejectValue("phoneNumber", "error.phoneNumber", "Phone number is already in use");
                }
            }
        }


        // Kiểm tra địa chỉ
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "address", "error.address", "Address is required");

        // Kiểm tra ngày sinh
        if (userProfileDTO.getDob() == null) {
            errors.rejectValue("dob", "error.dob", "Date of birth is required");
        } else if (userProfileDTO.getDob().isAfter(LocalDate.now())) {
            errors.rejectValue("dob", "error.dob", "Date of birth must be before today");
        }
    }

}
