package com.foxminded.foxstudent108237.university_cms.domain.models.dto.teacher;

import com.foxminded.foxstudent108237.university_cms.domain.models.Teacher;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.Filter;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.TeacherSpecifications;
import org.springframework.data.jpa.domain.Specification;

public record TeacherFilter(Integer id) implements Filter<Teacher> {

    @Override
    public Specification<Teacher> toSpecification() {
        return Specification.where(TeacherSpecifications.hasId(id));
    }
}
