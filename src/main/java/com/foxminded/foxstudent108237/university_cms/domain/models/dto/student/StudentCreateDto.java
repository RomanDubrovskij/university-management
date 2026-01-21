package com.foxminded.foxstudent108237.university_cms.domain.models.dto.student;

import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniqueStudent;
import com.foxminded.foxstudent108237.university_cms.domain.validation.groups.Unique;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

@UniqueStudent(field = "username", message = "Student for Person with this username is already exist", groups = Unique.class)
public record StudentCreateDto(@NotEmpty(message = "Username should not be empty")
                               @Size(min = 4, max = 64, message = "Username should be between 4 and 64 characters")
                               String username) implements StudentIdentityDto {
}
