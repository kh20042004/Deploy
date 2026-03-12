package fit.hutech.spring.validators;

import fit.hutech.spring.entities.Category;
import fit.hutech.spring.validators.annotations.ValidCategoryId;
import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class ValidCategoryIdValidator implements ConstraintValidator<ValidCategoryId, Category> {
    
    @Override
    public void initialize(ValidCategoryId constraintAnnotation) {
    }
    
    @Override
    public boolean isValid(Category category, ConstraintValidatorContext context) {
        return category != null && category.getId() != null;
    }
}
