package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto;

import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;


/**
 * UserUpdateDTO is used to send requests include attributes of user that can be updated
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PasswordDTO {
    @Size(min = 8, max = 32, message = "Password must be between 8 and 32 characters")
    String password;
    String confirmPassword;
    String oldPassword;

}
