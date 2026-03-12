package fit.hutech.spring.config;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.context.annotation.Configuration;

/**
 * Cấu hình để tải các biến từ file .env
 * Các biến sẽ được tải vào System properties
 */
@Configuration
public class DotEnvConfig {
    
    static {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();
        
        // Tải biến từ .env vào System properties
        dotenv.entries().forEach(entry -> {
            System.setProperty(entry.getKey(), entry.getValue());
        });
    }
}
