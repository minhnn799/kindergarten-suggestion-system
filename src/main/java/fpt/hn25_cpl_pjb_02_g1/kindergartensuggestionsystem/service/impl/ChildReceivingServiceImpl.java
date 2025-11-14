package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.ChildReceiving;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.ChildReceivingRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.ChildReceivingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChildReceivingServiceImpl implements ChildReceivingService {
    private final ChildReceivingRepository childReceivingRepository;

    @Override
    public ChildReceiving findBySchool_Id(Integer schoolId) {
        return childReceivingRepository.findBySchool_Id(schoolId);
    }

    @Override
    public void saveChildReceiving(ChildReceiving childReceiving) {
        childReceivingRepository.save(childReceiving);
    }
}
