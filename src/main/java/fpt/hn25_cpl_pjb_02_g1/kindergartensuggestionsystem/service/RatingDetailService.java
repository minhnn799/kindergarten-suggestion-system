package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RatingDetail;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RatingDetailId;

import java.util.List;

public interface RatingDetailService {
    RatingDetail findById(RatingDetailId id);

    List<RatingDetail> findAllByRating_Id(Long ratingId);

    void save(RatingDetail ratingDetail);

    RatingDetail findByRating_IdAndProperty_Id(Long ratingId, Long propertyId);
}
