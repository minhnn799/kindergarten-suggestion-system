package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Enrollment;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnrollmentRepo extends CrudRepository<Enrollment, Integer> {
//    void deleteAllBySchool_Id(Integer schoolId);

    List<Enrollment> findAllBySchool_Id(Integer schoolId);

    Enrollment findByUser_IdAndSchool_Id(Integer userId, Integer schoolId);
}
