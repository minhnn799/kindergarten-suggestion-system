package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Utility;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.UtilityRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.UtilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UtilityServiceImpl implements UtilityService {
    private final UtilityRepository utilityRepository;

    @Override
    public List<Utility> findAll() {
        return utilityRepository.findAll();
    }
}
