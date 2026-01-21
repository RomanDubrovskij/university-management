package com.foxminded.foxstudent108237.university_cms.repositories.specifications;

import com.foxminded.foxstudent108237.university_cms.domain.models.Course_;
import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline;
import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline_;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.util.SpecificationBuilder;
import org.springframework.data.jpa.domain.Specification;

public abstract class DisciplineSpecifications {

    private DisciplineSpecifications() {

    }

    public static Specification<Discipline> hasId(Integer id) {
        return SpecificationBuilder.equal(Discipline_.id, id);
    }


    public static Specification<Discipline> hasName(String name) {
        return SpecificationBuilder.like(Discipline_.name, name);
    }

    public static Specification<Discipline> hasCourseId(Integer courseId) {
        return SpecificationBuilder.associationEqual(Discipline_.courses, Course_.id, courseId);
    }
}
