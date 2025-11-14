package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SchoolImageRepository extends JpaRepository<SchoolImage, Integer> {
    List<SchoolImage> findBySchool_Id(Integer id);
}
