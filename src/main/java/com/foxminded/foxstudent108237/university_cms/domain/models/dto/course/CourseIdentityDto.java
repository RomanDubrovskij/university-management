package com.foxminded.foxstudent108237.university_cms.domain.models.dto.course;

import com.foxminded.foxstudent108237.university_cms.domain.models.dto.IdentifiableDto;

public interface CourseIdentityDto extends IdentifiableDto {

    Integer yearOfStudy();

    Integer academicYear();

    String majorName();
}
