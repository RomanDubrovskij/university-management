package com.foxminded.foxstudent108237.university_cms.domain.validation.validators;

import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.discipline.DisciplineIdentityDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.DisciplineService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniqueDiscipline;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UniqueDisciplineValidator extends AbstractUniqueIdConstraint<UniqueDiscipline, DisciplineIdentityDto> {

    private final DisciplineService disciplineService;

    @Autowired
    public UniqueDisciplineValidator(DisciplineService disciplineService) {
        this.disciplineService = disciplineService;
    }

    @Override
    public void initialize(UniqueDiscipline constraintAnnotation) {
        setField(constraintAnnotation.field());
    }

    @Override
    public boolean isValid(DisciplineIdentityDto disciplineDto, ConstraintValidatorContext constraintValidatorContext) {
        String name = disciplineDto.name();

        Optional<Discipline> optionalDiscipline = disciplineService.findByName(name);

        return optionalDiscipline.isEmpty() || validate(optionalDiscipline.get().getId(), disciplineDto, constraintValidatorContext);
    }
}
