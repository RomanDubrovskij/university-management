package com.foxminded.foxstudent108237.university_cms.domain.models.dto.student;

import com.foxminded.foxstudent108237.university_cms.domain.models.Student;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.Filter;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.StudentSpecifications;
import org.springframework.data.jpa.domain.Specification;

public record StudentFilter(Integer id) implements Filter<Student> {

    @Override
    public Specification<Student> toSpecification() {
        return Specification.where(StudentSpecifications.hasId(id));
    }
}
