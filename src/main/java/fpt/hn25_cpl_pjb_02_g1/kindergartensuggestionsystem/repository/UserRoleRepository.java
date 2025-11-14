package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.UserRole;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {
    List<UserRole> findUserRoleByUser_Id(Integer userId);

    List<UserRole> findUserRolesByRole_Id(Integer roleId);

    void deleteByUser(User user);

}
