package com.foxminded.foxstudent108237.university_cms.repositories.specifications;

import com.foxminded.foxstudent108237.university_cms.domain.models.*;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.util.SpecificationBuilder;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public abstract class ScheduleItemSpecifications {

    private ScheduleItemSpecifications() {

    }

    public static Specification<ScheduleItem> hasDate(LocalDateTime date) {
        return SpecificationBuilder.equal(ScheduleItem_.start, date);
    }

    public static Specification<ScheduleItem> dateBetween(LocalDateTime start, LocalDateTime finish) {
        return SpecificationBuilder.between(ScheduleItem_.start, start, finish);
    }

    public static Specification<ScheduleItem> dateFrom(LocalDateTime start) {
        return SpecificationBuilder.greaterThanOrEqualTo(ScheduleItem_.start, start);
    }

    public static Specification<ScheduleItem> dateTo(LocalDateTime finish) {
        return SpecificationBuilder.lessThanOrEqualTo(ScheduleItem_.start, finish);
    }

    public static Specification<ScheduleItem> hasAudience(String audience) {
        return SpecificationBuilder.like(ScheduleItem_.audience, audience);
    }

    public static Specification<ScheduleItem> hasActivityType(ActivityType activityType) {
        return SpecificationBuilder.equal(ScheduleItem_.activityType, activityType);
    }

    public static Specification<ScheduleItem> hasTeacherId(Integer teacherId) {
        return SpecificationBuilder.associationEqual(ScheduleItem_.teacher, Teacher_.id, teacherId);
    }

    public static Specification<ScheduleItem> hasScheduleId(Integer scheduleId) {
        return SpecificationBuilder.associationEqual(ScheduleItem_.schedule, Schedule_.id, scheduleId);
    }
}
