package fit.hutech.booklistapp.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Utility class để generate BCrypt password hash
 * Sử dụng để tạo password hash cho database
 */
public class PasswordHashGenerator {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        System.out.println("=== PASSWORD HASH GENERATOR ===\n");

        // Các passwords thường dùng
        String[] passwords = {
                "admin123",
                "user123",
                "123",
                "test123",
                "password"
        };

        for (String password : passwords) {
            String hash = encoder.encode(password);
            System.out.println("Password: " + password);
            System.out.println("Hash:     " + hash);
            System.out.println();
        }

        System.out.println("=== SQL INSERT EXAMPLES ===\n");

        // Example SQL inserts
        System.out.println("-- Admin user (password: admin123)");
        System.out.println("INSERT INTO user (username, email, phone, password, role)");
        System.out.println("VALUES (");
        System.out.println("    'admin',");
        System.out.println("    'admin@example.com',");
        System.out.println("    '0912345678',");
        System.out.println("    '" + encoder.encode("admin123") + "',");
        System.out.println("    'ADMIN'");
        System.out.println(");\n");

        System.out.println("-- Regular user (password: user123)");
        System.out.println("INSERT INTO user (username, email, phone, password, role)");
        System.out.println("VALUES (");
        System.out.println("    'user1',");
        System.out.println("    'user1@example.com',");
        System.out.println("    '0987654321',");
        System.out.println("    '" + encoder.encode("user123") + "',");
        System.out.println("    'USER'");
        System.out.println(");\n");

        // Custom password generator
        if (args.length > 0) {
            System.out.println("=== CUSTOM PASSWORDS ===\n");
            for (String customPassword : args) {
                System.out.println("Password: " + customPassword);
                System.out.println("Hash:     " + encoder.encode(customPassword));
                System.out.println();
            }
        } else {
            System.out.println("💡 Tip: Run with arguments to hash custom passwords");
            System.out.println("   Example: java PasswordHashGenerator mypassword1 mypassword2");
        }
    }
}
