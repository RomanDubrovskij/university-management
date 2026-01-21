package com.foxminded.foxstudent108237.university_cms.domain.models.dto.course;

import jakarta.validation.constraints.NotNull;

public record CourseDisciplineDto(@NotNull(message = "Course id should be not null")
                                  Integer courseId,
                                  @NotNull(message = "Discipline id should be not null")
                                  Integer disciplineId) {
}
