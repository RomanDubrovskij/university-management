package com.foxminded.foxstudent108237.university_cms.domain.validation.validators;

import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.PersonCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.PasswordMatch;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;

@Component
public class PasswordMatchValidator implements ConstraintValidator<PasswordMatch, PersonCreateDto> {
    private String field;

    @Override
    public void initialize(PasswordMatch constraintAnnotation) {
        field = constraintAnnotation.field();
    }

    @Override
    public boolean isValid(PersonCreateDto userRegistrationDto, ConstraintValidatorContext constraintValidatorContext) {
        boolean matches = userRegistrationDto.password().equals(userRegistrationDto.confirmPassword());

        if (!matches) {
            constraintValidatorContext.disableDefaultConstraintViolation();
            constraintValidatorContext.buildConstraintViolationWithTemplate(constraintValidatorContext.getDefaultConstraintMessageTemplate())
                    .addPropertyNode(field)
                    .addConstraintViolation();
        }

        return matches;
    }
}
