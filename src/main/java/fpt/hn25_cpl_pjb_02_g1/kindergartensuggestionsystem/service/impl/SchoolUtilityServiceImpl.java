package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolUtility;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.SchoolUtilityRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.SchoolUtilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SchoolUtilityServiceImpl implements SchoolUtilityService {
    private final SchoolUtilityRepository schoolUtilityRepository;

    @Override
    public void saveAllSchoolUtilities(List<SchoolUtility> schoolUtilities) {
        schoolUtilityRepository.saveAll(schoolUtilities);
    }

    @Override
    public List<SchoolUtility> findAllBySchool_Id(Integer schoolId) {
        return schoolUtilityRepository.findAllBySchool_Id(schoolId);
    }
}
