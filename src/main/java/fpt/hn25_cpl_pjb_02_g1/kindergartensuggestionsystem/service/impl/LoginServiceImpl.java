//package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.service.impl;
//
//import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.CustomUserDetails;
//import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model.User;
//import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.repository.UserRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//import org.springframework.stereotype.Service;
//
//import java.util.HashSet;
//import java.util.Set;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//public class LoginServiceImpl implements UserDetailsService {
//    private final UserRepository userRepository;
//
//    @Override
//    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
//        User user = userRepository.findUserByEmail(email);
//
//        if (user == null) {
//            throw new UsernameNotFoundException("User not found with email: " + email);
//        }
//
//        // Lấy danh sách quyền (role)
//        Set<GrantedAuthority> authorities = new HashSet<>();
//        if (user.getRoles() != null) {
//            authorities = user.getRoles().stream()
//                    .map(role -> new SimpleGrantedAuthority(role.getRoleName()))
//                    .collect(Collectors.toSet());
//        }
//
//        // Trả về CustomUserDetails chứa fullName và role
//        return new CustomUserDetails(
//                user.getEmail(),
//                user.getPasswordHash(),
//                authorities, // Giữ nguyên quyền (role)
//                user.getFullName() // Thêm fullName
//        );
//    }
//}
