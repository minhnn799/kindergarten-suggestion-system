package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.UserStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface UserStatusService {
    UserStatus findById(Integer id);

    UserStatus findUserStatusById(Integer id);

    List<UserStatus> findAll();
}
