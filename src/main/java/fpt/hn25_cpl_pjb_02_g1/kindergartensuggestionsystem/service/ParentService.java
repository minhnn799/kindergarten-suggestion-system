package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Enrollment;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Rating;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ParentService {
    Page<User> getAllParents(String keyword, Pageable pageable);

    Optional<User> getParentDetails(Integer userId);

    List<Enrollment> getEnrollmentByUserId(Integer userId);

    List<Rating> getRatingByUserId(Integer userId);


}
