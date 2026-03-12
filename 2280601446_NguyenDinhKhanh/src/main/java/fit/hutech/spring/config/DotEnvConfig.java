package fit.hutech.spring.config;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.context.annotation.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Cấu hình để tải các biến từ file .env
 * Chỉ tải trong development environment, production dùng environment variables
 */
@Configuration
public class DotEnvConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(DotEnvConfig.class);
    
    static {
        try {
            Dotenv dotenv = Dotenv.configure()
                    .ignoreIfMissing()
                    .load();
            
            if (dotenv != null && !dotenv.entries().isEmpty()) {
                // Tải biến từ .env vào System properties (chỉ trong development)
                dotenv.entries().forEach(entry -> {
                    if (System.getProperty(entry.getKey()) == null) {
                        System.setProperty(entry.getKey(), entry.getValue());
                        logger.debug("Loaded from .env: {}", entry.getKey());
                    }
                });
                logger.info("Environment variables loaded from .env file");
            } else {
                logger.info("Using system environment variables (no .env file found)");
            }
        } catch (Exception e) {
            logger.warn("Could not load .env file, using system environment variables: {}", e.getMessage());
        }
    }
}
