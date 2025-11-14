package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CounsellingRequestDTO {
    private Integer userId;
    private Long schoolId;
    private Integer requestTypeId;
    private Integer requestStatusId;

    private String fullName;

    private String email;

    private String phoneNumber;

    private String notes;


}
