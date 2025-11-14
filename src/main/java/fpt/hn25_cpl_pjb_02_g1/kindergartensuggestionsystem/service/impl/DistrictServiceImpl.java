package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.District;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.DistrictRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.DistrictService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DistrictServiceImpl implements DistrictService {
    private final DistrictRepository districtRepository;

    public List<District> findByCityProvinceId(Integer cityProvinceId) {
        return districtRepository.findByCityProvinceId(cityProvinceId);
    }

    @Override
    public List<District> findAll() {
        return districtRepository.findAll();
    }

    @Override
    public District findById(Integer id) {
        return districtRepository.findById(id).orElseThrow(() -> new RuntimeException("District not found"));
    }
}

