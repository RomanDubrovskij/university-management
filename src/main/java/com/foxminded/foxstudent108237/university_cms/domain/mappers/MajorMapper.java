package com.foxminded.foxstudent108237.university_cms.domain.mappers;

import com.foxminded.foxstudent108237.university_cms.domain.models.Major;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.major.MajorCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.major.MajorEditDto;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MajorMapper {

    Major toMajorFromCreateDto(MajorCreateDto dto);

    MajorEditDto toMajorEditDto(Major major);

    void updateFromDto(MajorEditDto dto, @MappingTarget Major majorToUpdate);
}
