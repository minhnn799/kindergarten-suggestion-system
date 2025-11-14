package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Enrollment;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.School;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Integer> {
    Optional<Enrollment> findByUser_IdAndSchool_Id(Integer userId, Integer schoolId);

    Enrollment findByUserAndSchool(User user, School school);

//    Optional<Enrollment> findByUserIdAndSchoolId(Integer userId, Integer schoolId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Enrollment e WHERE e.user.id = :userId AND e.school.id = :schoolId")
    int deleteByUserIdAndSchoolId(@Param("userId") Integer userId, @Param("schoolId") Integer schoolId);

    @Query("SELECT e.school.id FROM Enrollment e WHERE e.user.id = :userId")
    List<Integer> findSchoolIdsByUserId(@Param("userId") Integer userId);

    @Query("SELECT e FROM Enrollment e WHERE e.school.owner.id = :ownerId")
    List<Enrollment> findBySchoolOwner(@Param("ownerId") Integer ownerId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Enrollment e WHERE e.school.id = :schoolId AND e.user.id = :userId")
    void unenroll(@Param("schoolId") Integer schoolId, @Param("userId") Integer userId);

    List<Enrollment> findByUserIdOrderByIdDesc(Integer userId);

    Page<Enrollment> findByUserId(@Param("userId") int userId, Pageable pageable);

//    @Query("SELECT e.school.id FROM Enrollment e WHERE e.user.id = :userId")
//    List<Long> findSchoolIdsByUserId(@Param("userId") Long userId);
}
