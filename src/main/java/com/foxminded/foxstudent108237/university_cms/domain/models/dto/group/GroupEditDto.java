package com.foxminded.foxstudent108237.university_cms.domain.models.dto.group;

import com.foxminded.foxstudent108237.university_cms.domain.models.GroupType;
import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniqueGroup;
import com.foxminded.foxstudent108237.university_cms.domain.validation.groups.Unique;
import jakarta.validation.constraints.*;

@UniqueGroup(field = "courseId", message = "Group with this details is already exist", groups = Unique.class)
public record GroupEditDto(@NotNull(message = "Id must be not null")
                           Integer id,
                           @NotEmpty(message = "Name should not be empty")
                           @Size(min = 2, max = 32, message = "Name should be between 2 and 32 characters")
                           String name,
                           @NotNull(message = "Number should be not null")
                           @Min(value = 1, message = "Number should be greater than or equal to 1")
                           @Max(value = 5, message = "Number should be less than or equal to 5")
                           Integer number,
                           @NotNull(message = "Group type should be not null")
                           GroupType groupType,
                           @NotNull(message = "Course id should be not null")
                           Integer courseId) implements GroupIdentityDto {
}
