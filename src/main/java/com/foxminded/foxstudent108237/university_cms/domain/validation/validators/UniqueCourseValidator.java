package com.foxminded.foxstudent108237.university_cms.domain.validation.validators;

import com.foxminded.foxstudent108237.university_cms.domain.models.Course;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseIdentityDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.CourseService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniqueCourse;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UniqueCourseValidator extends AbstractUniqueIdConstraint<UniqueCourse, CourseIdentityDto> {
    private final CourseService courseService;

    @Autowired
    public UniqueCourseValidator(CourseService courseService) {
        this.courseService = courseService;
    }

    @Override
    public void initialize(UniqueCourse constraintAnnotation) {
        setField(constraintAnnotation.field());
    }

    @Override
    public boolean isValid(CourseIdentityDto courseIdentityDto, ConstraintValidatorContext constraintValidatorContext) {
        Integer yearOfStudy = courseIdentityDto.yearOfStudy();
        Integer academicYear = courseIdentityDto.academicYear();
        String majorName = courseIdentityDto.majorName();

        Optional<Course> optionalCourse = courseService.findByYearOfStudyAndAcademicYearAndMajorName(yearOfStudy, academicYear, majorName);

        return optionalCourse.isEmpty() || validate(optionalCourse.get().getId(), courseIdentityDto, constraintValidatorContext);
    }
}
