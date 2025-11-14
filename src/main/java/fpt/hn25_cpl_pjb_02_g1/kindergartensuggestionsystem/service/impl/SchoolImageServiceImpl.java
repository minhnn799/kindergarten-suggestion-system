package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolImage;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.SchoolImageRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.SchoolImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SchoolImageServiceImpl implements SchoolImageService {
    private final SchoolImageRepository schoolImageRepository;

    @Override
    public List<SchoolImage> findBySchool_Id(Integer schoolId) {
        return schoolImageRepository.findBySchool_Id(schoolId);
    }
}
