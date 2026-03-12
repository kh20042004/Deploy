package fit.hutech.spring.viewmodels;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookPostVm {
    private String title;
    private String author;
    private Double price;
    private Long categoryId;
}
