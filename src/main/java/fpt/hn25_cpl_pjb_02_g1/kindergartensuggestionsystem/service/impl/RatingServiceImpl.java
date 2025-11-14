package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Rating;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.RatingRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.RatingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RatingServiceImpl implements RatingService {
    private final RatingRepository ratingRepository;

    @Override
    public void addRating(Rating rating) {
        ratingRepository.save(rating);
    }

    @Override
    public Rating findById(Long ratingId) {
        return ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RuntimeException("Rating not found"));
    }

    @Override
    public Page<Rating> findAllBySchool_Id(Integer schoolId, Pageable pageable) {
        return ratingRepository.findAllBySchool_IdOrderByCreatedAtDesc(schoolId, pageable);
    }

//    @Override
//    public boolean existsById(Long id) {
//        return ratingRepository.existsById(id);
//    }

    @Override
    public Page<Rating> findAllBySchool_IdBetweenCreatedAt(Integer schoolId, LocalDate after, LocalDate before, Pageable pageable) {
        if (after == null) {
            after = LocalDate.MIN;
        }
        if (before == null) {
            before = LocalDate.MAX;
        }
        if (after.isAfter(before)) {
            var temp = after;
            after = before;
            before = temp;
        }

        // MySQL TIMESTAMP min/max values
        LocalDateTime mysqlTimestampMin = LocalDateTime.of(1970, 1, 1, 0, 0, 1, 0); // '1970-01-01 00:00:01'
        LocalDateTime mysqlTimestampMax = LocalDateTime.of(2038, 1, 19, 3, 14, 7, 0); // '2038-01-19 03:14:07'

        // Handle extreme LocalDate values
        Instant instant;
        if (after.equals(LocalDate.MIN)) {
            // If the createdAt is before MySQL min, set it to MySQL min timestamp
            instant = mysqlTimestampMin.toInstant(ZoneOffset.UTC);
        } else if (after.equals(LocalDate.MAX)) {
            // If the createdAt exceeds MySQL max, set it to MySQL max timestamp
            instant = mysqlTimestampMax.toInstant(ZoneOffset.UTC);
        } else {
            LocalDateTime localDateTime = after.atStartOfDay();
            instant = localDateTime.toInstant(ZoneOffset.UTC);
        }

        Instant instant2;
        if (before.equals(LocalDate.MIN)) {
            // If createdAt2 is before MySQL min, set it to MySQL min timestamp
            instant2 = mysqlTimestampMin.toInstant(ZoneOffset.UTC);
        } else if (before.equals(LocalDate.MAX)) {
            // If createdAt2 exceeds MySQL max, set it to MySQL max timestamp
            instant2 = mysqlTimestampMax.toInstant(ZoneOffset.UTC);
        } else {
            LocalDateTime localDateTime2 = before.atStartOfDay();
            instant2 = localDateTime2.toInstant(ZoneOffset.UTC);
        }

        return ratingRepository.findAllBySchool_IdAndCreatedAtBetweenOrderByCreatedAtDesc
                (schoolId, instant, instant2, pageable);
    }

    @Override
    public Rating findByUser_IdAndSchool_Id(Integer userId, Integer schoolId) {
        return ratingRepository.findByUser_IdAndSchool_Id(userId, schoolId);
    }

    @Override
    public boolean existsByUser_IdAndSchool_Id(Integer userId, Integer schoolId) {
        return ratingRepository.existsByUser_IdAndSchool_Id(userId, schoolId);
    }

    @Override
    public List<Rating> findAllBySchool_Id(Integer schoolId) {
        return ratingRepository.findAllFeedbacksBySchoolId((long) schoolId);
    }

    @Override
    public long countBySchool_IdAndStatus(Integer schoolId, Boolean status) {
        return ratingRepository.countBySchool_IdAndStatus(schoolId, status);
    }

    @Override
    public Page<Rating> findAllBySchool_IdAndStatusOrderByCreatedAtDesc(Integer schoolId, Boolean status, Pageable pageable) {
        return ratingRepository.findAllBySchool_IdAndStatusOrderByCreatedAtDesc(schoolId, status, pageable);
    }

    @Override
    public Page<Rating> findAllBySchool_IdAndAvgBetweenAndStatusOrderByCreatedAtDesc(Integer schoolId, Double avgAfter, Double avgBefore, Boolean status, Pageable pageable) {
        return ratingRepository.findAllBySchool_IdAndAvgBetweenAndStatusOrderByCreatedAtDesc
                (schoolId, avgAfter, avgBefore, status, pageable);
    }

}
