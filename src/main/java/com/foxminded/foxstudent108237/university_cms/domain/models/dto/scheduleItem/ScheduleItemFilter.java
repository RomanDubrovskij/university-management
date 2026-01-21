package com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem;

import com.foxminded.foxstudent108237.university_cms.domain.models.ActivityType;
import com.foxminded.foxstudent108237.university_cms.domain.models.ScheduleItem;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.Filter;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.ScheduleItemSpecifications;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public record ScheduleItemFilter(LocalDateTime date, LocalDateTime start, LocalDateTime finish, String audience,
                                 ActivityType activityType) implements Filter<ScheduleItem> {

    @Override
    public Specification<ScheduleItem> toSpecification() {
        Specification<ScheduleItem> specification = Specification.where(ScheduleItemSpecifications.hasAudience(audience))
                .and(ScheduleItemSpecifications.hasActivityType(activityType));

        if (date != null) {
            return specification.and(ScheduleItemSpecifications.hasDate(date));
        } else {
            if (start != null && finish != null) {
                return specification.and(ScheduleItemSpecifications.dateBetween(start, finish));
            } else {
                return specification.and(ScheduleItemSpecifications.dateFrom(start))
                        .and(ScheduleItemSpecifications.dateTo(finish));
            }
        }
    }
}
