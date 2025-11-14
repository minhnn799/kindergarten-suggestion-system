package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto;

public record SchoolSearchDTO(String schoolName,
                              Integer typeId,
                              Integer eduMethodId,
                              Integer cityProvinceId,
                              Integer districtId,
                              Integer wardId) {
}
