package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Enrollment;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Rating;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.ParentRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.ParentService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service

@Transactional
public class ParentServiceImpl implements ParentService {

    @Autowired
    private ParentRepository parentRepository;

    @Override
    public Page<User> getAllParents(String keyword, Pageable pageable) {
        return parentRepository.searchParents(keyword, pageable);
    }

    @Override
    public Optional<User> getParentDetails(Integer userId) {
        return parentRepository.findById(userId);
    }

    @Override
    public List<Enrollment> getEnrollmentByUserId(Integer userId) {
        return parentRepository.findEnrollmentByUserId(userId);
    }

    @Override
    public List<Rating> getRatingByUserId(Integer userId) {
        return parentRepository.findRatingByUserId(userId);
    }


}
