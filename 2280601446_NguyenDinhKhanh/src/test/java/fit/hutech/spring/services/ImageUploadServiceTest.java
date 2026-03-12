package fit.hutech.spring.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ImageUploadService Unit Tests")
class ImageUploadServiceTest {

    private ImageUploadService imageUploadService;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        imageUploadService = new ImageUploadService();
        ReflectionTestUtils.setField(imageUploadService, "uploadDir", tempDir.toString());
        imageUploadService.init();
    }

    @Test
    @DisplayName("uploadImage - trả về null khi file rỗng")
    void uploadImage_shouldReturnNullForEmptyFile() throws IOException {
        MockMultipartFile emptyFile = new MockMultipartFile("image", "", "image/jpeg", new byte[0]);

        String result = imageUploadService.uploadImage(emptyFile);

        assertNull(result);
    }

    @Test
    @DisplayName("uploadImage - trả về null khi file null")
    void uploadImage_shouldReturnNullForNullFile() throws IOException {
        String result = imageUploadService.uploadImage(null);

        assertNull(result);
    }

    @Test
    @DisplayName("uploadImage - từ chối file không phải ảnh")
    void uploadImage_shouldRejectNonImageFile() {
        MockMultipartFile textFile = new MockMultipartFile(
                "image", "test.txt", "text/plain", "hello".getBytes());

        assertThrows(IllegalArgumentException.class, () -> {
            imageUploadService.uploadImage(textFile);
        });
    }

    @Test
    @DisplayName("uploadImage - từ chối file GIF")
    void uploadImage_shouldRejectGifFile() {
        MockMultipartFile gifFile = new MockMultipartFile(
                "image", "test.gif", "image/gif", new byte[100]);

        assertThrows(IllegalArgumentException.class, () -> {
            imageUploadService.uploadImage(gifFile);
        });
    }

    @Test
    @DisplayName("uploadImage - từ chối file quá 5MB")
    void uploadImage_shouldRejectLargeFile() {
        byte[] largeContent = new byte[6 * 1024 * 1024]; // 6MB
        MockMultipartFile largeFile = new MockMultipartFile(
                "image", "large.jpg", "image/jpeg", largeContent);

        assertThrows(IllegalArgumentException.class, () -> {
            imageUploadService.uploadImage(largeFile);
        });
    }

    @Test
    @DisplayName("deleteImage - không lỗi khi filename null")
    void deleteImage_shouldHandleNullFilename() {
        assertDoesNotThrow(() -> imageUploadService.deleteImage(null));
    }

    @Test
    @DisplayName("deleteImage - không lỗi khi filename rỗng")
    void deleteImage_shouldHandleEmptyFilename() {
        assertDoesNotThrow(() -> imageUploadService.deleteImage(""));
    }

    @Test
    @DisplayName("deleteImage - xóa file tồn tại")
    void deleteImage_shouldDeleteExistingFile() throws IOException {
        Path testFile = tempDir.resolve("test-image.jpg");
        Files.write(testFile, new byte[100]);
        assertTrue(Files.exists(testFile));

        imageUploadService.deleteImage("test-image.jpg");

        assertFalse(Files.exists(testFile));
    }

    @Test
    @DisplayName("deleteImage - không lỗi khi file không tồn tại")
    void deleteImage_shouldHandleNonExistentFile() {
        assertDoesNotThrow(() -> imageUploadService.deleteImage("nonexistent.jpg"));
    }
}
