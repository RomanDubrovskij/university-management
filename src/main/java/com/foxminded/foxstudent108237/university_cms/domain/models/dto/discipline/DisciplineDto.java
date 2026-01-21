package com.foxminded.foxstudent108237.university_cms.domain.models.dto.discipline;

import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniqueDiscipline;
import com.foxminded.foxstudent108237.university_cms.domain.validation.groups.Unique;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

@UniqueDiscipline(field = "name", message = "Discipline with this name is already exists", groups = Unique.class)
public record DisciplineDto(Integer id,
                            @NotEmpty(message = "Name should not be empty")
                            @Size(min = 2, max = 64, message = "Name should be between 2 and 32 characters")
                            String name) implements DisciplineIdentityDto {
}
