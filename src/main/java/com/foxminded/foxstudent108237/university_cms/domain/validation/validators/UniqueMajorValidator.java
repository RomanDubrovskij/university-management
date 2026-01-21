package com.foxminded.foxstudent108237.university_cms.domain.validation.validators;

import com.foxminded.foxstudent108237.university_cms.domain.models.Major;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.major.MajorIdentityDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.MajorService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniqueMajor;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UniqueMajorValidator extends AbstractUniqueIdConstraint<UniqueMajor, MajorIdentityDto> {

    private final MajorService majorService;

    @Autowired
    public UniqueMajorValidator(MajorService majorService) {
        this.majorService = majorService;
    }

    @Override
    public void initialize(UniqueMajor constraintAnnotation) {
        setField(constraintAnnotation.field());
    }

    @Override
    public boolean isValid(MajorIdentityDto majorIdentityDto, ConstraintValidatorContext constraintValidatorContext) {
        String name = majorIdentityDto.name();

        Optional<Major> optionalMajor = majorService.findByName(name);

        return optionalMajor.isEmpty() || validate(optionalMajor.get().getId(), majorIdentityDto, constraintValidatorContext);
    }
}
