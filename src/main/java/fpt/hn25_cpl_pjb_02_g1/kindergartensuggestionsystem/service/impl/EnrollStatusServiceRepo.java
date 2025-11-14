package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.EnrollmentStatus;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.EnrollmentStatusRepo;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.EnrollStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EnrollStatusServiceRepo implements EnrollStatusService {
    private final EnrollmentStatusRepo enrollmentStatusRepo;

    @Override
    public EnrollmentStatus findById(Integer id) {
        return enrollmentStatusRepo.findById(id).orElseThrow(() -> new RuntimeException("Enrollment not found"));
    }
}
