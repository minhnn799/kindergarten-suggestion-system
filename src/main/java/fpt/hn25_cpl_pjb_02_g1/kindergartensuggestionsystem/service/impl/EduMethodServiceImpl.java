package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.EducationMethod;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.EducationMethodRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.EduMethodService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EduMethodServiceImpl implements EduMethodService {
    private final EducationMethodRepository educationMethodRepository;

    @Override
    public List<EducationMethod> findAll() {
        return educationMethodRepository.findAll();
    }

    @Override
    public EducationMethod findById(Integer id) {
        return educationMethodRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("No such education method"));
    }
}
