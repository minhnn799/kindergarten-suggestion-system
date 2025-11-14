package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Enrollment;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Rating;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolDetail;
import org.springframework.data.domain.Page;


import java.util.List;
import java.util.Map;

public interface EnrollmentService {
    boolean enrollParent(Integer parentId, Integer schoolId);

    boolean unenrollParent(Integer parentId, Integer schoolId);

    List<Enrollment> getAllEnrollmentsForCurrentUser();

    Map<Integer, SchoolDetail> getSchoolForEnrollments(List<Enrollment> enrollments);

    Map<Integer, Rating> getRatingForEnrollments(List<Enrollment> enrollments);

    Enrollment findByUser_IdAndSchool_Id(Integer userId, Integer schoolId);

    Double getAverageRatingForSchool(Integer schoolId);

    Page<Enrollment> getAllEnrollmentsForCurrentUser(int page, int pageSize);

}
