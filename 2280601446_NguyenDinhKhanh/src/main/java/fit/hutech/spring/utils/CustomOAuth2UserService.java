package fit.hutech.spring.utils;

import fit.hutech.spring.constants.UserRole;
import fit.hutech.spring.entities.User;
import fit.hutech.spring.repositories.IUserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomOAuth2UserService(IUserRepository userRepository, @Lazy PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        Map<String, Object> attributes = oAuth2User.getAttributes();
        String email = (String) attributes.get("email");
        String name = (String) attributes.get("name");

        // Tìm user theo email, nếu chưa có thì tạo mới
        Optional<User> existingUser = userRepository.findByEmail(email);
        User user;
        if (existingUser.isPresent()) {
            user = existingUser.get();
            // Cập nhật fullName nếu chưa có
            if (user.getFullName() == null || user.getFullName().isEmpty()) {
                user.setFullName(name);
                userRepository.save(user);
            }
            log.info("OAuth2 login - existing user: {}", email);
        } else {
            // Tạo user mới từ Google account
            user = User.builder()
                    .username(generateUsername(email))
                    .fullName(name)
                    .email(email)
                    .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .role(UserRole.USER)
                    .build();
            userRepository.save(user);
            log.info("OAuth2 login - new user created: {}", email);
        }

        // Tạo authorities từ role
        String role = "ROLE_" + user.getRole().name();
        return new DefaultOAuth2User(
                Collections.singletonList(new SimpleGrantedAuthority(role)),
                attributes,
                "email"
        );
    }

    /**
     * Tạo username từ email (phần trước @), thêm suffix nếu trùng
     */
    private String generateUsername(String email) {
        String base = email.split("@")[0];
        // Giới hạn 50 ký tự
        if (base.length() > 45) {
            base = base.substring(0, 45);
        }
        String username = base;
        int counter = 1;
        while (userRepository.findByUsername(username).isPresent()) {
            username = base + counter;
            counter++;
        }
        return username;
    }
}
