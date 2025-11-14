package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.ChildReceiving;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.ChildReceivingId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChildReceivingRepository extends JpaRepository<ChildReceiving, ChildReceivingId> {
    ChildReceiving findBySchool_Id(Integer schoolId);

    void removeSchoolUtilityBySchoolId(Integer schoolId);

    ChildReceiving findBySchool_IdAndChildAge_Id(Integer schoolId, Integer childAgeId);
}
