package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.model;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

@Getter
public class CustomUserDetails extends User {
    private final String fullName;

    public CustomUserDetails(String email, String password, Collection<? extends GrantedAuthority> authorities, String fullName) {
        super(email, password, authorities);
        this.fullName = fullName;
    }

}
