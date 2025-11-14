package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.UserStatus;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.UserStatusRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.UserStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class UserStatusServiceImpl implements UserStatusService {

    private final UserStatusRepository userStatusRepository;

    @Override
    public UserStatus findById(Integer id) {
        return userStatusRepository.findById(id).orElse(null);
    }

    @Override
    public UserStatus findUserStatusById(Integer id) {
        return userStatusRepository.findById(id).orElse(null);
    }

    @Override
    public List<UserStatus> findAll() {
        return userStatusRepository.findAll();
    }
}
