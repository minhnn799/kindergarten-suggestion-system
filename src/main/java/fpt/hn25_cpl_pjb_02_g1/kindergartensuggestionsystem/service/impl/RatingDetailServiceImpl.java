package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RatingDetail;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RatingDetailId;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.RatingDetailRepo;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.RatingDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RatingDetailServiceImpl implements RatingDetailService {
    private final RatingDetailRepo ratingDetailRepo;

    @Override
    public RatingDetail findById(RatingDetailId id) {
        var ratingDetail = ratingDetailRepo.findById(id);
        return ratingDetail.orElseThrow(() -> new RuntimeException("Could not find RatingDetail with id: " + id));
    }

    @Override
    public List<RatingDetail> findAllByRating_Id(Long ratingId) {
        return ratingDetailRepo.findAllByRating_Id(ratingId);
    }

    @Override
    public void save(RatingDetail ratingDetail) {
        ratingDetailRepo.save(ratingDetail);
    }

    @Override
    public RatingDetail findByRating_IdAndProperty_Id(Long ratingId, Long propertyId) {
        return ratingDetailRepo.findByRating_IdAndProperty_Id(ratingId, propertyId);
    }
}
