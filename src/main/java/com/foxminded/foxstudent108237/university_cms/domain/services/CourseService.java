package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.models.Course;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseDisciplineDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseEditDto;

import java.util.Optional;

public interface CourseService extends CrudService<Course, Integer>, PaginationService<Course> {

    Course createCourse(CourseCreateDto courseCreateDto);

    Course update(Integer id, CourseEditDto courseEditDto);

    Course addDiscipline(CourseDisciplineDto courseDisciplineDto);

    Course removeDiscipline(CourseDisciplineDto courseDisciplineDto);

    Optional<Course> findByYearOfStudyAndAcademicYearAndMajorName(Integer yearOfStudy, Integer academicYear, String majorName);

    Optional<Course> findWithGroupsById(Integer id);
}
