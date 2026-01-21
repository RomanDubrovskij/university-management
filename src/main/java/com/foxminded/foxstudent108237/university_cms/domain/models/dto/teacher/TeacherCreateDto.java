package com.foxminded.foxstudent108237.university_cms.domain.models.dto.teacher;

import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniqueTeacher;
import com.foxminded.foxstudent108237.university_cms.domain.validation.groups.Unique;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

@UniqueTeacher(field = "username", message = "Teacher for Person with this username is already exist", groups = Unique.class)
public record TeacherCreateDto(@NotEmpty(message = "Username should not be empty")
                               @Size(min = 4, max = 64, message = "Username should be between 4 and 64 characters")
                               String username) implements TeacherIdentityDto {
}
