package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RatingProperty;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.RatingPropertyRepo;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.RatingPropertyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RatingPropertyServiceImpl implements RatingPropertyService {
    private final RatingPropertyRepo ratingPropertyRepo;

    @Override
    public List<RatingProperty> findAll() {
        return ratingPropertyRepo.findAll();
    }

    @Override
    public RatingProperty findById(Long id) {
        return ratingPropertyRepo.findById(id).orElseThrow(() -> new RuntimeException("Rating property not found"));
    }

}