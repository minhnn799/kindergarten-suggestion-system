package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Facility;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.FacilityRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.FacilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FacilityServiceImpl implements FacilityService {
    private final FacilityRepository facilityRepository;

    @Override
    public List<Facility> findAll() {
        return facilityRepository.findAll();
    }
}
