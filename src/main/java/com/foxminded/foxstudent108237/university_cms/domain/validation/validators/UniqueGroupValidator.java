package com.foxminded.foxstudent108237.university_cms.domain.validation.validators;

import com.foxminded.foxstudent108237.university_cms.domain.models.Group;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.group.GroupIdentityDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.GroupService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniqueGroup;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UniqueGroupValidator extends AbstractUniqueIdConstraint<UniqueGroup, GroupIdentityDto> {

    private final GroupService groupService;

    @Autowired
    public UniqueGroupValidator(GroupService groupService) {
        this.groupService = groupService;
    }

    @Override
    public void initialize(UniqueGroup constraintAnnotation) {
        setField(constraintAnnotation.field());
    }

    @Override
    public boolean isValid(GroupIdentityDto groupIdentityDto, ConstraintValidatorContext constraintValidatorContext) {
        String name = groupIdentityDto.name();
        Integer number = groupIdentityDto.number();
        Integer courseId = groupIdentityDto.courseId();

        Optional<Group> optionalGroup = groupService.findByNameAndNumberAndCourseId(name, number, courseId);

        return optionalGroup.isEmpty() || validate(optionalGroup.get().getId(), groupIdentityDto, constraintValidatorContext);
    }
}
