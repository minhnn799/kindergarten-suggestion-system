package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.CityProvince;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.CityProvinceRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.CityProvinceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CityProvinceServiceImpl implements CityProvinceService {
    private final CityProvinceRepository cityProvinceRepository;

    @Override
    public List<CityProvince> findAll() {
        return cityProvinceRepository.findAll();
    }

    @Override
    public CityProvince findById(Integer id) {
        return cityProvinceRepository.findById(id).orElseThrow(() -> new RuntimeException("CityProvince not found"));
    }
}
