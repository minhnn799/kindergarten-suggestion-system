package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Ward;

import java.util.List;

public interface WardService {
    List<Ward> findByDistrictId(Integer districtId);

    Ward findById(Integer id);

    List<Ward> findAll();
}
