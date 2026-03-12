package fit.hutech.spring.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordEncoderUtil {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // Tạo hash cho password "admin123"
        String adminHash = encoder.encode("admin123");
        System.out.println("Admin password hash: " + adminHash);
        
        // Tạo hash cho password "user123"
        String userHash = encoder.encode("user123");
        System.out.println("User password hash: " + userHash);
    }
}
