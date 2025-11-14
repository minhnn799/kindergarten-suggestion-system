package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Rating;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RatingDetail;

import java.util.List;

public record RatingDTO(Rating rating, List<RatingDetail> ratingDetails) {
}
