package fit.hutech.spring.validators;

import fit.hutech.spring.repositories.IUserRepository;
import fit.hutech.spring.validators.annotations.ValidEmail;
import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

@NoArgsConstructor
public class ValidEmailValidator implements ConstraintValidator<ValidEmail, String> {
    private IUserRepository userRepository;

    @Autowired(required = false)
    public void setUserRepository(IUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void initialize(ValidEmail constraintAnnotation) {
    }

    @Override
    public boolean isValid(String email, ConstraintValidatorContext context) {
        if (userRepository == null || email == null || email.isEmpty()) {
            return true;
        }
        return userRepository.findByEmail(email).isEmpty();
    }
}
