package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.UserRole;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.UserRoleRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.UserRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class UserRoleServiceImpl implements UserRoleService {
    private final UserRoleRepository userRoleRepository;

    @Override
    public List<UserRole> getUserRoleById(Integer id) {
        return userRoleRepository.findUserRoleByUser_Id(id);
    }

    @Override
    public void saveAllUserRoles(List<UserRole> userRoles) {
        userRoleRepository.saveAll(userRoles);
    }

    @Override
    public List<UserRole> findUserRolesByUser_Id(Integer id) {
        return userRoleRepository.findUserRoleByUser_Id(id);
    }

}
