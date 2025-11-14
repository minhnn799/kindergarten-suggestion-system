package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolType;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.SchoolTypeRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.SchoolTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SchoolTypeServiceImpl implements SchoolTypeService {
    private final SchoolTypeRepository schoolTypeRepository;

    @Override
    public List<SchoolType> findAll() {
        return schoolTypeRepository.findAll();
    }

    @Override
    public SchoolType findById(Integer id) {
        return schoolTypeRepository.findById(id).orElseThrow(() -> new RuntimeException("SchoolType not found"));
    }
}
