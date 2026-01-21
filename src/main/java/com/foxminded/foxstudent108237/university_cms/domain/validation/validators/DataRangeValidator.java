package com.foxminded.foxstudent108237.university_cms.domain.validation.validators;

import com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem.TimeInterval;
import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.DataRange;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;

@Component
public class DataRangeValidator implements ConstraintValidator<DataRange, TimeInterval> {

    private String field;

    @Override
    public void initialize(DataRange constraintAnnotation) {
        this.field = constraintAnnotation.field();
    }

    @Override
    public boolean isValid(TimeInterval timeInterval, ConstraintValidatorContext constraintValidatorContext) {
        if (timeInterval.start() == null|| timeInterval.finish() == null) {
            return false;
        }

        boolean valid = timeInterval.start().isBefore(timeInterval.finish());

        if (!valid) {
            constraintValidatorContext.disableDefaultConstraintViolation();
            constraintValidatorContext.buildConstraintViolationWithTemplate(constraintValidatorContext.getDefaultConstraintMessageTemplate())
                    .addPropertyNode(field)
                    .addConstraintViolation();
        }

        return valid;
    }
}
