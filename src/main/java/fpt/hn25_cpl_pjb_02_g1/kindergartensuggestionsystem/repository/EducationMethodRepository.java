package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.EducationMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EducationMethodRepository extends JpaRepository<EducationMethod, Integer> {
}
