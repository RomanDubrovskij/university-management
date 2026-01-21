package com.foxminded.foxstudent108237.university_cms.domain.models.dto.schedule;

import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniqueSchedule;
import com.foxminded.foxstudent108237.university_cms.domain.validation.groups.Unique;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@UniqueSchedule(field = "groupId", message = "Group has schedules on this date", groups = Unique.class)
public record ScheduleEditDto(@NotNull(message = "Id must be not null")
                              Integer id,
                              @NotNull(message = "Date should be not null")
                              @DateTimeFormat(pattern = "yyyy-MM-dd")
                              LocalDate date,
                              @NotNull(message = "Group id should be not null")
                              Integer groupId) implements ScheduleIdentityDto {
}
