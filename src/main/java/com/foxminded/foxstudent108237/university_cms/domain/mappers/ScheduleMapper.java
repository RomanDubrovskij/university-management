package com.foxminded.foxstudent108237.university_cms.domain.mappers;

import com.foxminded.foxstudent108237.university_cms.domain.models.Schedule;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.schedule.ScheduleCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.schedule.ScheduleEditDto;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ScheduleMapper {

    Schedule toScheduleFromCreateDto(ScheduleCreateDto dto);

    @Mapping(target = "groupId", source = "group.id")
    ScheduleEditDto toScheduleEditDto(Schedule schedule);

    void updateFromDto(ScheduleEditDto dto, @MappingTarget Schedule scheduleToUpdate);
}
