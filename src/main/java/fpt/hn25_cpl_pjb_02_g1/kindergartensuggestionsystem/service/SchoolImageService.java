package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolImage;

import java.util.List;

public interface SchoolImageService {
    List<SchoolImage> findBySchool_Id(Integer schoolId);
}
