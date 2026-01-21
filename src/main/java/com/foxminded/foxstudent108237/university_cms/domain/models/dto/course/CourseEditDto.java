package com.foxminded.foxstudent108237.university_cms.domain.models.dto.course;

import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniqueCourse;
import com.foxminded.foxstudent108237.university_cms.domain.validation.groups.Unique;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@UniqueCourse(field = "majorName", message = "Course with this details is already exist", groups = Unique.class)
public record CourseEditDto(@NotNull(message = "Id must be not null")
                                    Integer id,
                            @NotNull(message = "Year of study should be not null")
                                    @Min(value = 2000, message = "Year of year minimum value 2000")
                                    Integer yearOfStudy,

                            @NotNull(message = "Academic year should be not null")
                                    @Min(value = 1, message = "Academic year should be greater than or equal to 1")
                                    @Max(value = 7, message = "Academic year should be less than or equal to 7")
                                    Integer academicYear,
                            @NotEmpty(message = "Major name should not be empty")
                                    String majorName) implements CourseIdentityDto {
}
