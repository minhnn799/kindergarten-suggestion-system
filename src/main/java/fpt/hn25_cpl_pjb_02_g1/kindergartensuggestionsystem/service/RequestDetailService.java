package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RequestDetail;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolDetail;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

public interface RequestDetailService {
//    List<RequestDetail> getAllRequests();

    Map<Integer, SchoolDetail> getSchoolsForRequests(List<RequestDetail> requests);

    List<RequestDetail> getAllRequestsForCurrentUser();

    RequestDetail findById(Integer id);

    Double getAverageRatingForSchool(Integer schoolId);

    Page<RequestDetail> getAllRequestsForCurrentUser(int page, int pageSize);
}
