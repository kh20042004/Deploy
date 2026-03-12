package fit.hutech.spring.entities;

import fit.hutech.spring.constants.UserRole;
import fit.hutech.spring.validators.annotations.ValidEmail;
import fit.hutech.spring.validators.annotations.ValidUsername;
import fit.hutech.spring.validators.annotations.StrongPassword;
import javax.persistence.*;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import lombok.*;
import org.hibernate.Hibernate;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", length = 50, unique = true, nullable = false)
    @NotBlank(message = "Tên người dùng là bắt buộc")
    @Size(min = 1, max = 50, message = "Tên người dùng phải từ 1 đến 50 ký tự")
    @ValidUsername
    private String username;

    @Column(name = "full_name", length = 100)
    @Size(max = 100, message = "Họ tên không được quá 100 ký tự")
    private String fullName;

    @Column(name = "password", length = 250, nullable = false)
    @NotBlank(message = "Mật khẩu là bắt buộc")
    @StrongPassword
    private String password;

    @Transient
    private String confirmPassword;

    @Column(name = "email", length = 50, unique = true, nullable = false)
    @NotBlank(message = "Email là bắt buộc")
    @Size(min = 1, max = 50, message = "Email phải từ 1 đến 50 ký tự")
    @Email(message = "Email không hợp lệ")
    @ValidEmail
    private String email;

    @Column(name = "phone", length = 10, unique = true)
    @Size(min = 10, max = 10, message = "Số điện thoại phải có 10 ký tự")
    @Pattern(regexp = "^[0-9]*$", message = "Số điện thoại phải là số")
    private String phone;

    @Column(name = "role", nullable = false)
    @Enumerated(EnumType.STRING)
    private UserRole role = UserRole.USER;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        User user = (User) o;
        return getId() != null && Objects.equals(getId(), user.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
