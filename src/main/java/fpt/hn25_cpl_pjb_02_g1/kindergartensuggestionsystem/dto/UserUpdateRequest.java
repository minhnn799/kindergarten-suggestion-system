package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateRequest {
    private User user;
    private List<UserRole> userRoles;
    private String fullName;
    private String status;
    private String email;
    private LocalDate dob;

    private String phoneNumber;
    private String address;
    private List<Integer> roleIds; // ✅ Allow multiple role IDs
    private Integer statusId;
}
