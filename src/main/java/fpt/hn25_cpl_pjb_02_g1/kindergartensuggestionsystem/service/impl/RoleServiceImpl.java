package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.Role;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.RoleRepository;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class RoleServiceImpl implements RoleService {
    private final RoleRepository roleRepository;

    @Override
    public List<Role> findAll() {
        return roleRepository.findAll();
    }

    @Override
    public Role getRoleById(Integer id) {
        return roleRepository.findById(id).orElse(null);
    }

//    @Override
//    public List<Integer> getRoleIdsByUserId(Integer userId) {
//        return roleRepository.findRoleIdsById(userId);
//    }

}
