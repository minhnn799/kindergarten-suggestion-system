package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolUtility;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolUtilityId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SchoolUtilityRepository extends JpaRepository<SchoolUtility, SchoolUtilityId> {
    List<SchoolUtility> findAllBySchool_Id(Integer schoolId);

    void removeSchoolUtilityBySchoolId(Integer schoolId);
}
