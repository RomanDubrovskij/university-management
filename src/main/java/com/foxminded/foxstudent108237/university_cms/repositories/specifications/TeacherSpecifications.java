package com.foxminded.foxstudent108237.university_cms.repositories.specifications;

import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline_;
import com.foxminded.foxstudent108237.university_cms.domain.models.Teacher;
import com.foxminded.foxstudent108237.university_cms.domain.models.Teacher_;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.util.SpecificationBuilder;
import org.springframework.data.jpa.domain.Specification;

public abstract class TeacherSpecifications {

    private TeacherSpecifications() {

    }

    public static Specification<Teacher> hasId(Integer id) {
        return SpecificationBuilder.equal(Teacher_.id, id);
    }

    public static Specification<Teacher> hasDisciplineId(Integer id) {
        return SpecificationBuilder.associationEqual(Teacher_.disciplines, Discipline_.id, id);
    }
}
