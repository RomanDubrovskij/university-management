package com.foxminded.foxstudent108237.university_cms.domain.validation.validators;

import com.foxminded.foxstudent108237.university_cms.domain.models.dto.teacher.TeacherIdentityDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.TeacherService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniqueTeacher;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UniqueTeacherValidator implements ConstraintValidator<UniqueTeacher, TeacherIdentityDto> {

    private final TeacherService teacherService;
    private String field;

    @Autowired
    public UniqueTeacherValidator(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @Override
    public void initialize(UniqueTeacher constraintAnnotation) {
        this.field = constraintAnnotation.field();
    }

    @Override
    public boolean isValid(TeacherIdentityDto teacherIdentityDto, ConstraintValidatorContext constraintValidatorContext) {
        boolean unique = teacherService.findByPersonUsername(teacherIdentityDto.username()).isEmpty();

        if (!unique) {
            constraintValidatorContext.disableDefaultConstraintViolation();
            constraintValidatorContext.buildConstraintViolationWithTemplate(constraintValidatorContext.getDefaultConstraintMessageTemplate())
                    .addPropertyNode(field)
                    .addConstraintViolation();
        }

        return unique;
    }
}
