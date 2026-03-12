package fit.hutech.spring.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class ImageUploadService {

    @Value("${app.upload.dir:uploads/books}")
    private String uploadDir;

    private static final List<String> ALLOWED_TYPES = Arrays.asList("image/jpeg", "image/png", "image/jpg");
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final int TARGET_WIDTH = 300;
    private static final int TARGET_HEIGHT = 400;

    @PostConstruct
    public void init() {
        try {
            Path path = Paths.get(uploadDir);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                log.info("Created upload directory: {}", path.toAbsolutePath());
            }
        } catch (IOException e) {
            log.error("Failed to create upload directory", e);
        }
    }

    /**
     * Validate + upload + resize ảnh bìa sách
     * @return tên file đã lưu (relative)
     */
    public String uploadImage(MultipartFile file) throws IOException {
        // Validate
        if (file == null || file.isEmpty()) {
            return null;
        }

        // Validate content type
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Chỉ chấp nhận định dạng JPEG hoặc PNG");
        }

        // Validate size
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Kích thước file tối đa là 5MB");
        }

        // Read image
        BufferedImage originalImage = ImageIO.read(file.getInputStream());
        if (originalImage == null) {
            throw new IllegalArgumentException("File không phải là ảnh hợp lệ");
        }

        // Resize to 300x400
        BufferedImage resizedImage = resizeImage(originalImage, TARGET_WIDTH, TARGET_HEIGHT);

        // Generate unique filename
        String extension = contentType.contains("png") ? "png" : "jpg";
        String filename = UUID.randomUUID().toString() + "." + extension;

        // Save file
        Path filePath = Paths.get(uploadDir, filename);
        String formatName = extension.equals("png") ? "png" : "jpg";
        ImageIO.write(resizedImage, formatName, filePath.toFile());

        log.info("Image uploaded and resized: {} ({}x{})", filename, TARGET_WIDTH, TARGET_HEIGHT);
        return filename;
    }

    /**
     * Xóa ảnh cũ khi cập nhật
     */
    public void deleteImage(String filename) {
        if (filename == null || filename.isEmpty()) return;
        try {
            Path filePath = Paths.get(uploadDir, filename);
            Files.deleteIfExists(filePath);
            log.info("Image deleted: {}", filename);
        } catch (IOException e) {
            log.error("Failed to delete image: {}", filename, e);
        }
    }

    /**
     * Resize ảnh về kích thước chuẩn 300x400
     */
    private BufferedImage resizeImage(BufferedImage original, int width, int height) {
        BufferedImage resized = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = resized.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fill white background (for PNG transparency)
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);

        // Draw resized image
        g2d.drawImage(original, 0, 0, width, height, null);
        g2d.dispose();
        return resized;
    }
}
