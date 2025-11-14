package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.UserRole;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface UserRoleService {
    List<UserRole> getUserRoleById(Integer id);

    void saveAllUserRoles(List<UserRole> userRoles);
//    void deleteUserRoleById(Integer id);
//    String findRoleNameByRole_Id(Integer id);

    List<UserRole> findUserRolesByUser_Id(Integer id);

}
