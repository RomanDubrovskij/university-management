package com.foxminded.foxstudent108237.university_cms.domain.models.dto.course;

import com.foxminded.foxstudent108237.university_cms.domain.models.Course;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.Filter;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.CourseSpecifications;
import org.springframework.data.jpa.domain.Specification;

public record CourseFilter(Integer id, Integer yearOfStudy, Integer academicYear) implements Filter<Course> {

    @Override
    public Specification<Course> toSpecification() {
        return Specification.where(CourseSpecifications.hasId(id))
                .and(CourseSpecifications.hasYearOfStudy(yearOfStudy))
                .and(CourseSpecifications.hasAcademicYear(academicYear));
    }
}
