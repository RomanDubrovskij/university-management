package com.foxminded.foxstudent108237.university_cms.domain.models.dto.teacher;

import jakarta.validation.constraints.NotNull;

public record TeacherDisciplineDto(@NotNull(message = "Teacher id should be not null")
                                   Integer teacherId,
                                   @NotNull(message = "Discipline id should be not null")
                                   Integer disciplineId) {
}
