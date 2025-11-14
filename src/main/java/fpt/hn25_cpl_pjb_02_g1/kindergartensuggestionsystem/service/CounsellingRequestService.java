package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;


import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.CounsellingSchoolOwnerDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.CounsellingRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CounsellingRequestService {
    List<CounsellingSchoolOwnerDTO> getCounsellingRequestsForSchoolOwner(String userEmail);

    CounsellingSchoolOwnerDTO getCounsellingRequestById(Integer requestId);

    CounsellingRequest findRequestById(Integer requestId);

    void updateCounsellingRequest(Integer requestId, CounsellingSchoolOwnerDTO counsellingSchoolOwnerDTO);

    List<CounsellingSchoolOwnerDTO> searchCounsellingRequests(Integer schoolId, Integer statusId, String userEmail);
}
