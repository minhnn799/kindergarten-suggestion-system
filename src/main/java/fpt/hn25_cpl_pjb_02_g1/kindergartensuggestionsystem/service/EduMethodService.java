package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.EducationMethod;

import java.util.List;

public interface EduMethodService {
    List<EducationMethod> findAll();

    EducationMethod findById(Integer id);
}
