package com.foxminded.foxstudent108237.university_cms.domain.validation.validators;

import com.foxminded.foxstudent108237.university_cms.domain.models.dto.student.StudentIdentityDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.StudentService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniqueStudent;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;

@Component
public class UniqueStudentValidator implements ConstraintValidator<UniqueStudent, StudentIdentityDto> {

    private final StudentService studentService;
    private String field;

    public UniqueStudentValidator(StudentService studentService) {
        this.studentService = studentService;
    }

    @Override
    public void initialize(UniqueStudent constraintAnnotation) {
        this.field = constraintAnnotation.field();
    }

    @Override
    public boolean isValid(StudentIdentityDto studentIdentityDto, ConstraintValidatorContext constraintValidatorContext) {
        boolean unique = studentService.findByPersonUsername(studentIdentityDto.username()).isEmpty();

        if (!unique) {
            constraintValidatorContext.disableDefaultConstraintViolation();
            constraintValidatorContext.buildConstraintViolationWithTemplate(constraintValidatorContext.getDefaultConstraintMessageTemplate())
                    .addPropertyNode(field)
                    .addConstraintViolation();
        }

        return unique;
    }
}
