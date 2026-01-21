package com.foxminded.foxstudent108237.university_cms.domain.validation.validators;

import com.foxminded.foxstudent108237.university_cms.domain.models.dto.IdentifiableDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.lang.annotation.Annotation;

public abstract class AbstractUniqueIdConstraint<A extends Annotation, T extends IdentifiableDto> implements ConstraintValidator<A, T> {

    private String field;

    protected final boolean validate(Integer id, T dto, ConstraintValidatorContext constraintValidatorContext) {
        boolean unique = id.equals(dto.id());

        if (!unique) {
            constraintValidatorContext.disableDefaultConstraintViolation();
            constraintValidatorContext.buildConstraintViolationWithTemplate(constraintValidatorContext.getDefaultConstraintMessageTemplate())
                    .addPropertyNode(field)
                    .addConstraintViolation();
        }

        return unique;
    }

    protected final void setField(String field) {
        this.field = field;
    }
}
