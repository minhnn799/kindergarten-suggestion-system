package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Ward;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.WardRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.WardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WardServiceImpl implements WardService {
    private final WardRepository wardRepository;

    @Override
    public List<Ward> findByDistrictId(Integer districtId) {
        return wardRepository.findByDistrictId(districtId);
    }

    @Override
    public Ward findById(Integer id) {
        return wardRepository.findById(id).orElseThrow(() -> new RuntimeException("Ward not found"));
    }

    @Override
    public List<Ward> findAll() {
        return wardRepository.findAll();
    }
}
