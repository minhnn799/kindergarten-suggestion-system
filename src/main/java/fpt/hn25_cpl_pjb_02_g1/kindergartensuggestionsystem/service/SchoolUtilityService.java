package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolUtility;

import java.util.List;

public interface SchoolUtilityService {
    void saveAllSchoolUtilities(List<SchoolUtility> schoolUtilities);

    List<SchoolUtility> findAllBySchool_Id(Integer schoolId);
}
