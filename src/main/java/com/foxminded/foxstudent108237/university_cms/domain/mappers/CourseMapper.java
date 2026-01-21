package com.foxminded.foxstudent108237.university_cms.domain.mappers;

import com.foxminded.foxstudent108237.university_cms.domain.models.Course;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseEditDto;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CourseMapper {

    Course toCourseFromCreateDto(CourseCreateDto courseCreateDto);

    @Mapping(target = "majorName", source = "major.name")
    CourseEditDto toCourseEditDto(Course course);

    void updateFromDto(CourseEditDto tdo, @MappingTarget Course courseToUpdate);
}
