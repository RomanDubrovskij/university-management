package com.foxminded.foxstudent108237.university_cms.domain.validation.annotation;

import com.foxminded.foxstudent108237.university_cms.domain.validation.validators.UniqueMembershipValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UniqueMembershipValidator.class)
public @interface UniqueMembership {

    String field() default "";

    String message() default "";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
