package fit.hutech.spring.utils;

import fit.hutech.spring.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomOAuth2UserService customOAuth2UserService;
    
    @Bean
    public UserDetailsService userDetailsService(UserService userService) {
        return new UserDetailsServiceImpl(userService);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(UserDetailsService userDetailsService) {
        DaoAuthenticationProvider auth = new DaoAuthenticationProvider();
        auth.setUserDetailsService(userDetailsService);
        auth.setPasswordEncoder(passwordEncoder());
        return auth;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .antMatchers("/css/**", "/js/**", "/", "/register", "/error", "/login", "/oauth2/**", "/uploads/**").permitAll()
                        // Chat API - authenticated user
                        .antMatchers("/api/chat").authenticated()
                        // API endpoints - chỉ authenticated user
                        .antMatchers("/api/v1/books/search", "/api/v1/books", "/api/v1/books/{id}").authenticated()
                        // API DELETE - chỉ ADMIN
                        .antMatchers("/api/v1/books/{id}").hasRole("ADMIN")
                        // Books management - chỉ ADMIN được /add, /edit, /delete
                        .antMatchers("/books/add", "/books/edit/**", "/books/delete/**").hasRole("ADMIN")
                        // Books detail - authenticated user
                        .antMatchers("/books/detail/**").authenticated()
                        // Books list và search - authenticated user
                        .antMatchers("/books", "/books/search").authenticated()
                        // Cart - authenticated user
                        .antMatchers("/cart/**").authenticated()
                        // Orders - authenticated user
                        .antMatchers("/orders/**").authenticated()
                        // Reviews - authenticated user
                        .antMatchers("/reviews/**").authenticated()
                        // Favorites - authenticated user
                        .antMatchers("/favorites/**").authenticated()
                        .anyRequest().authenticated()
                )
                .formLogin(login -> login
                        .loginPage("/login").permitAll()
                        .defaultSuccessUrl("/")
                        .failureUrl("/login?error")
                )
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/login")
                        .userInfoEndpoint(userInfo -> userInfo
                                .userService(customOAuth2UserService)
                        )
                        .defaultSuccessUrl("/")
                        .failureUrl("/login?error")
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/403")
                )
                .sessionManagement(session -> session
                        .maximumSessions(1)
                        .expiredUrl("/login")
                )
                .httpBasic(httpBasic -> httpBasic.realmName("hutech"))
                .build();
    }
}
