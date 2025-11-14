package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolFacility;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolFacilityId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SchoolFacilityRepository extends JpaRepository<SchoolFacility, SchoolFacilityId> {
    List<SchoolFacility> findAllBySchool_Id(Integer schoolId);

    void removeSchoolFacilitiesBySchoolId(Integer schoolId);
}
