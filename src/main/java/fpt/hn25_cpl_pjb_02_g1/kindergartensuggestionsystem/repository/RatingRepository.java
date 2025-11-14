package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Rating;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface RatingRepository extends JpaRepository<Rating, Long> {
    @Query("""
            SELECT r FROM Rating r
            WHERE r.feedback IS NOT NULL
            AND r.status = true
            ORDER BY r.avg DESC
            """)
    List<Rating> findTopFeedbacks(Pageable pageable);

    @Query("SELECT COUNT(r) FROM Rating r WHERE r.school.id = :schoolId")
    Long countRatingsBySchoolId(@Param("schoolId") Long schoolId);

    long countBySchool_IdAndStatus(Integer schoolId, @NotNull Boolean status);

    @Query("""
            SELECT r FROM Rating r
            INNER JOIN RatingDetail rd ON r = rd.rating
            INNER JOIN RatingProperty rp ON rd.property = rp
            WHERE r.school.id = :schoolId
            AND r.feedback IS NOT NULL
            AND r.status = true
            ORDER BY r.avg DESC
            """)
    List<Rating> findAllFeedbacksBySchoolId(@Param("schoolId") Long schoolId);

    Page<Rating> findAllBySchool_IdAndStatusOrderByCreatedAtDesc(Integer schoolId, @NotNull Boolean status, Pageable pageable);

    Page<Rating> findAllBySchool_IdOrderByCreatedAtDesc(Integer schoolId, Pageable pageable);

    boolean existsById(@Nonnull Long id);

    Page<Rating> findAllBySchool_IdAndCreatedAtBetweenOrderByCreatedAtDesc
            (Integer schoolId, @NotNull Instant createdAtAfter, @NotNull Instant createdAtBefore, Pageable pageable);

    Rating findByUser_IdAndSchool_Id(Integer userId, Integer schoolId);

    boolean existsByUser_IdAndSchool_Id(Integer userId, Integer schoolId);

    Page<Rating> findAllBySchool_IdAndAvgBetweenAndStatusOrderByCreatedAtDesc
            (Integer schoolId,
             @NotNull Double avgAfter,
             @NotNull Double avgBefore,
             @NotNull Boolean status,
             Pageable pageable
            );

    Rating findByUserIdAndSchoolId(Integer userId, Integer schoolId);

    List<Rating> findBySchoolId(Integer schoolId);
}

