package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.SchoolType;

import java.util.List;

public interface SchoolTypeService {
    List<SchoolType> findAll();

    SchoolType findById(Integer id);
}
