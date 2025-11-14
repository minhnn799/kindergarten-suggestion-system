package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.CityProvince;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CityProvinceService {
    List<CityProvince> findAll();

    CityProvince findById(Integer id);
}

