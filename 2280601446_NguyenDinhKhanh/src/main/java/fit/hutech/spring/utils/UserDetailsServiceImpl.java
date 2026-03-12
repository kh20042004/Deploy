package fit.hutech.spring.utils;

import fit.hutech.spring.entities.User;
import fit.hutech.spring.services.UserService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@AllArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserService userService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Người dùng không tìm thấy"));
        
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                getAuthorities(username)
        );
    }

    private Collection<? extends GrantedAuthority> getAuthorities(String username) {
        User user = userService.findByUsername(username).orElse(null);
        if (user == null) {
            return Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
        }
        // Lấy role từ entity và build authorities
        return Collections.singletonList(
                new SimpleGrantedAuthority(user.getRole().getAuthority())
        );
    }
}
