package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.RatingProperty;

import java.util.List;

public interface RatingPropertyService {
    List<RatingProperty> findAll();

    RatingProperty findById(Long id);
}