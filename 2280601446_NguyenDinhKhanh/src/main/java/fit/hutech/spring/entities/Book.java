package fit.hutech.spring.entities;

import fit.hutech.spring.validators.annotations.ValidCategoryId;
import javax.persistence.*;
import javax.validation.constraints.*;
import lombok.*;
import org.hibernate.Hibernate;

import java.util.Objects;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "book")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", length = 100, nullable = false)
    @NotBlank(message = "Tiêu đề không được để trống")
    @Size(min = 1, max = 100, message = "Tiêu đề phải từ 1 đến 100 ký tự")
    private String title;

    @Column(name = "author", length = 100, nullable = false)
    @NotBlank(message = "Tác giả không được để trống")
    @Size(min = 1, max = 100, message = "Tác giả phải từ 1 đến 100 ký tự")
    private String author;

    @Column(name = "price")
    @NotNull(message = "Giá không được để trống")
    @Positive(message = "Giá phải lớn hơn 0")
    private Double price;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", referencedColumnName = "id")
    @ToString.Exclude
    @ValidCategoryId(message = "ID Thể loại không hợp lệ")
    private Category category;

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    @Column(name = "isbn", length = 13, unique = true)
    @Pattern(regexp = "^(|\\d{10}|\\d{13})$", message = "ISBN phải có 10 hoặc 13 chữ số")
    private String isbn;

    @Column(name = "description", length = 1000)
    @Size(max = 1000, message = "Mô tả không được quá 1000 ký tự")
    private String description;

    @Column(name = "publisher", length = 100)
    @Size(max = 100, message = "Nhà xuất bản không được quá 100 ký tự")
    private String publisher;

    @Column(name = "publish_year")
    @Min(value = 1800, message = "Năm xuất bản phải từ 1800")
    @Max(value = 2030, message = "Năm xuất bản không hợp lệ")
    private Integer publishYear;

    @Column(name = "quantity", nullable = false)
    @Min(value = 0, message = "Số lượng tồn kho không được âm")
    @Builder.Default
    private Integer quantity = 0;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        Book book = (Book) o;
        return getId() != null && Objects.equals(getId(), book.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
