package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolDetail;
import org.springframework.stereotype.Service;

@Service
public interface SchoolDetailService {
//    SchoolDetail getSchoolDetail(Integer schoolId);

//    Page<SchoolDetail> findSchoolsByLocation(Long cityProvinceId, Long districtId, Pageable pageable);

    SchoolDetail findById(Integer id);
}
