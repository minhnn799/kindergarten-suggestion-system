package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolFacility;

import java.util.List;

public interface SchoolFacilityService {
    void saveAllSchoolFacilities(List<SchoolFacility> schoolFacilities);

    List<SchoolFacility> findAllBySchool_Id(Integer schoolId);
}
