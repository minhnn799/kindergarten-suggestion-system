package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.ChildAge;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.ChildAgeRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.ChildAgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChildAgeServiceImpl implements ChildAgeService {
    private final ChildAgeRepository childAgeRepository;

    @Override
    public List<ChildAge> findAll() {
        return childAgeRepository.findAll();
    }
}
