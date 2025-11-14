package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolFacility;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.SchoolFacilityRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.SchoolFacilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SchoolFacilityServiceImpl implements SchoolFacilityService {
    private final SchoolFacilityRepository schoolFacilityRepository;

    @Override
    public void saveAllSchoolFacilities(List<SchoolFacility> schoolFacilities) {
        schoolFacilityRepository.saveAll(schoolFacilities);
    }

    @Override
    public List<SchoolFacility> findAllBySchool_Id(Integer schoolId) {
        return schoolFacilityRepository.findAllBySchool_Id(schoolId);
    }
}
