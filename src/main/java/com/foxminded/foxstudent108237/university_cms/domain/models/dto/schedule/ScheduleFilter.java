package com.foxminded.foxstudent108237.university_cms.domain.models.dto.schedule;

import com.foxminded.foxstudent108237.university_cms.domain.models.Schedule;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.Filter;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.ScheduleSpecifications;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public record ScheduleFilter(Integer id, LocalDate date, LocalDate start,
                             LocalDate finish) implements Filter<Schedule> {

    @Override
    public Specification<Schedule> toSpecification() {
        Specification<Schedule> specification = Specification.where(ScheduleSpecifications.hasId(id));

        if (date != null) {
            specification = specification.and(ScheduleSpecifications.hasDate(date));
        } else {
            if (start != null && finish != null) {
                specification = specification.and(ScheduleSpecifications.dateBetween(start, finish));
            } else {
                specification = specification.and(ScheduleSpecifications.dateFrom(start))
                        .and(ScheduleSpecifications.dateTo(finish));
            }
        }

        return specification;
    }
}
