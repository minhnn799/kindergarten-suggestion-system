package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Enrollment;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.EnrollmentRepo;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.EnrollService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollServiceImpl implements EnrollService {
    private final EnrollmentRepo enrollmentRepo;

    @Override
    public List<Enrollment> findAllBySchool_Id(Integer schoolId) {
        return enrollmentRepo.findAllBySchool_Id(schoolId);
    }

    @Override
    public void saveAll(Iterable<Enrollment> enrollments) {
        enrollmentRepo.saveAll(enrollments);
    }

}
