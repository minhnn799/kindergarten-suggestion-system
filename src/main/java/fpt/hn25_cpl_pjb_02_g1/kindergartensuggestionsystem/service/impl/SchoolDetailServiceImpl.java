package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolDetail;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.SchoolDetailRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.SchoolDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SchoolDetailServiceImpl implements SchoolDetailService {
    private final SchoolDetailRepository schoolDetailRepository;

//    @Override
//    public SchoolDetail getSchoolDetail(Integer schoolId) {
//        return schoolDetailRepository.findById(schoolId).orElseThrow(() -> new RuntimeException("SchoolDetail not found"));
//    }
//
//    @Override
//    public Page<SchoolDetail> findSchoolsByLocation(Long cityProvinceId, Long districtId, Pageable pageable) {
//        return schoolDetailRepository.findSchoolsByLocation(cityProvinceId, districtId, pageable);
//    }

    @Override
    public SchoolDetail findById(Integer id) {
        return schoolDetailRepository.findById(id).orElseThrow(() -> new RuntimeException("SchoolDetail not found"));
    }
}
