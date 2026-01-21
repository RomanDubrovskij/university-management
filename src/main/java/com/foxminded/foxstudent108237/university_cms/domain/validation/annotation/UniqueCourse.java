package com.foxminded.foxstudent108237.university_cms.domain.validation.annotation;

import com.foxminded.foxstudent108237.university_cms.domain.validation.validators.UniqueCourseValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UniqueCourseValidator.class)
public @interface UniqueCourse {

    String field() default "";

    String message() default "";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}