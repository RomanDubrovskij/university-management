package com.foxminded.foxstudent108237.university_cms.repositories.specifications;

import com.foxminded.foxstudent108237.university_cms.domain.models.Group_;
import com.foxminded.foxstudent108237.university_cms.domain.models.Schedule;
import com.foxminded.foxstudent108237.university_cms.domain.models.Schedule_;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.util.SpecificationBuilder;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public abstract class ScheduleSpecifications {

    private ScheduleSpecifications() {

    }

    public static Specification<Schedule> hasId(Integer id) {
        return SpecificationBuilder.equal(Schedule_.id, id);
    }

    public static Specification<Schedule> hasDate(LocalDate date) {
        return SpecificationBuilder.equal(Schedule_.date, date);
    }

    public static Specification<Schedule> dateBetween(LocalDate start, LocalDate finish) {
        return SpecificationBuilder.between(Schedule_.date, start, finish);
    }

    public static Specification<Schedule> dateFrom(LocalDate start) {
        return SpecificationBuilder.greaterThanOrEqualTo(Schedule_.date, start);
    }

    public static Specification<Schedule> dateTo(LocalDate finish) {
        return SpecificationBuilder.lessThanOrEqualTo(Schedule_.date, finish);
    }

    public static Specification<Schedule> hasGroupId(Integer groupId) {
        return SpecificationBuilder.associationEqual(Schedule_.group, Group_.id, groupId);
    }
}
