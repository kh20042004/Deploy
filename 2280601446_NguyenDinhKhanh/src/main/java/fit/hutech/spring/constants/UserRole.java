package fit.hutech.spring.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enum định nghĩa các vai trò người dùng trong hệ thống
 */
@Getter
@AllArgsConstructor
public enum UserRole {
    ADMIN("ADMIN", "Quản trị viên - Có quyền quản lý sách và hệ thống"),
    USER("USER", "Người dùng bình thường - Có thể xem, tìm kiếm, đánh giá sách và mua sắm");

    private final String code;
    private final String description;

    /**
     * Lấy prefix "ROLE_" cho Spring Security
     */
    public String getAuthority() {
        return "ROLE_" + this.code;
    }

    /**
     * Convert string sang enum
     */
    public static UserRole fromString(String code) {
        for (UserRole role : UserRole.values()) {
            if (role.code.equalsIgnoreCase(code)) {
                return role;
            }
        }
        return USER; // Mặc định trả về USER nếu không tìm thấy
    }
}
