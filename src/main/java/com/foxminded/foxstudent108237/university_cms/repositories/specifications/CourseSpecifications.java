package com.foxminded.foxstudent108237.university_cms.repositories.specifications;

import com.foxminded.foxstudent108237.university_cms.domain.models.Course;
import com.foxminded.foxstudent108237.university_cms.domain.models.Course_;
import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline_;
import com.foxminded.foxstudent108237.university_cms.domain.models.Major_;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.util.SpecificationBuilder;
import org.springframework.data.jpa.domain.Specification;

public abstract class CourseSpecifications {

    private CourseSpecifications() {

    }

    public static Specification<Course> hasId(Integer id) {
        return SpecificationBuilder.equal(Course_.id, id);
    }

    public static Specification<Course> hasYearOfStudy(Integer yearOfStudy) {
        return SpecificationBuilder.equal(Course_.yearOfStudy, yearOfStudy);
    }

    public static Specification<Course> hasAcademicYear(Integer academicYear) {
        return SpecificationBuilder.equal(Course_.academicYear, academicYear);
    }

    public static Specification<Course> hasMajorById(Integer id) {
        return SpecificationBuilder.associationEqual(Course_.major, Major_.id, id);
    }

    public static Specification<Course> hasDisciplinesById(Integer id) {
        return SpecificationBuilder.associationEqual(Course_.disciplines, Discipline_.id, id);
    }
}
