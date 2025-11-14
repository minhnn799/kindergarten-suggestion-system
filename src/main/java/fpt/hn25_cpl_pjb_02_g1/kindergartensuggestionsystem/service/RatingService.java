package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Rating;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface RatingService {
    void addRating(Rating rating);

    Rating findById(Long ratingId);

    Page<Rating> findAllBySchool_Id(Integer schoolId, Pageable pageable);

//    boolean existsById(Long id);

    Page<Rating> findAllBySchool_IdBetweenCreatedAt
            (Integer schoolId, LocalDate after, LocalDate before, Pageable pageable);

    Rating findByUser_IdAndSchool_Id(Integer userId, Integer schoolId);

    boolean existsByUser_IdAndSchool_Id(Integer userId, Integer schoolId);

    List<Rating> findAllBySchool_Id(Integer schoolId);

    long countBySchool_IdAndStatus(Integer schoolId, @NotNull Boolean status);

    Page<Rating> findAllBySchool_IdAndStatusOrderByCreatedAtDesc
            (Integer schoolId, @NotNull Boolean status, Pageable pageable);

    Page<Rating> findAllBySchool_IdAndAvgBetweenAndStatusOrderByCreatedAtDesc
            (Integer schoolId,
             @NotNull Double avgAfter,
             @NotNull Double avgBefore,
             @NotNull Boolean status,
             Pageable pageable
            );
}
