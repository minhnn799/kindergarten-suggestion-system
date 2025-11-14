package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Enrollment;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Rating;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParentRepository extends JpaRepository<User, Integer> {

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.id = 1 " +
            "AND u.status.id = 1 " +
            "AND (:keyword IS NULL OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(u.phoneNumber) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<User> searchParents(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT e FROM Enrollment e WHERE e.user.id = :userId")
    List<Enrollment> findEnrollmentByUserId(@Param("userId") Integer userId);

    @Query("SELECT r FROM Rating r WHERE r.user.id = :userId")
    List<Rating> findRatingByUserId(@Param("userId") Integer userId);
}
