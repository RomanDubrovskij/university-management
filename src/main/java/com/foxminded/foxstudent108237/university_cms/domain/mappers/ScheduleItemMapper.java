package com.foxminded.foxstudent108237.university_cms.domain.mappers;

import com.foxminded.foxstudent108237.university_cms.domain.models.ScheduleItem;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem.ScheduleItemCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem.ScheduleItemEditDto;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ScheduleItemMapper {

    ScheduleItem toScheduleItemFromCreateDto(ScheduleItemCreateDto scheduleItemCreateDto);

    @Mapping(target = "scheduleId", source = "schedule.id")
    @Mapping(target = "teacherId", source = "teacher.id")
    @Mapping(target = "disciplineId", source = "discipline.id")
    ScheduleItemEditDto toScheduleItemEditDto(ScheduleItem scheduleItem);

    void updateFromDto(ScheduleItemEditDto dto, @MappingTarget ScheduleItem scheduleItemToUpdate);
}
