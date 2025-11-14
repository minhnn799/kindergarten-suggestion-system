package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RatingDetail;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RatingDetailId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RatingDetailRepo extends JpaRepository<RatingDetail, RatingDetailId> {
    List<RatingDetail> findAllByRating_Id(Long ratingId);

    RatingDetail findByRating_IdAndProperty_Id(Long rating_id, Long property_id);
}
