package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.CounsellingRequest;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.School;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface CounsellingRequestRepository extends JpaRepository<CounsellingRequest, Integer> {
//    boolean existsByUserAndSchoolId(User user, Integer schoolId);

    List<CounsellingRequest> findBySchoolInOrderByRequestStatusIdAscIdDesc(Collection<School> schools);


    List<CounsellingRequest> findByUserAndSchoolId(User user, Integer schoolId);
}
