package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Role;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.UserRole;
import lombok.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private User user;
    private List<UserRole> userRoles;
    private Integer id;
    private String fullName;
    private String email;
    private LocalDate dob;
    private String phoneNumber;
    private String address;
    private Set<String> roles;
    private String status;

    public UserDTO(User user, List<UserRole> userRoles) {
        this.user = user;
        this.userRoles = userRoles;
    }

    // Constructor to convert User Entity to DTO
    public UserDTO(User user) {
        this.id = user.getId();
        this.fullName = user.getFullName();
        this.email = user.getEmail();
        this.phoneNumber = user.getPhoneNumber();
        this.address = user.getAddress();
        this.status = (user.getStatus() != null) ? user.getStatus().getStatusName() : "Deactivated"; // Default to 'Inactive'
        this.roles = user.getRoles().stream().map(Role::getRoleName).collect(Collectors.toSet()); // Default role if null
        this.dob = user.getDob(); // Date of birth
    }
}
