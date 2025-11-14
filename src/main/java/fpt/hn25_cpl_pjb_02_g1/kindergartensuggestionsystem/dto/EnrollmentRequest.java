package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EnrollmentRequest {
    private Integer userId;
    private Integer schoolId;
    private Integer enrollmentStatusId;

    // Getters và Setters
}
