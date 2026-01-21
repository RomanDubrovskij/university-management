package com.foxminded.foxstudent108237.university_cms.domain.models.dto.major;

import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniqueMajor;
import com.foxminded.foxstudent108237.university_cms.domain.validation.groups.Unique;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@UniqueMajor(field = "name", message = "Major with this name is already exist", groups = Unique.class)
public record MajorEditDto(@NotNull(message = "Id must be not null")
                           Integer id,
                           @NotEmpty(message = "Name should not be empty")
                           @Size(min = 2, max = 64, message = "Name should be between 2 and 32 characters")
                           String name) implements MajorIdentityDto {
}
