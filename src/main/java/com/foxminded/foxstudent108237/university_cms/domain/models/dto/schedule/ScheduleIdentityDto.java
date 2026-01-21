package com.foxminded.foxstudent108237.university_cms.domain.models.dto.schedule;

import com.foxminded.foxstudent108237.university_cms.domain.models.dto.IdentifiableDto;

import java.time.LocalDate;

public interface ScheduleIdentityDto extends IdentifiableDto {

    LocalDate date();

    Integer groupId();
}
