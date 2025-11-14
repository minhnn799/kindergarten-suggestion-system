package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter

public class UserProfileDTO {
    private int id; // Đảm bảo có cả getter và setter cho id

    private String email;

    private String fullName;


    private String phoneNumber;

    private String address;
    private LocalDate dob;
}
