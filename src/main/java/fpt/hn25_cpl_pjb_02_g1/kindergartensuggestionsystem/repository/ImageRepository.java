package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolImage;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface ImageRepository extends JpaRepository<SchoolImage, Long> {
    @Query("SELECT CONCAT('http://localhost:8080/kss', i.imageUrl) FROM SchoolImage i WHERE i.school.id = :schoolId AND i.isMain = true")
    String findMainImageBySchoolId(@Param("schoolId") Long schoolId);

    @Query("SELECT CONCAT('http://localhost:8080/kss', i.imageUrl) FROM SchoolImage i WHERE i.school.id = :schoolId")
    List<String> findImagesBySchoolId(@Param("schoolId") Long schoolId, Pageable pageable);


}
