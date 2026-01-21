package com.foxminded.foxstudent108237.university_cms.domain.validation.validators;

import com.foxminded.foxstudent108237.university_cms.domain.models.Schedule;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.schedule.ScheduleIdentityDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.ScheduleService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniqueSchedule;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Optional;

@Component
public class UniqueScheduleValidator extends AbstractUniqueIdConstraint<UniqueSchedule, ScheduleIdentityDto> {

    private final ScheduleService scheduleService;

    @Autowired
    public UniqueScheduleValidator(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @Override
    public void initialize(UniqueSchedule constraintAnnotation) {
        setField(constraintAnnotation.field());
    }

    @Override
    public boolean isValid(ScheduleIdentityDto dto, ConstraintValidatorContext constraintValidatorContext) {
        LocalDate date = dto.date();
        Integer groupId = dto.groupId();

        Optional<Schedule> optionalSchedule = scheduleService.findByDateAndGroup(date, groupId);

        return optionalSchedule.isEmpty() || validate(optionalSchedule.get().getId(), dto, constraintValidatorContext);
    }
}
