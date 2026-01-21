package com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem;

import com.foxminded.foxstudent108237.university_cms.domain.models.ActivityType;
import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.DataRange;
import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniqueScheduleItem;
import com.foxminded.foxstudent108237.university_cms.domain.validation.groups.Unique;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@UniqueScheduleItem(field = "scheduleId", message = "Schedule with this id already has an item with this order", groups = Unique.class)
@DataRange(field = "start", message = "Start date cannot be after the finish date")
public record ScheduleItemEditDto(@NotNull(message = "Id must be not null")
                                  Integer id,
                                  @NotNull(message = "Order should be not null")
                                  @Min(value = 1, message = "Order should be greater than or equal to 1")
                                  @Max(value = 10, message = "Order should be less than or equal to 10")
                                  Integer orderItem,
                                  @NotEmpty(message = "Audience should be not empty")
                                  String audience,
                                  @NotNull(message = "Activity type should be not null")
                                  ActivityType activityType,
                                  @NotNull(message = "Start date should be not null")
                                  @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
                                  LocalDateTime start,
                                  @NotNull(message = "Finish date should be not null")
                                  @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
                                  LocalDateTime finish,
                                  @NotNull(message = "Schedule id should be not null")
                                  Integer scheduleId,
                                  @NotNull(message = "Teacher id should be not null")
                                  Integer teacherId,
                                  @NotNull(message = "Discipline id should be not null")
                                  Integer disciplineId) implements ScheduleItemIdentityDto, TimeInterval {
}
