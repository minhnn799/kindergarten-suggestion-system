package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Enrollment;

import java.util.List;

public interface EnrollService {
    List<Enrollment> findAllBySchool_Id(Integer schoolId);

    void saveAll(Iterable<Enrollment> enrollments);
}
