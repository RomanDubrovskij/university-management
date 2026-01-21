package com.foxminded.foxstudent108237.university_cms.domain.validation.validators;

import com.foxminded.foxstudent108237.university_cms.domain.models.ScheduleItem;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem.ScheduleItemIdentityDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.ScheduleItemService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniqueScheduleItem;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UniqueScheduleItemValidator extends AbstractUniqueIdConstraint<UniqueScheduleItem, ScheduleItemIdentityDto> {

    private final ScheduleItemService scheduleItemService;

    @Autowired
    public UniqueScheduleItemValidator(ScheduleItemService scheduleItemService) {
        this.scheduleItemService = scheduleItemService;
    }

    @Override
    public void initialize(UniqueScheduleItem constraintAnnotation) {
        setField(constraintAnnotation.field());
    }

    @Override
    public boolean isValid(ScheduleItemIdentityDto scheduleItemIdentityDto, ConstraintValidatorContext constraintValidatorContext) {
        Integer scheduleId = scheduleItemIdentityDto.scheduleId();
        Integer orderItem = scheduleItemIdentityDto.orderItem();

        Optional<ScheduleItem> optionalScheduleItem = scheduleItemService.findByScheduleIdAndOrderItem(scheduleId, orderItem);

        return optionalScheduleItem.isEmpty() || validate(optionalScheduleItem.get().getId(), scheduleItemIdentityDto, constraintValidatorContext);
    }
}
