package fit.hutech.spring.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Role {
    ADMIN(1L, "ADMIN"),
    USER(2L, "USER");

    private final Long value;
    private final String name;
}
