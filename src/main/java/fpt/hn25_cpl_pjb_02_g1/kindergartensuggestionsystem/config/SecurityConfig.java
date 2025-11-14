package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.config;

import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.user.CustomAuthenticationFailureHandler;
import fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.user.service.CustomUserDetailsService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SecurityConfig implements WebMvcConfigurer {
    private final CustomUserDetailsService customUserDetailsService;
    private final CustomAuthenticationFailureHandler failureHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/kss/api/counselling/request").authenticated()
                        .requestMatchers("/kss/api/user/profile").authenticated()
                        .requestMatchers(
                                "/css/**", "/js/**", "/img/**", "/fonts/**",
                                "/ajax/**", "/static/**", "/images/**",
                                "/bootstrap-5.3.5/**", "/fontawesome-free-6.7.2-web/**"
                        ).permitAll()
                        .requestMatchers("/register").permitAll() // Cho phép truy cập
                        .requestMatchers("/admin/**").hasAuthority("Admin")
//                        .requestMatchers("/parent/**").hasAuthority("Parent")
                        .requestMatchers("/owner/**").hasAnyAuthority("SchoolOwner")
                        .requestMatchers("/enterotp", "/verifyotp", "/successregistration", "/forgotpassword", "/uploads/**").permitAll()
                        .requestMatchers("/resetpassword", "/successchangepassword", "/verifyforgetotp", "/enterforgototp").permitAll()
                        .requestMatchers("/requestotp", "/requestforgetotp").permitAll()
                        .requestMatchers("/home").permitAll() // Cho phép trang chủ
                        .requestMatchers("/login").permitAll()
                        .requestMatchers("/my-profile").authenticated()
                        .anyRequest().authenticated())
                .formLogin(formLogin -> formLogin
                        .loginPage("/login")
                        .failureHandler(failureHandler)
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .successHandler(customAuthenticationSuccessHandler())
//                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .userDetailsService(customUserDetailsService)
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true) // Đảm bảo session được vô hiệu hóa
                        .clearAuthentication(true) // Xóa thông tin xác thực
                        .deleteCookies("JSESSIONID") // Xóa cookie
                        .permitAll()
                )
                .sessionManagement(session -> session
                        .maximumSessions(1) // Giới hạn một phiên đăng nhập
                        .expiredUrl("/login?expired=true") // Chuyển hướng khi phiên hết hạn
                );
        return httpSecurity.build();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Cấu hình để truy cập tệp tin trong thư mục uploads
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/uploads/");
    }

    @Bean
    public AuthenticationSuccessHandler customAuthenticationSuccessHandler() {
        return (_, response, authentication) -> {
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(authority -> authority.getAuthority().equals("Admin"));
//            boolean isParent = authentication.getAuthorities().stream()
//                    .anyMatch(authority -> authority.getAuthority().equals("Parent"));
            boolean isSchoolOwner = authentication.getAuthorities().stream()
                    .anyMatch(authority -> authority.getAuthority().equals("SchoolOwner"));
            if (isAdmin) {
                response.sendRedirect("/kss/admin/school/list");
//            } else if (isParent) {
//                response.sendRedirect("/kss/home");
            } else if (isSchoolOwner) {
                response.sendRedirect("/kss/owner/school/list");
            } else {
                response.sendRedirect("/kss/home");
            }
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

//    public void addCustomAuthority(String role) {
//        List<GrantedAuthority> authorities = new ArrayList<>();
//        authorities.add(new SimpleGrantedAuthority(role));
//        Authentication authentication = new UsernamePasswordAuthenticationToken(SecurityContextHolder.getContext().getAuthentication().getPrincipal(), SecurityContextHolder.getContext().getAuthentication().getCredentials(), authorities);
//        SecurityContextHolder.getContext().setAuthentication(authentication);
//    }

}