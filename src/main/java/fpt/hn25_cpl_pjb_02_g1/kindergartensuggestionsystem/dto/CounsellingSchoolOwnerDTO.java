package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.CounsellingRequest;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RequestDetail;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.School;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CounsellingSchoolOwnerDTO {
    private Integer id;
    private String schoolName;
    private String parentName;
    private String parentEmail;
    private String phoneNumber;
    private String statusName;
    private Integer statusId;
    private Integer typeId;
    private String typeName;
    private User user;
    private String note;
    private String answer;
    private RequestDetail requestDetail;
    private CounsellingRequest counsellingRequest;
    private School school;

    public CounsellingSchoolOwnerDTO(CounsellingRequest counsellingRequest, RequestDetail requestDetail) {
        this.counsellingRequest = counsellingRequest;
        this.requestDetail = requestDetail;
    }

}
