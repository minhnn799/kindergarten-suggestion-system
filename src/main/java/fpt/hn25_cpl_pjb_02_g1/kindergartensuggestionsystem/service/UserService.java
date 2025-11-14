package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.UserDTO;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.dto.UserUpdateRequest;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {
//    UserDTO updateUser(Integer userId, UserUpdateRequest userUpdateRequest);
//    void updateUserRole(User user, UserUpdateRequest userUpdateRequest);

    void addUser(User user);

    User findUserByEmail(String email);

    User findUserByPhoneNumber(String phone);

    Page<User> findUsersByFullName(String fullName, Pageable pageable);

    boolean existsByEmail(String email);

    void updatePassword(String email, String password);

    UserDTO getUserById(Integer userId);

    User getUser(Integer userId);

    User findUserById(Integer userId);

    List<User> findAdmins();

    void updateUser(Integer userId, UserUpdateRequest userUpdateRequest);

    boolean existsByPhoneNumber(String phoneNumber);

    Page<User> findAll(Pageable pageable);

    User findById(Integer id);

    User findByEmail(String email);

    void updateUserProfile(User user);
}
