package com.foxminded.foxstudent108237.university_cms.domain.mappers;

import com.foxminded.foxstudent108237.university_cms.domain.models.Group;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.group.GroupCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.group.GroupEditDto;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface GroupMapper {

    Group toGroupFromCreateDto(GroupCreateDto dto);

    @Mapping(target = "courseId", source = "course.id")
    GroupEditDto toGroupEditDto(Group group);


    void updateFromDto(GroupEditDto groupEditDto, @MappingTarget Group groupToUpdate);
}
