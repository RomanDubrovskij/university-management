package com.foxminded.foxstudent108237.university_cms.repositories.specifications;

import com.foxminded.foxstudent108237.university_cms.domain.models.Student;
import com.foxminded.foxstudent108237.university_cms.domain.models.Student_;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.util.SpecificationBuilder;
import org.springframework.data.jpa.domain.Specification;

public abstract class StudentSpecifications {

    private StudentSpecifications() {

    }

    public static Specification<Student> hasId(Integer id) {
        return SpecificationBuilder.equal(Student_.id, id);
    }
}
